package justepicenchantments.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import justepicenchantments.JustEpicEnchantments;
import justepicenchantments.TrajectorySight;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID, value = Dist.CLIENT)
public final class TrajectorySightClient {
    // the shot leaves just under the eye so its first stretch would streak across the view
    static final double HIDDEN_NEAR_EYE = 1.5;
    static final double MARKER_SIZE = 0.25;
    static final float[] PATH_COLOR = {1f, 1f, 1f, 0.85f};
    static final float[] ENTITY_COLOR = {1f, 0.3f, 0.25f, 0.95f};

    private static List<TrajectorySight.Path> drawn = List.of();

    private TrajectorySightClient() {}

    public static List<TrajectorySight.Path> drawn() {
        return drawn;
    }

    @SubscribeEvent
    static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null || minecraft.level == null) {
            drawn = List.of();
            return;
        }
        var paths = TrajectorySight.predict(player, event.getPartialTick().getGameTimeDeltaPartialTick(true));
        drawn = paths;
        if (paths.isEmpty()) return;
        var camera = event.getCamera().getPosition();
        var eye = player.getEyePosition(event.getPartialTick().getGameTimeDeltaPartialTick(true));
        var pose = event.getPoseStack();
        var buffers = minecraft.renderBuffers().bufferSource();
        var lines = buffers.getBuffer(RenderType.lines());
        for (var path : paths) draw(pose, lines, path, camera, eye);
        buffers.endBatch(RenderType.lines());
    }

    private static void draw(PoseStack pose, VertexConsumer lines, TrajectorySight.Path path, Vec3 camera, Vec3 eye) {
        var target = path.hitEntity();
        var color = target != null ? ENTITY_COLOR : PATH_COLOR;
        var points = path.points();
        for (int i = 1; i < points.size(); i++) {
            var from = points.get(i - 1);
            var to = points.get(i);
            if (to.distanceTo(eye) < HIDDEN_NEAR_EYE) continue;
            if (from.distanceTo(eye) < HIDDEN_NEAR_EYE) from = edge(from, to, eye);
            segment(pose, lines, from.subtract(camera), to.subtract(camera), color);
        }
        if (target != null) {
            box(pose, lines, target.getBoundingBox().move(camera.scale(-1)), color);
        } else if (path.hit() != null && path.hit().getType() == HitResult.Type.BLOCK) {
            box(pose, lines, AABB.ofSize(path.end().subtract(camera), MARKER_SIZE, MARKER_SIZE, MARKER_SIZE), color);
        }
    }

    // where a segment leaving the eye first gets far enough away to draw
    private static Vec3 edge(Vec3 from, Vec3 to, Vec3 eye) {
        double low = 0, high = 1;
        for (int i = 0; i < 12; i++) {
            double mid = (low + high) / 2;
            if (from.lerp(to, mid).distanceTo(eye) < HIDDEN_NEAR_EYE) low = mid;
            else high = mid;
        }
        return from.lerp(to, high);
    }

    private static void segment(PoseStack pose, VertexConsumer lines, Vec3 from, Vec3 to, float[] color) {
        var normal = to.subtract(from).normalize();
        var last = pose.last();
        lines.addVertex(last, (float) from.x, (float) from.y, (float) from.z).setColor(color[0], color[1], color[2], color[3])
                .setNormal(last, (float) normal.x, (float) normal.y, (float) normal.z);
        lines.addVertex(last, (float) to.x, (float) to.y, (float) to.z).setColor(color[0], color[1], color[2], color[3])
                .setNormal(last, (float) normal.x, (float) normal.y, (float) normal.z);
    }

    private static void box(PoseStack pose, VertexConsumer lines, AABB box, float[] color) {
        LevelRenderer.renderLineBox(pose, lines, box, color[0], color[1], color[2], color[3]);
    }
}
