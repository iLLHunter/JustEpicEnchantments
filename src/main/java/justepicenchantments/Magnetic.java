package justepicenchantments;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class Magnetic {
    public static final double RADIUS_PER_LEVEL = 3;
    // blocks per tick
    public static final double SPEED = 0.5;
    // convention other magnet mods set on items their machines are moving
    public static final String PREVENT_REMOTE_MOVEMENT = "PreventRemoteMovement";

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) pull(player);
    }

    public static List<Entity> pull(ServerPlayer player) {
        int level = ModEnchantments.level(player, ModEnchantments.MAGNETIC, Integer.MAX_VALUE);
        if (level == 0 || player.isSpectator() || !player.isAlive()) return List.of();
        double radius = radius(level);
        var center = center(player);
        var pulled = new ArrayList<Entity>();
        for (var entity : player.level().getEntities(player, new AABB(center, center).inflate(radius),
                e -> e instanceof ItemEntity || e instanceof ExperienceOrb)) {
            if (entity.distanceToSqr(center) > radius * radius || !pullable(player, entity)) continue;
            var toPlayer = center.subtract(entity.position());
            entity.setDeltaMovement(toPlayer.normalize().scale(Math.min(SPEED, toPlayer.length() / 2)));
            entity.hasImpulse = true;  // sends the new motion to clients now rather than on the next periodic update
            pulled.add(entity);
        }
        return pulled;
    }

    public static double radius(int level) {
        return level * RADIUS_PER_LEVEL;
    }

    private static Vec3 center(ServerPlayer player) {
        return player.position().add(0, player.getBbHeight() / 2, 0);
    }

    private static boolean pullable(ServerPlayer player, Entity entity) {
        if (!entity.isAlive() || entity.getPersistentData().contains(PREVENT_REMOTE_MOVEMENT)) return false;
        if (!(entity instanceof ItemEntity item)) return true;
        return !item.hasPickUpDelay() && item.getOwner() != player
                && (item.getTarget() == null || item.getTarget().equals(player.getUUID()));
    }

    private Magnetic() {}
}
