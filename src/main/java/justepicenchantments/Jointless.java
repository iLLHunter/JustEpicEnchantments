package justepicenchantments;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class Jointless {
    // half the post width where a hit within it on both axes is on the post
    private static final double POST = 2.0 / 16 + 1.0E-4;

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, JustEpicEnchantments.ID);
    // vanilla rejoins fences whenever a block beside them changes so cuts are saved on the chunk
    public static final Supplier<AttachmentType<Cuts>> CUTS = ATTACHMENTS.register("cut_fence_joints",
            () -> AttachmentType.builder(Cuts::new).serialize(Cuts.CODEC, cuts -> !cuts.sides.isEmpty()).build());

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }

    public static final class Cuts {
        private record Post(long pos, int sides) {
            static final Codec<Post> CODEC = RecordCodecBuilder.create(i -> i.group(
                    Codec.LONG.fieldOf("pos").forGetter(Post::pos), Codec.INT.fieldOf("sides").forGetter(Post::sides)).apply(i, Post::new));
        }

        public static final Codec<Cuts> CODEC = Post.CODEC.listOf().xmap(posts -> {
            var cuts = new Cuts();
            for (var post : posts) if (post.sides() != 0) cuts.sides.put(post.pos(), post.sides());
            return cuts;
        }, cuts -> cuts.sides.long2IntEntrySet().stream().map(e -> new Post(e.getLongKey(), e.getIntValue())).toList());

        private final Long2IntOpenHashMap sides = new Long2IntOpenHashMap();

        boolean has(BlockPos pos, Direction side) {
            return (sides.get(pos.asLong()) & bit(side)) != 0;
        }

        boolean set(BlockPos pos, Direction side, boolean cut) {
            long key = pos.asLong();
            int before = sides.get(key);
            int after = cut ? before | bit(side) : before & ~bit(side);
            if (after == before) return false;
            if (after == 0) sides.remove(key);
            else sides.put(key, after);
            return true;
        }

        private static int bit(Direction side) {
            return 1 << side.get2DDataValue();
        }

        // for tests
        public List<long[]> all() {
            return sides.long2IntEntrySet().stream().map(e -> new long[] {e.getLongKey(), e.getIntValue()}).toList();
        }
    }

    public static boolean holds(Player player) {
        return ModEnchantments.on(player, ModEnchantments.JOINTLESS, player.getMainHandItem());
    }

    public static boolean isWoodenFence(BlockState state) {
        return state.getBlock() instanceof FenceBlock && state.is(BlockTags.WOODEN_FENCES);
    }

    private static BooleanProperty arm(Direction side) {
        return switch (side) {
            case NORTH -> CrossCollisionBlock.NORTH;
            case EAST -> CrossCollisionBlock.EAST;
            case SOUTH -> CrossCollisionBlock.SOUTH;
            default -> CrossCollisionBlock.WEST;
        };
    }

    public static @Nullable Direction aimedJoint(Player player, Level level, BlockPos pos) {
        if (!holds(player)) return null;
        var state = level.getBlockState(pos);
        if (!isWoodenFence(state)) return null;
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0F, false);
        if (!(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK || !block.getBlockPos().equals(pos)) return null;
        double dx = hit.getLocation().x - pos.getX() - 0.5, dz = hit.getLocation().z - pos.getZ() - 0.5;
        if (Math.abs(dx) <= POST && Math.abs(dz) <= POST) return null;
        Direction side = Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
        if (!state.getValue(arm(side))) return null;
        var neighbor = level.getBlockState(pos.relative(side));
        return isWoodenFence(neighbor) && neighbor.getValue(arm(side.getOpposite())) ? side : null;
    }

    // low priority so claim and protection mods that cancel left clicks go first
    @SubscribeEvent(priority = EventPriority.LOW)
    static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
        if (!AxeHits.starts(event)) return;
        var side = aimedJoint(event.getEntity(), event.getLevel(), event.getPos());
        if (side == null) return;
        var player = AxeHits.claim(event);
        if (player != null) cut(player, player.serverLevel(), event.getPos(), side);
    }

    public static void cut(ServerPlayer player, ServerLevel level, BlockPos pos, Direction side) {
        var other = pos.relative(side);
        var state = level.getBlockState(pos);
        var otherState = level.getBlockState(other);
        // saved first so the shape updates the two setBlocks send each other leave the joint cut
        mark(level, pos, side, true);
        mark(level, other, side.getOpposite(), true);
        level.setBlock(pos, state.setValue(arm(side), false), Block.UPDATE_ALL);
        level.setBlock(other, otherState.setValue(arm(side.getOpposite()), false), Block.UPDATE_ALL);
        var joint = Vec3.atCenterOf(pos).add(side.getStepX() * 0.5, 0.2, side.getStepZ() * 0.5);
        level.playSound(null, joint.x, joint.y, joint.z, state.getSoundType(level, pos, player).getBreakSound(), SoundSource.BLOCKS, 0.8F, 1.3F);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), joint.x, joint.y, joint.z, 12, 0.08, 0.2, 0.08, 0.0);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
        if (!player.isCreative()) player.getMainHandItem().hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
    }

    public static boolean isCut(Level level, BlockPos pos, Direction side) {
        var here = cuts(level, pos);
        var there = cuts(level, pos.relative(side));
        return here != null && there != null && here.has(pos, side) && there.has(pos.relative(side), side.getOpposite());
    }

    public static BlockState keepCut(BlockState before, BlockState updated, Direction side, BlockState neighbor, LevelAccessor accessor, BlockPos pos) {
        if (!side.getAxis().isHorizontal() || !updated.hasProperty(arm(side))) return updated;
        // the client has no saved cuts so two wooden fences unjoined toward each other can only be a cut
        if (accessor.isClientSide()) {
            boolean cutBefore = before.hasProperty(arm(side)) && !before.getValue(arm(side)) && isWoodenFence(before)
                    && isWoodenFence(neighbor) && !neighbor.getValue(arm(side.getOpposite()));
            return cutBefore && updated.getValue(arm(side)) ? updated.setValue(arm(side), false) : updated;
        }
        if (!(accessor instanceof ServerLevel level)) return updated;
        var here = cuts(level, pos);
        if (here == null || !here.has(pos, side)) return updated;
        if (updated.getValue(arm(side)) && isCut(level, pos, side)) return updated.setValue(arm(side), false);
        // the neighbor or its cut went so the joint may form again
        mark(level, pos, side, false);
        return updated;
    }

    private static @Nullable Cuts cuts(Level level, BlockPos pos) {
        var chunk = chunk(level, pos);
        return chunk == null ? null : chunk.getExistingDataOrNull(CUTS.get());
    }

    private static @Nullable LevelChunk chunk(Level level, BlockPos pos) {
        return level instanceof ServerLevel server ? server.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) : null;
    }

    private static void mark(Level level, BlockPos pos, Direction side, boolean cut) {
        var chunk = chunk(level, pos);
        if (chunk == null) return;
        if (!cut && !chunk.hasData(CUTS)) return;
        var data = chunk.getData(CUTS);
        if (data.set(pos, side, cut)) {
            if (data.sides.isEmpty()) chunk.removeData(CUTS);
            chunk.setUnsaved(true);
        }
    }

    private Jointless() {}
}
