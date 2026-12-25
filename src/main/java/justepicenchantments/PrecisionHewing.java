package justepicenchantments;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class PrecisionHewing {
    // keyed per recipe manager since client and server each have their own
    private static final Map<RecipeManager, Map<Block, Block>> SLABS = Collections.synchronizedMap(new WeakHashMap<>());

    public record Split(BlockState kept, BlockState cut) {}

    public static boolean holds(Player player) {
        return ModEnchantments.on(player, ModEnchantments.PRECISION_HEWING, player.getMainHandItem());
    }

    public static boolean hew(Player player, Level level, BlockPos pos) {
        if (!holds(player)) return false;
        var state = level.getBlockState(pos);
        var split = split(player, level, pos, state);
        if (split == null) return false;
        level.setBlock(pos, split.kept(), level.isClientSide ? Block.UPDATE_ALL_IMMEDIATE : Block.UPDATE_ALL);
        // 2001 plays the break particles and sound of the cut half
        level.levelEvent(player, 2001, pos, Block.getId(split.cut()));
        if (level instanceof ServerLevel server && player instanceof ServerPlayer serverPlayer) {
            server.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state));
            if (!serverPlayer.isCreative()) {
                ItemStack tool = player.getMainHandItem();
                ItemStack used = tool.copy();
                boolean harvest = state.canHarvestBlock(level, pos, player);
                tool.mineBlock(level, state, pos, player);
                // stat hunger and drop as for a single slab
                if (harvest) split.cut().getBlock().playerDestroy(level, player, pos, split.cut(), null, used);
                if (tool.isEmpty() && !used.isEmpty()) EventHooks.onPlayerDestroyItem(player, used, InteractionHand.MAIN_HAND);
            }
        }
        return true;
    }

    public static @Nullable Split split(Player player, Level level, BlockPos pos, BlockState state) {
        boolean doubleSlab = state.is(BlockTags.WOODEN_SLABS) && state.hasProperty(SlabBlock.TYPE) && state.getValue(SlabBlock.TYPE) == SlabType.DOUBLE;
        Block slab = doubleSlab ? null : state.is(BlockTags.PLANKS) ? slabFor(level, state.getBlock()) : null;
        if (!doubleSlab && slab == null) return null;
        Boolean top = aimsAtTop(player, pos);
        if (top == null) return null;
        SlabType keep = top ? SlabType.BOTTOM : SlabType.TOP, cut = top ? SlabType.TOP : SlabType.BOTTOM;
        BlockState base = doubleSlab ? state : slab.defaultBlockState();
        if (base.hasProperty(SlabBlock.WATERLOGGED)) base = base.setValue(SlabBlock.WATERLOGGED, false);
        return new Split(base.setValue(SlabBlock.TYPE, keep), base.setValue(SlabBlock.TYPE, cut));
    }

    static @Nullable Boolean aimsAtTop(Player player, BlockPos pos) {
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0F, false);
        if (!(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK || !block.getBlockPos().equals(pos)) return null;
        return hit.getLocation().y - pos.getY() > 0.5;
    }

    public static @Nullable Block slabFor(Level level, Block planks) {
        var recipes = level.getRecipeManager();
        var slabs = SLABS.computeIfAbsent(recipes, r -> crafted(level, r));
        var slab = slabs.get(planks);
        if (slab != null) return slab;
        var id = BuiltInRegistries.BLOCK.getKey(planks);
        if (!id.getPath().endsWith("_planks")) return null;
        var named = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), id.getPath().substring(0, id.getPath().length() - "planks".length()) + "slab");
        return BuiltInRegistries.BLOCK.getOptional(named).filter(PrecisionHewing::isWoodenSlab).orElse(null);
    }

    private static Map<Block, Block> crafted(Level level, RecipeManager recipes) {
        Map<Block, Block> slabs = new HashMap<>();
        for (var holder : recipes.getAllRecipesFor(RecipeType.CRAFTING)) {
            var recipe = holder.value();
            if (!(recipe.getResultItem(level.registryAccess()).getItem() instanceof BlockItem result) || !isWoodenSlab(result.getBlock())) continue;
            var ingredients = recipe.getIngredients().stream().filter(i -> !i.isEmpty()).toList();
            if (ingredients.isEmpty() || ingredients.stream().anyMatch(i -> !same(i, ingredients.getFirst()))) continue;
            for (var stack : ingredients.getFirst().getItems())
                if (stack.getItem() instanceof BlockItem planks && planks.getBlock().defaultBlockState().is(BlockTags.PLANKS))
                    slabs.putIfAbsent(planks.getBlock(), result.getBlock());
        }
        return slabs;
    }

    private static boolean same(Ingredient a, Ingredient b) {
        var x = a.getItems();
        var y = b.getItems();
        if (x.length != y.length) return false;
        for (int i = 0; i < x.length; i++) if (x[i].getItem() != y[i].getItem()) return false;
        return true;
    }

    private static boolean isWoodenSlab(Block block) {
        var state = block.defaultBlockState();
        return state.is(BlockTags.WOODEN_SLABS) && state.hasProperty(SlabBlock.TYPE);
    }

    @SubscribeEvent
    static void onTagsUpdated(TagsUpdatedEvent event) {
        SLABS.clear();
    }

    private PrecisionHewing() {}
}
