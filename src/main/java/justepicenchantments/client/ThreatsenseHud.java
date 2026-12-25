package justepicenchantments.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import justepicenchantments.JustEpicEnchantments;
import justepicenchantments.ModEnchantments;
import justepicenchantments.Threatsense;
import justepicenchantments.ThreatsenseState;
import justepicenchantments.config.JeeClientConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = JustEpicEnchantments.ID, value = Dist.CLIENT)
public final class ThreatsenseHud {
    public static final ResourceLocation LAYER = JustEpicEnchantments.id("threatsense");
    public static final ResourceLocation ICON = JustEpicEnchantments.id("textures/gui/threatsense.png");
    public static final int ICON_SIZE = 16;
    public static final int ICON_INDENT = 4;
    static final float FAINT = 0.18f, STRONG = 0.5f;
    static final int BANDS = 6;
    // perimeters per second
    static final float FLOW_SPEED = 0.08f;
    static final int SEGMENTS_PER_EDGE = 48;

    @SubscribeEvent
    static void onRegisterLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(LAYER, ThreatsenseHud::render);
    }

    @SubscribeEvent
    static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ThreatsenseState.reset();
    }

    static void render(GuiGraphics graphics, DeltaTracker delta) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        float distance = ThreatsenseState.distance();
        if (player == null || distance < 0) return;
        int radius = Threatsense.radius(ModEnchantments.level(player, ModEnchantments.THREATSENSE, Threatsense.MAX_LEVEL));
        if (radius == 0) return;
        float closeness = 1f - Mth.clamp(distance / radius, 0f, 1f);
        float seconds = (player.tickCount + delta.getGameTimeDeltaPartialTick(false)) / 20f;
        int color = JeeClientConfig.borderColor();
        if (JeeClientConfig.borderWarning()) border(graphics, color, Mth.lerp(closeness, FAINT, STRONG), seconds);
        if (JeeClientConfig.iconWarning()) icon(graphics, color, seconds);
    }

    static void border(GuiGraphics graphics, int rgb, float strength, float seconds) {
        int w = graphics.guiWidth(), h = graphics.guiHeight();
        float depth = Math.max(10f, Math.min(w, h) * 0.07f);
        float perimeter = 2f * (w + h);
        var buffer = graphics.bufferSource().getBuffer(RenderType.gui());
        var matrix = graphics.pose().last().pose();
        // u runs clockwise round the screen from the top left corner through top then right then bottom then left
        for (int i = 0; i < SEGMENTS_PER_EDGE; i++) {
            float a = (float) i / SEGMENTS_PER_EDGE, b = (float) (i + 1) / SEGMENTS_PER_EDGE;
            float x0 = a * w, x1 = b * w, y0 = a * h, y1 = b * h;
            // top from left to right
            quad(buffer, matrix, x0, 0, x0, depth, x1, depth, x1, 0,
                    edge(strength, x0, perimeter, seconds), 0, 0, edge(strength, x1, perimeter, seconds), rgb);
            // right from top to bottom
            quad(buffer, matrix, w - depth, y0, w - depth, y1, w, y1, w, y0,
                    0, 0, edge(strength, w + y1, perimeter, seconds), edge(strength, w + y0, perimeter, seconds), rgb);
            // bottom from right to left
            quad(buffer, matrix, x0, h - depth, x0, h, x1, h, x1, h - depth,
                    0, edge(strength, w + h + (w - x0), perimeter, seconds), edge(strength, w + h + (w - x1), perimeter, seconds), 0, rgb);
            // left from bottom to top
            quad(buffer, matrix, 0, y0, 0, y1, depth, y1, depth, y0,
                    edge(strength, 2 * w + h + (h - y0), perimeter, seconds), edge(strength, 2 * w + h + (h - y1), perimeter, seconds), 0, 0, rgb);
        }
        graphics.flush();
    }

    static float edge(float strength, float u, float perimeter, float seconds) {
        float phase = (u / perimeter - seconds * FLOW_SPEED) * BANDS * Mth.TWO_PI;
        return strength * (0.55f + 0.45f * Mth.sin(phase));
    }

    // corners in the order GuiGraphics.fill takes them which is top left then bottom left then bottom right then top right
    private static void quad(VertexConsumer buffer, Matrix4f matrix,
                             float xa, float ya, float xb, float yb, float xc, float yc, float xd, float yd,
                             float alphaA, float alphaB, float alphaC, float alphaD, int rgb) {
        buffer.addVertex(matrix, xa, ya, 0).setColor(argb(rgb, alphaA));
        buffer.addVertex(matrix, xb, yb, 0).setColor(argb(rgb, alphaB));
        buffer.addVertex(matrix, xc, yc, 0).setColor(argb(rgb, alphaC));
        buffer.addVertex(matrix, xd, yd, 0).setColor(argb(rgb, alphaD));
    }

    private static int argb(int rgb, float alpha) {
        return (Mth.clamp(Math.round(alpha * 255f), 0, 255) << 24) | (rgb & 0xFFFFFF);
    }

    static void icon(GuiGraphics graphics, int rgb, float seconds) {
        int w = graphics.guiWidth(), h = graphics.guiHeight();
        int x = JeeClientConfig.iconOnLeft() ? ICON_INDENT : w - ICON_INDENT - ICON_SIZE;
        int y = Mth.clamp(h - JeeClientConfig.iconPosition() - ICON_SIZE, 0, Math.max(0, h - ICON_SIZE));
        float alpha = 0.8f + 0.2f * Mth.sin(seconds * Mth.TWO_PI);
        graphics.setColor(((rgb >> 16) & 0xFF) / 255f, ((rgb >> 8) & 0xFF) / 255f, (rgb & 0xFF) / 255f, alpha);
        RenderSystem.enableBlend();
        graphics.blit(ICON, x, y, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);
        RenderSystem.disableBlend();
        graphics.setColor(1f, 1f, 1f, 1f);
    }

    private ThreatsenseHud() {}
}
