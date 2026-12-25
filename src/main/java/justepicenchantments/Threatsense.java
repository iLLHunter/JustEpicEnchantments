package justepicenchantments;

import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class Threatsense {
    public static final int MAX_LEVEL = 3;
    public static final int[] RADIUS = {8, 16, 32};
    // rounding step so a mob shuffling about sends a packet only when it crosses one
    static final float STEP = 0.25f;
    private static final Map<UUID, Float> SENT = new HashMap<>();

    public static int radius(int level) {
        return level <= 0 ? 0 : RADIUS[Math.min(level, MAX_LEVEL) - 1];
    }

    public static float nearestThreat(Player player) {
        int radius = radius(ModEnchantments.level(player, ModEnchantments.THREATSENSE, MAX_LEVEL));
        if (radius == 0) return -1f;
        double best = (double) radius * radius;
        float nearest = -1f;
        for (var mob : player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(radius), mob -> mob.isAlive() && targets(mob, player))) {
            double d = mob.distanceToSqr(player);
            if (d <= best) { best = d; nearest = (float) Math.sqrt(d); }
        }
        return nearest;
    }

    // brain driven mobs like wardens piglins and hoglins keep their target in memory
    static boolean targets(Mob mob, Player player) {
        if (mob.getTarget() == player) return true;
        var brain = mob.getBrain();
        return brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET) && brain.getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null) == player;
    }

    public static float update(ServerPlayer player) {
        float nearest = nearestThreat(player);
        float value = nearest < 0 ? -1f : Mth.ceil(nearest / STEP) * STEP;
        Float last = SENT.put(player.getUUID(), value);
        return last != null && last == value ? Float.NaN : value;
    }

    // only the server knows which mobs target whom
    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 2 != 0) return;
        if (!SENT.containsKey(player.getUUID()) && ModEnchantments.level(player, ModEnchantments.THREATSENSE, MAX_LEVEL) == 0) return;
        float value = update(player);
        if (Float.isNaN(value)) return;
        if (value < 0 && ModEnchantments.level(player, ModEnchantments.THREATSENSE, MAX_LEVEL) == 0) SENT.remove(player.getUUID());
        if (player.connection != null && player.connection.hasChannel(Payload.TYPE.id())) PacketDistributor.sendToPlayer(player, new Payload(value));
    }

    @SubscribeEvent
    static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        SENT.remove(event.getEntity().getUUID());
    }

    // the client resets on a dimension change
    @SubscribeEvent
    static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        SENT.remove(event.getEntity().getUUID());
    }

    static void register(IEventBus modBus) {
        modBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1").optional()  // a required payload keeps the client off vanilla servers
                .playToClient(Payload.TYPE, Payload.CODEC, (payload, context) -> ThreatsenseState.set(payload.distance())));
    }

    public record Payload(float distance) implements CustomPacketPayload {
        public static final Type<Payload> TYPE = new Type<>(JustEpicEnchantments.id("threatsense"));
        public static final StreamCodec<ByteBuf, Payload> CODEC = ByteBufCodecs.FLOAT.map(Payload::new, Payload::distance);

        @Override public Type<Payload> type() { return TYPE; }
    }

    private Threatsense() {}
}
