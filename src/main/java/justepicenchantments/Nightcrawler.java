package justepicenchantments;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class Nightcrawler {
    public static final int MAX_LEVEL = 3;
    // twenty to seven in the evening with tick 0 at six in the morning and 1000 ticks an hour
    public static final int NIGHT_START = 12667;
    public static final int WAIT_TICKS_PER_LEVEL = 100;
    public static final float APPROACH_CUT_PER_LEVEL = 0.20f;

    public static boolean isNight(long dayTime) {
        return Math.floorMod(dayTime, 24000L) >= NIGHT_START;
    }

    public static boolean isNight(Level level) {
        return !level.dimensionType().hasFixedTime() && isNight(level.getDayTime());
    }

    public static int level(Player player) {
        return ModEnchantments.level(player.registryAccess(), ModEnchantments.NIGHTCRAWLER, BarbedHook.rod(player), MAX_LEVEL);
    }

    // floor of one tick since an over levelled lure gives a negative wait that stalls vanilla fishing
    public static int wait(int ticks, int level) {
        return Math.max(1, ticks - WAIT_TICKS_PER_LEVEL * Math.min(level, MAX_LEVEL));
    }

    public static int approach(int ticks, int level) {
        return Math.max(1, Math.round(ticks * (1f - APPROACH_CUT_PER_LEVEL * Math.min(level, MAX_LEVEL))));
    }

    private Nightcrawler() {}
}
