package justepicenchantments.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import justepicenchantments.compat.Integration;
import net.neoforged.neoforge.common.conditions.ICondition;

public record RecipeEnabledCondition(Integration integration, String enchantment) implements ICondition {
    public static final MapCodec<RecipeEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Integration.CODEC.fieldOf("integration").forGetter(RecipeEnabledCondition::integration),
            Codec.STRING.fieldOf("enchantment").forGetter(RecipeEnabledCondition::enchantment)
    ).apply(instance, RecipeEnabledCondition::new));

    @Override
    public boolean test(IContext context) {
        return JeeConfig.recipeEnabled(integration, enchantment);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
