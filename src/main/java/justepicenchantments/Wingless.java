package justepicenchantments;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class Wingless {
    public static final TagKey<EntityType<?>> FLIES = TagKey.create(Registries.ENTITY_TYPE, JustEpicEnchantments.id("flies"));
    public static final TagKey<EntityType<?>> IMMUNE = TagKey.create(Registries.ENTITY_TYPE, JustEpicEnchantments.id("wingless_immune"));
    public static final double HOVER = 2.5;
    public static final double SINK = 0.15;
    public static final double GROUND_SCAN = 64;

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, JustEpicEnchantments.ID);
    public static final DeferredHolder<MobEffect, MobEffect> GROUNDED = EFFECTS.register("grounded", () -> new GroundedEffect());

    static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }

    public static boolean flies(LivingEntity entity) {
        return entity instanceof FlyingMob || entity instanceof FlyingAnimal || entity instanceof Bat || entity instanceof Blaze
                || entity.isNoGravity() || entity.getType().is(FLIES)
                || entity instanceof Mob mob && mob.getNavigation() instanceof FlyingPathNavigation;
    }

    public static boolean affects(LivingEntity entity) {
        return !(entity instanceof Player) && !entity.getType().is(IMMUNE) && flies(entity);
    }

    @SubscribeEvent
    static void onApplicable(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().is(GROUNDED) && !affects(event.getEntity()))
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    public static Vec3 limit(Entity entity, MoverType type, Vec3 movement) {
        if (type != MoverType.SELF || !(entity instanceof LivingEntity living) || !living.hasEffect(GROUNDED)) return movement;
        double y = Math.min(movement.y, 0);
        if (heightAboveGround(living) > HOVER) y = Math.min(y, -SINK);
        return y == movement.y ? movement : new Vec3(movement.x, y, movement.z);
    }

    // a miss reads as 0 so over a deeper drop or the void it only holds height
    public static double heightAboveGround(LivingEntity entity) {
        var from = entity.position();
        var hit = entity.level().clip(new ClipContext(from, from.subtract(0, GROUND_SCAN, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, entity));
        return hit.getType() == HitResult.Type.MISS ? 0 : from.y - hit.getLocation().y;
    }

    static final class GroundedEffect extends MobEffect {
        GroundedEffect() { super(MobEffectCategory.HARMFUL, 0x7A8A9A); }

        @Override public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) { return true; }

        @Override
        public boolean applyEffectTick(LivingEntity entity, int amplifier) {
            entity.resetFallDistance();
            var motion = entity.getDeltaMovement();
            if (motion.y > 0) entity.setDeltaMovement(motion.x, 0, motion.z);
            return true;
        }
    }

    private Wingless() {}
}
