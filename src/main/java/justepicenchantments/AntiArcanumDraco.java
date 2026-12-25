package justepicenchantments;

import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public final class AntiArcanumDraco {
    private AntiArcanumDraco() {}

    public static boolean worn(LivingEntity entity) {
        return ModEnchantments.has(entity, ModEnchantments.ANTI_ARCANUM_DRACO);
    }

    public static boolean wornBy(Level level, Object playerId) {
        if (!(playerId instanceof UUID id)) return false;
        var player = level.getPlayerByUUID(id);
        return player != null && worn(player);
    }
}
