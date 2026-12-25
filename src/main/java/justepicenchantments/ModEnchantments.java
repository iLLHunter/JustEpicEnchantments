package justepicenchantments;

import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.jetbrains.annotations.Nullable;

public final class ModEnchantments {
    public static final ResourceKey<Enchantment> NOXIOUS_ALLURE = key("noxious_allure");
    public static final ResourceKey<Enchantment> POISON_PULLER = key("poison_puller");
    public static final ResourceKey<Enchantment> BORN_TO_FLY = key("born_to_fly");
    public static final ResourceKey<Enchantment> WATER_WORKER = key("water_worker");
    public static final ResourceKey<Enchantment> WITHERLESS = key("witherless");
    public static final ResourceKey<Enchantment> WARDENLESS = key("wardenless");
    public static final ResourceKey<Enchantment> FROSTPROOF = key("frostproof");
    public static final ResourceKey<Enchantment> PIERCELESS = key("pierceless");
    public static final ResourceKey<Enchantment> NIGHTVISION = key("nightvision");
    public static final ResourceKey<Enchantment> SCUTE_LOOTING = key("scute_looting");
    public static final ResourceKey<Enchantment> BEST_FRIEND = key("best_friend");
    public static final ResourceKey<Enchantment> HEXLESS = key("hexless");
    public static final ResourceKey<Enchantment> SCAREDY_CAT = key("scaredy_cat");
    public static final ResourceKey<Enchantment> LIQUID_SENSORY_DILATION = key("liquid_sensory_dilation");
    public static final ResourceKey<Enchantment> FEAR_ME = key("fear_me");
    public static final ResourceKey<Enchantment> ANTI_ARCANUM_DRACO = key("anti_arcanum_draco");
    public static final ResourceKey<Enchantment> FORKLESS = key("forkless");
    public static final ResourceKey<Enchantment> SHOCKWAVE = key("shockwave");
    public static final ResourceKey<Enchantment> THREATSENSE = key("threatsense");
    public static final ResourceKey<Enchantment> BARBED_HOOK = key("barbed_hook");
    public static final ResourceKey<Enchantment> DOUBLE_HOOK = key("double_hook");
    public static final ResourceKey<Enchantment> ABUNDANCE = key("abundance");
    public static final ResourceKey<Enchantment> PRISTINE_RECOVERY = key("pristine_recovery");
    public static final ResourceKey<Enchantment> NIGHTCRAWLER = key("nightcrawler");
    public static final ResourceKey<Enchantment> JUNKLESS = key("junkless");
    public static final ResourceKey<Enchantment> MAGNETIC = key("magnetic");
    public static final ResourceKey<Enchantment> ANTI_INVISIBILITY = key("anti_invisibility");
    public static final ResourceKey<Enchantment> BLEEDING_WOUNDS = key("bleeding_wounds");
    public static final ResourceKey<Enchantment> CLIPLESS = key("clipless");
    public static final ResourceKey<Enchantment> CULLING = key("culling");
    public static final ResourceKey<Enchantment> INDIVISIBLE = key("indivisible");
    public static final ResourceKey<Enchantment> SHELL_STRIKE = key("shell_strike");
    public static final ResourceKey<Enchantment> WEBCLEAVER = key("webcleaver");
    public static final ResourceKey<Enchantment> WINGLESS = key("wingless");
    public static final ResourceKey<Enchantment> HATCHET_FLURRY = key("hatchet_flurry");
    public static final ResourceKey<Enchantment> HATCHET_FURY = key("hatchet_fury");
    public static final ResourceKey<Enchantment> PRECISION_HEWING = key("precision_hewing");
    public static final ResourceKey<Enchantment> JOINTLESS = key("jointless");
    public static final ResourceKey<Enchantment> PARTITIONER = key("partitioner");
    public static final ResourceKey<Enchantment> HOOKED_EDGE = key("hooked_edge");
    public static final ResourceKey<Enchantment> SHIELDBREAKER = key("shieldbreaker");
    public static final ResourceKey<Enchantment> BRUTAL_INTERRUPTION = key("brutal_interruption");
    public static final ResourceKey<Enchantment> WAX_RECLAMATION = key("wax_reclamation");
    public static final ResourceKey<Enchantment> BLAST_SHELTER = key("blast_shelter");
    public static final ResourceKey<Enchantment> TRAJECTORY_SIGHT = key("trajectory_sight");
    public static final ResourceKey<Enchantment> SUSSY = key("sussy");
    public static final ResourceKey<Enchantment> THREE = key("three");

