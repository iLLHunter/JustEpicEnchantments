package justepicenchantments;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerFlyableFallEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class Shockwave {
    public static final int MAX_LEVEL = 5;
    public static final float TRIGGER_DISTANCE = 8f;
    public static final float FULL_DISTANCE = 100f;
    public static final int[] RADIUS = {4, 8, 12, 20, 28};
    public static final float[] MAGNIFIER = {1f, 1.5f, 2f, 2.75f, 3.5f};
    public static final float MIN_STUN_SECONDS = 2f;
    public static final float MAX_STUN_SECONDS = 20f;
    public static final double HEIGHT = 3.0;
    public static final double NEAR_GROUND = 1.5;
    public static final int LANDING_GRACE_TICKS = 10;
    public static final TagKey<EntityType<?>> IMMUNE = TagKey.create(Registries.ENTITY_TYPE, JustEpicEnchantments.id("shockwave_immune"));
    public static final ResourceLocation MODIFIER_ID = JustEpicEnchantments.id("knocked_down");

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, JustEpicEnchantments.ID);
    public static final DeferredHolder<MobEffect, MobEffect> KNOCKED_DOWN = EFFECTS.register("knocked_down", () ->
            new KnockedDownEffect()
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED, MODIFIER_ID, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.JUMP_STRENGTH, MODIFIER_ID, -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }

    public static boolean knockedDown(LivingEntity entity) {
        return entity.hasEffect(KNOCKED_DOWN);
    }

    // clients see the attributes of other entities so the synced speed modifier stands in for the effect
    public static boolean lyingDown(LivingEntity entity) {
        var speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        return speed != null && speed.hasModifier(MODIFIER_ID);
    }

    // the fall part tops out at 20 / 3.5 so level v from 100 blocks lands exactly on 20 seconds
    public static float stunSeconds(int level, float fallDistance) {
        if (level <= 0 || fallDistance <= TRIGGER_DISTANCE) return 0f;
        level = Math.min(level, MAX_LEVEL);
        float fall = Math.min(fallDistance, FULL_DISTANCE) - TRIGGER_DISTANCE;
        float top = MAX_STUN_SECONDS / MAGNIFIER[MAX_LEVEL - 1];
        return (MIN_STUN_SECONDS + fall / (FULL_DISTANCE - TRIGGER_DISTANCE) * (top - MIN_STUN_SECONDS)) * MAGNIFIER[level - 1];
    }

    // 0.4 is the knockback of a normal hit and a 20 second stun gives about knockback ii
    public static double push(float stunSeconds) {
        return 0.4 * Math.sqrt(stunSeconds / MIN_STUN_SECONDS);
    }

    public static int radius(int level) {
        return RADIUS[Mth.clamp(level, 1, MAX_LEVEL) - 1];
    }

    @SubscribeEvent
    static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) land(player, event.getDistance());
    }

    // vanilla skips the fall event for players able to fly such as with avaritia's infinity chestplate
    @SubscribeEvent
    static void onFlyableFall(PlayerFlyableFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) land(player, event.getDistance());
    }

    private static void land(ServerPlayer player, float distance) {
        if (player.isSpectator()) return;
        int level = ModEnchantments.level(player, ModEnchantments.SHOCKWAVE, MAX_LEVEL);
        if (stunSeconds(level, distance) > 0) shockwave(player, level, distance);
    }

    private record Wave(ServerPlayer wearer, Vec3 center, int radius, float stun, double push, long until) {}

    private record Airborne(Wave wave, LivingEntity target) {}

    private static final List<Airborne> AIRBORNE = new ArrayList<>();

    public static int shockwave(ServerPlayer wearer, int level, float fallDistance) {
        var world = wearer.serverLevel();
        float stun = stunSeconds(level, fallDistance);
        var wave = new Wave(wearer, wearer.position(), radius(level), stun, push(stun), world.getGameTime() + LANDING_GRACE_TICKS);
        var c = wave.center();
        int r = wave.radius();
        var area = new AABB(c.x - r, c.y - HEIGHT, c.z - r, c.x + r, c.y + HEIGHT, c.z + r);
        int hit = 0;
        for (var target : world.getEntitiesOfClass(LivingEntity.class, area, target -> hits(wearer, target))) {
            if (distance(wave, target) > r) continue;
            if (grounded(target)) {
                strike(wave, target);
                hit++;
            } else {
                AIRBORNE.add(new Airborne(wave, target));
            }
        }
        effects(wearer, world, r);
        return hit;
    }

    // counts mobs mid-jump or mid-leap such as attacking spiders
    public static boolean grounded(LivingEntity target) {
        if (target.onGround()) return true;
        if (target.isInWater() || target.isInLava()) return false;
        return !target.level().noCollision(target, target.getBoundingBox().expandTowards(0, -NEAR_GROUND, 0));
    }

    private static double distance(Wave wave, LivingEntity target) {
        double dx = target.getX() - wave.center().x, dz = target.getZ() - wave.center().z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    private static void strike(Wave wave, LivingEntity target) {
        double dx = target.getX() - wave.center().x, dz = target.getZ() - wave.center().z;
        double distance = distance(wave, target);
        double resistance = Mth.clamp(target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0.0, 1.0);
        int ticks = Math.round(wave.stun() * 20f * (float) (1.0 - resistance));
        if (ticks > 0) target.addEffect(new MobEffectInstance(KNOCKED_DOWN, ticks), wave.wearer());
        // knockback wants the direction toward the source and applies knockback resistance itself
        target.knockback(wave.push() * (1.0 - 0.5 * distance / wave.radius()), -dx, -dz);
        if (target instanceof ServerPlayer) target.hurtMarked = true;   // sends the push to the client of that player
    }

    // mobs in the air when the wave passes are struck if they come down in range before it fades
    @SubscribeEvent
    static void onServerTick(ServerTickEvent.Post event) {
        if (AIRBORNE.isEmpty()) return;
        for (var it = AIRBORNE.iterator(); it.hasNext(); ) {
            var airborne = it.next();
            var wave = airborne.wave();
            var target = airborne.target();
            if (target.isRemoved() || wave.wearer().isRemoved() || !hits(wave.wearer(), target) || target.level().getGameTime() > wave.until()) {
                it.remove();
            } else if (grounded(target)) {
                if (distance(wave, target) <= wave.radius() && Math.abs(target.getY() - wave.center().y) <= HEIGHT) strike(wave, target);
                it.remove();
            }
        }
    }

    static boolean hits(ServerPlayer wearer, LivingEntity target) {
        if (target == wearer || !target.isAlive() || target.isSpectator()) return false;
        if (target instanceof ArmorStand || target.getType().is(IMMUNE)) return false;
        if (target instanceof Player other) return !other.getAbilities().invulnerable && wearer.canHarmPlayer(other);
        if (target instanceof OwnableEntity pet && pet.getOwnerUUID() != null)
            return pet.getOwner() instanceof Player owner && owner != wearer && wearer.canHarmPlayer(owner);
        return true;
    }

    private static void effects(ServerPlayer wearer, ServerLevel world, int radius) {
        var feet = wearer.getOnPos();
        world.levelEvent(LevelEvent.PARTICLES_SMASH_ATTACK, feet, 750);  // 750 matches the mace
        var ground = world.getBlockState(feet);
        if (!ground.isAir()) {
            var dust = new BlockParticleOption(ParticleTypes.BLOCK, ground);
            int points = Math.min(64, radius * 4);
            for (int i = 0; i < points; i++) {
                double angle = Math.PI * 2 * i / points;
                world.sendParticles(dust, wearer.getX() + Math.cos(angle) * radius, wearer.getY() + 0.1, wearer.getZ() + Math.sin(angle) * radius,
                        4, 0.25, 0.05, 0.25, 0.15);
            }
        }
        world.playSound(null, wearer.getX(), wearer.getY(), wearer.getZ(), ModSounds.SHOCKWAVE.value(), wearer.getSoundSource(), 1.0f, 1.0f);
    }

    // runs in place of the ai tick of a knocked down mob
    public static void freeze(Mob mob) {
        mob.getNavigation().stop();
        mob.setSpeed(0f);
        mob.setXxa(0f);
        mob.setYya(0f);
        mob.setZza(0f);
        mob.setJumping(false);
        if (mob instanceof Creeper creeper) creeper.setSwellDir(-1);
    }

    @SubscribeEvent
    static void onAttack(AttackEntityEvent event) {
        if (knockedDown(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    static void onUseItem(LivingEntityUseItemEvent.Start event) {
        if (knockedDown(event.getEntity())) event.setCanceled(true);
    }

    static final class KnockedDownEffect extends MobEffect {
        KnockedDownEffect() { super(MobEffectCategory.HARMFUL, 0x8A6A3A); }
    }

    private Shockwave() {}
}
