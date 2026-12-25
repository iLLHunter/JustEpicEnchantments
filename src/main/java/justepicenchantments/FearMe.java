package justepicenchantments;

import java.util.EnumSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class FearMe {
    public static final TagKey<EntityType<?>> IMMUNE = TagKey.create(Registries.ENTITY_TYPE, JustEpicEnchantments.id("fear_immune"));
    public static final double FLEE_FROM = 64.0;
    static final int FLEE_DISTANCE = 16;
    static final double FLEE_SPEED = 1.5;
    // speed ii on top of the faster navigation as gascraft's chicken gas does
    static final double SPEED_BOOST = 0.4;
    static final int REPATH_TICKS = 5;
    // straight away first then veering off when a wall or drop blocks the way
    private static final double[] VEER_DEGREES = {0, 30, -30, 60, -60, 90, -90};

    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, JustEpicEnchantments.ID);
    public static final DeferredHolder<MobEffect, MobEffect> FEAR = EFFECTS.register("fear", () -> new FearEffect());

    static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }

    public static boolean feared(LivingEntity entity) {
        return entity.hasEffect(FEAR);
    }

    public static boolean immune(LivingEntity entity) {
        return !(entity instanceof Mob) || entity.getType().is(IMMUNE);
    }

    @SubscribeEvent
    static void onApplicable(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().is(FEAR) && immune(event.getEntity()))
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    // target dropped the moment fear lands before the flee goal first runs
    @SubscribeEvent
    static void onAdded(MobEffectEvent.Added event) {
        if (event.getEffectInstance().is(FEAR) && event.getEntity() instanceof Mob mob) mob.setTarget(null);
    }

    @SubscribeEvent
    static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob mob && !mob.getType().is(IMMUNE))
            mob.goalSelector.addGoal(0, new FleeGoal(mob));
    }

    // brain driven mobs like piglins hoglins and wardens target outside the goal system
    @SubscribeEvent
    static void onChangeTarget(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() != null && feared(event.getEntity())) event.setCanceled(true);
    }

    public static @Nullable Player fleeFrom(Mob mob) {
        Player nearest = null;
        double best = FLEE_FROM * FLEE_FROM;
        for (Player player : mob.level().players()) {
            if (!EntitySelector.NO_SPECTATORS.test(player) || !player.isAlive()) continue;
            double d = player.distanceToSqr(mob);
            if (d <= best) { best = d; nearest = player; }
        }
        return nearest;
    }

    static final class FearEffect extends MobEffect {
        FearEffect() {
            super(MobEffectCategory.HARMFUL, 0x4A2A6A);
            addAttributeModifier(Attributes.MOVEMENT_SPEED, JustEpicEnchantments.id("fear"), SPEED_BOOST, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        }
    }

    static final class FleeGoal extends Goal {
        private final Mob mob;
        private @Nullable Player from;

        FleeGoal(Mob mob) {
            this.mob = mob;
            // holding move look jump and target shuts out attack swell and wander goals
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP, Flag.TARGET));
        }

        @Override public boolean canUse() { return feared(mob); }
        @Override public boolean canContinueToUse() { return feared(mob); }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void start() {
            dropTarget();
            from = null;
        }

        @Override
        public void tick() {
            dropTarget();
            var player = fleeFrom(mob);
            if (player == null) return;
            if (player != from || mob.getNavigation().isDone() || mob.tickCount % REPATH_TICKS == 0) {
                from = player;
                run(player);
            }
        }

        @Override
        public void stop() {
            from = null;
            mob.getNavigation().stop();
        }

        private void run(Player player) {
            var away = new Vec3(mob.getX() - player.getX(), 0, mob.getZ() - player.getZ());
            away = away.lengthSqr() < 0.01 ? Vec3.directionFromRotation(0, mob.getYRot()) : away.normalize();
            if (!(mob instanceof PathfinderMob pathfinder)) {
                var to = mob.position().add(away.scale(FLEE_DISTANCE));
                mob.getNavigation().moveTo(to.x, to.y, to.z, FLEE_SPEED);
                mob.getMoveControl().setWantedPosition(to.x, to.y, to.z, FLEE_SPEED);
                return;
            }
            for (double veer : VEER_DEGREES) {
                var to = mob.position().add(away.yRot((float) Math.toRadians(veer)).scale(FLEE_DISTANCE));
                var path = mob.getNavigation().createPath(to.x, to.y, to.z, 0);
                if (headsAway(path, player)) {
                    mob.getNavigation().moveTo(path, FLEE_SPEED);
                    return;
                }
            }
            var fallback = DefaultRandomPos.getPosAway(pathfinder, FLEE_DISTANCE, 7, player.position());
            if (fallback != null) mob.getNavigation().moveTo(fallback.x, fallback.y, fallback.z, FLEE_SPEED);
        }

        // a partial path that stops short or swings back toward the player is no escape
        private boolean headsAway(@Nullable Path path, Player player) {
            if (path == null || path.getNodeCount() == 0) return false;
            var end = Vec3.atBottomCenterOf(path.getEndNode().asBlockPos());
            return end.distanceTo(player.position()) > mob.distanceTo(player) + 4;
        }

        private void dropTarget() {
            mob.setTarget(null);
            mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            mob.getBrain().eraseMemory(MemoryModuleType.ANGRY_AT);
            if (mob instanceof NeutralMob neutral && neutral.getPersistentAngerTarget() != null) neutral.stopBeingAngry();
        }
    }

    private FearMe() {}
}
