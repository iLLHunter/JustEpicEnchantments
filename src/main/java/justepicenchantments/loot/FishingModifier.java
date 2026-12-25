package justepicenchantments.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import justepicenchantments.ModEnchantments;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

// one modifier so the catch steps keep their order since separate global modifiers can run in any order once other mods add theirs
public final class FishingModifier extends LootModifier {
    public static final MapCodec<FishingModifier> CODEC =
            RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, FishingModifier::new));

    public static final int PRISTINE_MAX_LEVEL = 5;

    public static int repaired(int damage, int level) {
        return Math.round(damage * (1f - 0.20f * Math.min(level, PRISTINE_MAX_LEVEL)));
    }

    public FishingModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        int pristine = level(context, ModEnchantments.PRISTINE_RECOVERY, PRISTINE_MAX_LEVEL);
        if (pristine > 0) for (var stack : loot) if (stack.isDamageableItem()) stack.setDamageValue(repaired(stack.getDamageValue(), pristine));
        if (!FishCatch.isFish(loot)) return loot;
        if (rollsPufferfish(context)) loot.replaceAll(FishingModifier::pufferfish);
        doubleHook(loot, context);
        int abundance = level(context, ModEnchantments.ABUNDANCE, FishCatch.MAX_LEVEL);
        int extra = abundance > 0 ? FishCatch.abundanceExtra(abundance, context.getRandom()) : 0;
        if (extra > 0) for (var stack : loot) if (stack.is(FishCatch.FISH)) stack.grow(extra);
        return loot;
    }

    @SuppressWarnings("deprecation")   // a raw roll keeps loot modifiers off the fish sub table and the context table id as is
    private static void doubleHook(ObjectArrayList<ItemStack> loot, LootContext context) {
        int level = level(context, ModEnchantments.DOUBLE_HOOK, FishCatch.MAX_LEVEL);
        if (level <= 0 || context.getRandom().nextFloat() >= FishCatch.doubleHookChance(level)) return;
        var table = context.getLevel().getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING_FISH);
        boolean pufferfish = rollsPufferfish(context);
        table.getRandomItemsRaw(context, stack -> loot.add(pufferfish ? pufferfish(stack) : stack));
    }

    private static boolean rollsPufferfish(LootContext context) {
        int level = level(context, ModEnchantments.NOXIOUS_ALLURE, ModEnchantments.CHANCE_MAX_LEVEL);
        return level > 0 && context.getRandom().nextFloat() < ModEnchantments.chance(level);
    }

    private static ItemStack pufferfish(ItemStack stack) {
        return stack.is(FishCatch.FISH) && !stack.is(Items.PUFFERFISH) ? new ItemStack(Items.PUFFERFISH, stack.getCount()) : stack;
    }

    private static int level(LootContext context, ResourceKey<Enchantment> key, int cap) {
        return ModEnchantments.level(context.getLevel().registryAccess(), key, context.getParamOrNull(LootContextParams.TOOL), cap);
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
