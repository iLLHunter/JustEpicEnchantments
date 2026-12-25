package justepicenchantments;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;

public final class LiquidSensoryDilation {
    private LiquidSensoryDilation() {}

    // 16 32 and 65 blocks for levels i to iii
    public static double range(int level) {
        return level <= 0 ? 0 : Math.floor(16.25 * Math.pow(2, level - 1));
    }

    public static double range(LivingEntity wearer) {
        return range(ModEnchantments.level(wearer, ModEnchantments.LIQUID_SENSORY_DILATION, Integer.MAX_VALUE));
    }

    public static boolean highlights(Entity viewer, double range, Entity target) {
        return range > 0 && target != viewer && target instanceof Enemy && target.isAlive()
                && target.distanceToSqr(viewer) <= range * range;
    }
}
