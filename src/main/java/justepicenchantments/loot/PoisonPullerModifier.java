package justepicenchantments.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import justepicenchantments.ModEnchantments;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.Nullable;

public final class PoisonPullerModifier extends LootModifier {
    public static final MapCodec<PoisonPullerModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> codecStart(instance).and(instance.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("from").forGetter(m -> m.from),
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("to").forGetter(m -> m.to))).apply(instance, PoisonPullerModifier::new));

    private final Item from;
    private final Item to;

    public PoisonPullerModifier(LootItemCondition[] conditions, Item from, Item to) {
        super(conditions);
        this.from = from;
        this.to = to;
    }

    public static boolean pulls(HolderLookup.Provider registries, @Nullable ItemStack tool, RandomSource random) {
        int level = ModEnchantments.level(registries, ModEnchantments.POISON_PULLER, tool, ModEnchantments.CHANCE_MAX_LEVEL);
        return level > 0 && random.nextFloat() < ModEnchantments.chance(level);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (loot.stream().noneMatch(stack -> stack.is(from))) return loot;
        if (!pulls(context.getLevel().registryAccess(), tool(context), context.getRandom())) return loot;
        // count kept so fortune and other yield boosts carry over
        for (int i = 0; i < loot.size(); i++) {
            ItemStack stack = loot.get(i);
            if (stack.is(from)) loot.set(i, new ItemStack(to, stack.getCount()));
        }
        return loot;
    }

    // right click harvest mods often build the drops with the player but no tool
    private static @Nullable ItemStack tool(LootContext context) {
        var tool = context.getParamOrNull(LootContextParams.TOOL);
        if (tool != null && !tool.isEmpty()) return tool;
        return context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof LivingEntity harvester ? harvester.getMainHandItem() : tool;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
