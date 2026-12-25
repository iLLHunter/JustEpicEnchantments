package justepicenchantments.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.List;
import java.util.Map;
import justepicenchantments.WolfArmor;
import justepicenchantments.config.JeeConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagLoader;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TagLoader.class)
abstract class TagLoaderMixin {
    @Shadow @Final private String directory;

    // tag files cannot carry conditions so the wolf_armor entry is dropped from enchantable/durability as item tags load
    @ModifyReturnValue(method = "load", at = @At("RETURN"))
    private Map<ResourceLocation, List<TagLoader.EntryWithSource>> justepicenchantments$wolfArmorToggle(
            Map<ResourceLocation, List<TagLoader.EntryWithSource>> tags) {
        if (directory.equals("tags/item") && !JeeConfig.wolfArmorAnvilEnchanting()) {
            var durability = tags.get(WolfArmor.DURABILITY_TAG);
            if (durability != null) durability.removeIf(e -> e.entry().toString().equals("#" + WolfArmor.WOLF_ARMOR.location()));
        }
        return tags;
    }
}
