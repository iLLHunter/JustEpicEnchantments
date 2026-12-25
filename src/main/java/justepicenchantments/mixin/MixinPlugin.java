package justepicenchantments.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class MixinPlugin implements IMixinConfigPlugin {
    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName) { return true; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        var mixins = new ArrayList<String>();
        if (loaded("enderio")) mixins.addAll(List.of("enderio.EnchanterRecipeMixin", "enderio.WrappedEnchanterRecipeMixin"));
        if (loaded("dragonfight")) mixins.add("dragonfight.DragonFightManagerCustomMixin");
        if (loaded("farmersdelight")) mixins.add("farmersdelight.TomatoBlockMixin");
        if (loaded("lootr")) mixins.add("lootr.DefaultBrushableLootFillerMixin");
        return mixins.isEmpty() ? null : mixins;
    }

    private static boolean loaded(String modId) {
        return LoadingModList.get().getModFileById(modId) != null;
    }

    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
    @Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
