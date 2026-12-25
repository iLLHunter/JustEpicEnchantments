package justepicenchantments;

import justepicenchantments.compat.sophisticatedstorage.SophisticatedChests;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class Partitioner {
    // 3/16 of a block in from the edge of the chest
    static final double SEAM = 5.0 / 16;
    private static final boolean SOPHISTICATED = ModList.get().isLoaded("sophisticatedstorage");

    public record Seam(BlockPos pos, Direction side, boolean split) {
        public BlockPos other() {
            return pos.relative(side);
        }
    }

    private Partitioner() {}

    public static boolean holds(Player player) {
        return ModEnchantments.on(player, ModEnchantments.PARTITIONER, player.getMainHandItem());
    }

    public static boolean isChest(BlockState state) {
        return state.hasProperty(BlockStateProperties.CHEST_TYPE) && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                && (state.getBlock() instanceof ChestBlock || SOPHISTICATED && SophisticatedChests.isChest(state));
    }

    @Nullable
    public static Seam aimedSeam(Player player, Level level, BlockPos pos) {
        if (!holds(player)) return null;
        var state = level.getBlockState(pos);
        if (!isChest(state)) return null;
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0F, false);
        if (!(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK || !block.getBlockPos().equals(pos)) return null;
        var facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        var right = facing.getClockWise();
        var offset = hit.getLocation().subtract(Vec3.atCenterOf(pos));
        double across = offset.x * right.getStepX() + offset.z * right.getStepZ();
        if (Math.abs(across) < SEAM) return null;
        var side = across > 0 ? right : right.getOpposite();
        if (state.getValue(BlockStateProperties.CHEST_TYPE) != ChestType.SINGLE)
            return ChestBlock.getConnectedDirection(state) == side ? new Seam(pos, side, true) : null;
        return matching(level, pos, state, pos.relative(side)) ? new Seam(pos, side, false) : null;
    }

    static boolean matching(BlockGetter level, BlockPos pos, BlockState state, BlockPos other) {
        var otherState = level.getBlockState(other);
        if (!otherState.is(state.getBlock()) || otherState.getValue(BlockStateProperties.CHEST_TYPE) != ChestType.SINGLE
                || otherState.getValue(BlockStateProperties.HORIZONTAL_FACING) != state.getValue(BlockStateProperties.HORIZONTAL_FACING)) return false;
        return !(SOPHISTICATED && SophisticatedChests.isChest(state)) || SophisticatedChests.matching(level, pos, other);
    }

    // low priority so claim and protection mods that cancel left clicks go first
    @SubscribeEvent(priority = EventPriority.LOW)
    static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
        if (!AxeHits.starts(event)) return;
        var seam = aimedSeam(event.getEntity(), event.getLevel(), event.getPos());
        if (seam == null) return;
        var player = AxeHits.claim(event);
        if (player != null) partition(player, player.serverLevel(), seam);
    }

    // vanilla joins chests only on placement so a split stays split on its own
    public static boolean partition(ServerPlayer player, ServerLevel level, Seam seam) {
        var pos = seam.pos();
        var other = seam.other();
        var state = level.getBlockState(pos);
        boolean sophisticated = SOPHISTICATED && SophisticatedChests.isChest(state);
        if (sophisticated) {
            var refusal = SophisticatedChests.refusal(level, pos, other, seam.split());
            if (refusal != null) {
                player.displayClientMessage(Component.translatable("message.justepicenchantments.partitioner." + refusal), true);
                return false;
            }
        }
        if (seam.split()) {
            if (sophisticated) SophisticatedChests.takeBackItems(level, pos, other);
            setType(level, pos, ChestType.SINGLE);
            setType(level, other, ChestType.SINGLE);
        } else {
            var type = seam.side() == state.getValue(BlockStateProperties.HORIZONTAL_FACING).getClockWise() ? ChestType.LEFT : ChestType.RIGHT;
            // the shape update of the other chest joins it to this one and sophisticated storage moves its items there too
            setType(level, pos, type);
            if (level.getBlockState(other).getValue(BlockStateProperties.CHEST_TYPE) == ChestType.SINGLE) {
                if (sophisticated) {
                    setType(level, pos, ChestType.SINGLE);
                    return false;
                }
                setType(level, other, type.getOpposite());
            }
        }
        if (sophisticated) SophisticatedChests.settle(level, pos, other);
        var at = Vec3.atCenterOf(pos).add(seam.side().getStepX() * 0.5, 0.3, seam.side().getStepZ() * 0.5);
        level.playSound(null, at.x, at.y, at.z, seam.split() ? SoundEvents.AXE_STRIP : SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.9F, seam.split() ? 1.2F : 0.8F);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), at.x, at.y, at.z, 12, 0.08, 0.2, 0.08, 0.0);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
        if (!player.isCreative()) player.getMainHandItem().hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        return true;
    }

    private static void setType(Level level, BlockPos pos, ChestType type) {
        var state = level.getBlockState(pos);
        if (state.getValue(BlockStateProperties.CHEST_TYPE) != type) level.setBlock(pos, state.setValue(BlockStateProperties.CHEST_TYPE, type), Block.UPDATE_ALL);
    }
}
