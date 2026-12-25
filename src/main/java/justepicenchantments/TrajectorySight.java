package justepicenchantments;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

// replays vanilla arrow and rocket flight one tick at a time so the path matches what the shot does
public final class TrajectorySight {
    public static final int MAX_TICKS = 300;
    public static final float BOW_SPEED = 3.0f;
    public static final float MIN_BOW_POWER = 0.1f;
    public static final float CROSSBOW_ARROW_SPEED = 3.15f;
    public static final float CROSSBOW_ROCKET_SPEED = 1.6f;
    static final double ARROW_DROP_FROM_EYE = 0.1;
    static final double ROCKET_DROP_FROM_EYE = 0.15;
    static final double GRAVITY = 0.05;
    static final double AIR_DRAG = 0.99;
    static final double WATER_DRAG = 0.6;
    static final double ARROW_HALF_WIDTH = 0.25, ARROW_HEIGHT = 0.5;
    static final double ROCKET_SIZE = 0.25;
    static final double ENTITY_MARGIN = 0.3;
    static final int ROCKET_TICKS_PER_FLIGHT = 10;
    // average of the two random extra ticks vanilla adds to a rocket's life
    static final int ROCKET_EXTRA_TICKS = 5;

    public enum Kind { ARROW, ROCKET }

    public record Path(Kind kind, List<Vec3> points, @Nullable HitResult hit) {
        public @Nullable Entity hitEntity() {
            return hit instanceof EntityHitResult e ? e.getEntity() : null;
        }

        public Vec3 end() {
            return points.getLast();
        }
    }

    private TrajectorySight() {}

    public static boolean aims(Player player, ItemStack weapon) {
        return weapon.getItem() instanceof ProjectileWeaponItem && ModEnchantments.on(player, ModEnchantments.TRAJECTORY_SIGHT, weapon);
    }

