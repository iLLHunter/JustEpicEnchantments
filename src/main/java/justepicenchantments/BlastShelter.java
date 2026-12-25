package justepicenchantments;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class BlastShelter {
    public static final double RADIUS = 4.0;
    // the raised shield sits about a block in front of its holder
    public static final double SHIELD_REACH = 1.0;
    public static final int DURABILITY_PER_BLOCK = 1;

    private record Charge(LivingEntity blocker, ItemStack shield, InteractionHand hand, int durability) {}

    private static final List<Charge> CHARGES = new ArrayList<>();

    private BlastShelter() {}

    @SubscribeEvent
    static void onDetonate(ExplosionEvent.Detonate event) {
        var explosion = event.getExplosion();
        if (!(event.getLevel() instanceof ServerLevel level) || !(explosion.getDirectSourceEntity() instanceof Creeper) || !explosion.interactsWithBlocks()) return;
        var source = level.damageSources().explosion(explosion);
        var blast = explosion.center();
        double reach = explosion.radius() * 2;
        for (var entity : event.getAffectedEntities()) {
            if (!(entity instanceof LivingEntity blocker) || blocker.ignoreExplosion(explosion) || blocker.distanceToSqr(blast) > reach * reach) continue;
            var shield = blocker.getUseItem();
            if (!ModEnchantments.on(blocker, ModEnchantments.BLAST_SHELTER, shield) || Shieldbreaker.active(blocker) || !blocker.isDamageSourceBlocked(source)) continue;
            int saved = shelter(level, event.getAffectedBlocks(), blocker, blast);
            if (saved > 0) CHARGES.add(new Charge(blocker, shield, blocker.getUsedItemHand(), saved * DURABILITY_PER_BLOCK));
        }
    }

    public static boolean sheltered(BlockPos pos, Vec3 body, Vec3 blast) {
        var away = new Vec3(body.x - blast.x, 0, body.z - blast.z).normalize();
        var offset = Vec3.atCenterOf(pos).subtract(body);
        return offset.lengthSqr() <= RADIUS * RADIUS && offset.x * away.x + offset.z * away.z >= -SHIELD_REACH;
    }

    private static int shelter(ServerLevel level, List<BlockPos> blocks, LivingEntity blocker, Vec3 blast) {
        var body = blocker.getBoundingBox().getCenter();
        int saved = 0;
        for (var it = blocks.iterator(); it.hasNext(); ) {
            var pos = it.next();
            if (!sheltered(pos, body, blast)) continue;
            it.remove();
            if (!level.getBlockState(pos).isAir()) saved++;
        }
        return saved;
    }

    // charged after the blast so the cost can't break the shield before it blocks
    @SubscribeEvent
    static void onServerTick(ServerTickEvent.Post event) {
        if (CHARGES.isEmpty()) return;
        var charges = List.copyOf(CHARGES);
        CHARGES.clear();
        for (var charge : charges) charge(charge);
    }

    private static void charge(Charge charge) {
        var blocker = charge.blocker();
        var shield = charge.shield();
        var hand = charge.hand();
        if (blocker.isRemoved() || blocker.getItemInHand(hand) != shield || !(blocker.level() instanceof ServerLevel level)) return;
        shield.hurtAndBreak(charge.durability(), level, blocker, item -> {
            blocker.onEquippedItemBroken(item, LivingEntity.getSlotForHand(hand));
            if (blocker instanceof Player player) EventHooks.onPlayerDestroyItem(player, shield, hand);
            blocker.stopUsingItem();
        });
    }
}
