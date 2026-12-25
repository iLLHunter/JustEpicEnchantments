package justepicenchantments;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public final class WolfArmor {
    public static final TagKey<Item> WOLF_ARMOR = TagKey.create(Registries.ITEM, JustEpicEnchantments.id("wolf_armor"));
    // our data puts wolf armor in this tag and disableWolfArmorAnvilEnchanting takes it back out
    public static final ResourceLocation DURABILITY_TAG = ResourceLocation.withDefaultNamespace("enchantable/durability");
    // enchantments useless to a wolf such as mending since wolves never pick up experience
    public static final TagKey<Enchantment> NOT_ON_WOLF_ARMOR = TagKey.create(Registries.ENCHANTMENT, JustEpicEnchantments.id("not_on_wolf_armor"));
    public static final TagKey<DamageType> BEST_FRIEND_ABSORBS =
            TagKey.create(Registries.DAMAGE_TYPE, JustEpicEnchantments.id("best_friend_absorbs"));
    public static final TagKey<DamageType> HEXLESS_ABSORBS =
            TagKey.create(Registries.DAMAGE_TYPE, JustEpicEnchantments.id("hexless_absorbs"));

    // both tags hold damage types that the vanilla bypasses_wolf_armor tag lets through
    public static boolean absorbs(Wolf wolf, DamageSource source) {
        return source.is(BEST_FRIEND_ABSORBS) && ModEnchantments.has(wolf, ModEnchantments.BEST_FRIEND)
                || source.is(HEXLESS_ABSORBS) && ModEnchantments.has(wolf, ModEnchantments.HEXLESS);
    }

    public static boolean isWolfArmor(ItemStack stack) {
        return stack.is(WOLF_ARMOR);
    }

    private WolfArmor() {}
}