    public static List<Path> predict(Player player, float partialTick) {
        var used = player.getUseItem();
        if (player.isUsingItem()) {
            if (!(used.getItem() instanceof CrossbowItem) && aims(player, used)) return bow(player, used, player.getTicksUsingItem(), partialTick);
            if (used.getItem() instanceof CrossbowItem) return List.of();
        }
        for (var hand : InteractionHand.values()) {
            var stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(stack) && aims(player, stack)) return crossbow(player, stack, partialTick);
        }
        return List.of();
    }

    public static List<Path> bow(Player player, ItemStack bow, int drawTicks, float partialTick) {
        float power = BowItem.getPowerForTime(drawTicks);
        if (power < MIN_BOW_POWER || player.getProjectile(bow).isEmpty()) return List.of();
        int count = Math.max(1, Math.round(enchantmentValue(bow, EnchantmentEffectComponents.PROJECTILE_COUNT, 1)));
        float spread = enchantmentValue(bow, EnchantmentEffectComponents.PROJECTILE_SPREAD, 0);
        var start = player.getEyePosition(partialTick).subtract(0, ARROW_DROP_FROM_EYE, 0);
        var moving = player.getKnownMovement();
        var carried = new Vec3(moving.x, player.onGround() ? 0 : moving.y, moving.z);
        var paths = new ArrayList<Path>();
        for (float angle : angles(count, spread)) {
            // the bow aims with the body's yaw where a crossbow aims with the head's
            float yRot = Mth.rotLerp(partialTick, player.yRotO, player.getYRot());
            var velocity = bowDirection(player.getViewXRot(partialTick), yRot + angle).scale(power * BOW_SPEED).add(carried);
            paths.add(arrow(player.level(), player, start, velocity));
        }
        return paths;
    }

    public static List<Path> crossbow(Player player, ItemStack crossbow, float partialTick) {
        var loaded = crossbow.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
        var items = loaded.getItems();
        float speed = loaded.contains(Items.FIREWORK_ROCKET) ? CROSSBOW_ROCKET_SPEED : CROSSBOW_ARROW_SPEED;
        float spread = enchantmentValue(crossbow, EnchantmentEffectComponents.PROJECTILE_SPREAD, 0);
        var angles = angles(items.size(), spread);
        var up = player.getUpVector(partialTick);
        var view = player.getViewVector(partialTick);
        var eye = player.getEyePosition(partialTick);
        var paths = new ArrayList<Path>();
        for (int i = 0; i < items.size(); i++) {
            var turn = new Quaternionf().setAngleAxis(angles[i] * Mth.DEG_TO_RAD, up.x, up.y, up.z);
            var direction = new Vec3(view.toVector3f().rotate(turn)).normalize();
            var ammo = items.get(i);
            if (ammo.is(Items.FIREWORK_ROCKET)) {
                var fireworks = ammo.get(DataComponents.FIREWORKS);
                int life = ROCKET_TICKS_PER_FLIGHT * (1 + (fireworks == null ? 0 : fireworks.flightDuration())) + ROCKET_EXTRA_TICKS;
                paths.add(rocket(player.level(), player, eye.subtract(0, ROCKET_DROP_FROM_EYE, 0), direction.scale(speed), life));
            } else {
                paths.add(arrow(player.level(), player, eye.subtract(0, ARROW_DROP_FROM_EYE, 0), direction.scale(speed)));
            }
        }
        return paths;
    }

    // same order as ProjectileWeaponItem.shoot
    public static float[] angles(int count, float spread) {
        var out = new float[count];
        float step = count == 1 ? 0 : 2 * spread / (count - 1);
        float offset = ((count - 1) % 2) * step / 2;
        float sign = 1;
        for (int i = 0; i < count; i++) {
            out[i] = offset + sign * ((i + 1) / 2) * step;
            sign = -sign;
        }
        return out;
    }

    // same float math as Projectile.shootFromRotation
    public static Vec3 bowDirection(float xRot, float yRot) {
        float x = -Mth.sin(yRot * Mth.DEG_TO_RAD) * Mth.cos(xRot * Mth.DEG_TO_RAD);
        float y = -Mth.sin(xRot * Mth.DEG_TO_RAD);
        float z = Mth.cos(yRot * Mth.DEG_TO_RAD) * Mth.cos(xRot * Mth.DEG_TO_RAD);
        return new Vec3(x, y, z).normalize();
    }

    // conditions need a server level so the client reads the plain values as multishot has none
    private static float enchantmentValue(ItemStack weapon, DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> type, float base) {
        var value = new MutableFloat(base);
        var random = RandomSource.create(0);
        EnchantmentHelper.runIterationOnItem(weapon, (enchantment, level) -> {
            for (var effect : enchantment.value().getEffects(type)) value.setValue(effect.effect().process(level, random, value.floatValue()));
        });
        return value.floatValue();
    }

    public static Path arrow(Level level, Entity shooter, Vec3 start, Vec3 velocity) {
        var points = new ArrayList<Vec3>();
        points.add(start);
        var pos = start;
        var motion = velocity;
        boolean leftShooter = false;
        for (int tick = 0; tick < MAX_TICKS; tick++) {
            var next = pos.add(motion);
            if (next.y < level.getMinBuildHeight() || !level.isLoaded(BlockPos.containing(next))) break;
            var box = arrowBox(pos);
            leftShooter = leftShooter || !shooter.getRootVehicle().getBoundingBox().intersects(box.expandTowards(motion).inflate(1.0));
            var hit = hit(level, shooter, leftShooter, pos, next, box.expandTowards(motion).inflate(1.0));
            if (hit != null) {
                points.add(hit.getLocation());
                return new Path(Kind.ARROW, points, hit);
            }
            motion = motion.scale(inWater(level, box) ? WATER_DRAG : AIR_DRAG).subtract(0, GRAVITY, 0);
            pos = next;
            points.add(pos);
        }
        return new Path(Kind.ARROW, points, null);
    }

    public static Path rocket(Level level, Entity shooter, Vec3 start, Vec3 velocity, int lifetime) {
        var points = new ArrayList<Vec3>();
        points.add(start);
        var pos = start;
        for (int tick = 0; tick < lifetime; tick++) {
            var next = pos.add(velocity);
            if (next.y < level.getMinBuildHeight() || !level.isLoaded(BlockPos.containing(next))) break;
            var box = AABB.ofSize(pos, ROCKET_SIZE, ROCKET_SIZE, ROCKET_SIZE).expandTowards(velocity).inflate(1.0);
            var hit = hit(level, shooter, false, pos, next, box);
            if (hit != null) {
                points.add(hit.getLocation());
                return new Path(Kind.ROCKET, points, hit);
            }
            pos = next;
            points.add(pos);
        }
        return new Path(Kind.ROCKET, points, null);
    }

    private static AABB arrowBox(Vec3 pos) {
        return new AABB(pos.x - ARROW_HALF_WIDTH, pos.y, pos.z - ARROW_HALF_WIDTH, pos.x + ARROW_HALF_WIDTH, pos.y + ARROW_HEIGHT, pos.z + ARROW_HALF_WIDTH);
    }

    private static @Nullable HitResult hit(Level level, Entity shooter, boolean shooterHittable, Vec3 from, Vec3 to, AABB search) {
        HitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shooter));
        if (hit.getType() != HitResult.Type.MISS) to = hit.getLocation();
        Entity closest = null;
        Vec3 at = null;
        double best = Double.MAX_VALUE;
        var shooterRoot = shooter.getRootVehicle();
        for (var entity : level.getEntities((Entity) null, search, e -> e.canBeHitByProjectile() && !e.isSpectator())) {
            if (!shooterHittable && entity.getRootVehicle() == shooterRoot) continue;
            var crossing = entity.getBoundingBox().inflate(ENTITY_MARGIN).clip(from, to);
            if (crossing.isEmpty()) continue;
            double distance = from.distanceToSqr(crossing.get());
            if (distance < best) {
                best = distance;
                closest = entity;
                at = crossing.get();
            }
        }
        if (closest != null) return new EntityHitResult(closest, at);
        return hit.getType() == HitResult.Type.MISS ? null : hit;
    }

    // what Entity.updateFluidHeightAndDoFluidPushing counts as touching water
    private static boolean inWater(Level level, AABB box) {
        var inner = box.deflate(0.001);
        for (var pos : BlockPos.betweenClosed(Mth.floor(inner.minX), Mth.floor(inner.minY), Mth.floor(inner.minZ),
                Mth.ceil(inner.maxX) - 1, Mth.ceil(inner.maxY) - 1, Mth.ceil(inner.maxZ) - 1)) {
            var fluid = level.getFluidState(pos);
            if (fluid.is(FluidTags.WATER) && pos.getY() + fluid.getHeight(level, pos) >= inner.minY) return true;
        }
        return false;
    }
}
