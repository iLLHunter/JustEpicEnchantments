package justepicenchantments.compat;

import com.mojang.serialization.Codec;
import justepicenchantments.ModEnchantments;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.enchantment.Enchantment;

public enum Integration implements StringRepresentable {
    ENDERIO_ENCHANTER("enderio_enchanter", "enderio", "Ender IO Enchanter", "enderio/enchanting"),
    MYSTICALAGRICULTURE_ENCHANTER("mysticalagriculture_enchanter", "mysticalagriculture", "Mystical Agriculture Enchanter",
            "mysticalagriculture/enchanter"),
    ARS_NOUVEAU_APPARATUS("ars_nouveau_apparatus", "ars_nouveau", "Ars Nouveau Enchanting Apparatus", "ars_nouveau/apparatus"),
    ENCHANTMENT_INFUSION("enchantment_infusion", "enchantment_infusion", "Enchantment Infusion", "enchantment_infusion");

    public static final Codec<Integration> CODEC = StringRepresentable.fromEnum(Integration::values);

    private final String id;
    private final String modId;
    private final String displayName;
    private final String folder;

    Integration(String id, String modId, String displayName, String folder) {
        this.id = id;
        this.modId = modId;
        this.displayName = displayName;
        this.folder = folder;
    }

    public String id() { return id; }

    public String modId() { return modId; }

    public String displayName() { return displayName; }

    public String folder() { return folder; }

    @Override
    public String getSerializedName() { return id; }

    // shockwave and three come from end city chests instead
    public static boolean makes(ResourceKey<Enchantment> key) {
        return key != ModEnchantments.SHOCKWAVE && key != ModEnchantments.THREE;
    }
}