    public record Gear(String heading, List<ResourceKey<Enchantment>> enchantments) {}

    // switch order in the config file where a new enchantment goes into the list for its gear alphabetically
    public static final List<Gear> BY_GEAR = List.of(
            new Gear("Helmets", List.of(LIQUID_SENSORY_DILATION, NIGHTVISION, THREATSENSE, WARDENLESS)),
            new Gear("Chestplates", List.of(ANTI_ARCANUM_DRACO, BORN_TO_FLY, FORKLESS, PIERCELESS, WITHERLESS)),
            new Gear("Leggings", List.of(FROSTPROOF, MAGNETIC, SCAREDY_CAT)),
            new Gear("Boots", List.of(SHOCKWAVE, WATER_WORKER)),
            new Gear("Wolf armor", List.of(BEST_FRIEND, HEXLESS)),
            new Gear("Shields", List.of(BLAST_SHELTER)),
            new Gear("Swords", List.of(ANTI_INVISIBILITY, BLEEDING_WOUNDS, CLIPLESS, CULLING, INDIVISIBLE, SHELL_STRIKE, WEBCLEAVER, WINGLESS)),
            new Gear("Axes", List.of(HATCHET_FLURRY, HATCHET_FURY, HOOKED_EDGE, JOINTLESS, PARTITIONER, PRECISION_HEWING, SHIELDBREAKER, WAX_RECLAMATION)),
            new Gear("Swords and axes", List.of(BRUTAL_INTERRUPTION)),
            new Gear("Bows", List.of(FEAR_ME)),
            new Gear("Bows and crossbows", List.of(TRAJECTORY_SIGHT)),
            new Gear("Fishing rods", List.of(ABUNDANCE, BARBED_HOOK, DOUBLE_HOOK, JUNKLESS, NIGHTCRAWLER, NOXIOUS_ALLURE, PRISTINE_RECOVERY)),
            new Gear("Hoes", List.of(POISON_PULLER)),
            new Gear("Brushes", List.of(SCUTE_LOOTING, SUSSY)),
            new Gear("Grenade launchers (Gascraft)", List.of(THREE)));

    public static final List<ResourceKey<Enchantment>> ALL = BY_GEAR.stream().flatMap(g -> g.enchantments().stream()).toList();

    // noxious allure and poison puller
    public static final int CHANCE_MAX_LEVEL = 5;
    public static final float CHANCE_PER_LEVEL = 0.10f;

    // the cap holds an effect at its designed level under the raised maximums of apothic enchanting or the enchant command
    public static int level(HolderLookup.Provider registries, ResourceKey<Enchantment> key, @Nullable ItemStack stack, int cap) {
        if (stack == null || stack.isEmpty()) return 0;
        return registries.lookup(Registries.ENCHANTMENT).flatMap(lookup -> lookup.get(key))
                .map(holder -> Math.min(stack.getEnchantmentLevel(holder), cap)).orElse(0);
    }

    public static boolean on(Entity holder, ResourceKey<Enchantment> key, @Nullable ItemStack stack) {
        return level(holder.registryAccess(), key, stack, 1) > 0;
    }

    public static @Nullable ItemStack meleeWeapon(DamageSource source) {
        var attacker = source.getEntity();
        return attacker != null && source.getDirectEntity() == attacker ? source.getWeaponItem() : null;
    }

    public static int level(LivingEntity entity, ResourceKey<Enchantment> key, int cap) {
        return entity.level().registryAccess().lookup(Registries.ENCHANTMENT).flatMap(lookup -> lookup.get(key))
                .map(holder -> Math.min(EnchantmentHelper.getEnchantmentLevel(holder, entity), cap)).orElse(0);
    }

    public static boolean has(LivingEntity entity, ResourceKey<Enchantment> key) {
        return level(entity, key, 1) > 0;
    }

    public static float chance(int level) {
        return Math.min(level, CHANCE_MAX_LEVEL) * CHANCE_PER_LEVEL;
    }

    private static ResourceKey<Enchantment> key(String path) {
        return ResourceKey.create(Registries.ENCHANTMENT, JustEpicEnchantments.id(path));
    }

    private ModEnchantments() {}
}
