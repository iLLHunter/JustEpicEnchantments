package justepicenchantments.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;

public record EnchantmentEnabledCondition(String enchantment) implements ICondition {
    public static final MapCodec<EnchantmentEnabledCondition> CODEC =
            Codec.STRING.fieldOf("enchantment").xmap(EnchantmentEnabledCondition::new, EnchantmentEnabledCondition::enchantment);

    // a client joining a server evaluates this with an empty context and the server has already decided so it passes
    @Override
    public boolean test(IContext context) {
        return context == IContext.EMPTY || JeeConfig.enchantmentEnabled(enchantment);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
