package justepicenchantments.client;

import justepicenchantments.LiquidSensoryDilation;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public final class SensoryDilationClient {
    // the range is worked out once per client tick while highlights runs once per mob per frame
    private static int lastTick = Integer.MIN_VALUE;
    private static Entity lastViewer;
    private static double range;

    private SensoryDilationClient() {}

    public static boolean highlights(Entity target) {
        var viewer = Minecraft.getInstance().player;
        if (viewer == null) return false;
        if (viewer != lastViewer || viewer.tickCount != lastTick) {
            lastViewer = viewer;
            lastTick = viewer.tickCount;
            range = LiquidSensoryDilation.range(viewer);
        }
        return LiquidSensoryDilation.highlights(viewer, range, target);
    }
}
