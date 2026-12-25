package justepicenchantments.client;

import java.util.Map;
import java.util.WeakHashMap;
import justepicenchantments.Shockwave;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;

public final class KnockedDownClient {
    public static final float TIP_TICKS = 4f;
    // render thread only
    private static final Map<LivingEntity, Integer> SINCE = new WeakHashMap<>();

    private KnockedDownClient() {}

    public static float progress(LivingEntity entity, float partialTick) {
        if (!Shockwave.lyingDown(entity) || entity.deathTime > 0 || entity.hasPose(Pose.SLEEPING) || entity.isAutoSpinAttack()) {
            SINCE.remove(entity);
            return 0f;
        }
        int since = SINCE.computeIfAbsent(entity, e -> e.tickCount);
        return Math.min(1f, (entity.tickCount - since + partialTick) / TIP_TICKS);
    }
}
