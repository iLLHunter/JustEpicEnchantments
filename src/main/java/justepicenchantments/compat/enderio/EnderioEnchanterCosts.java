package justepicenchantments.compat.enderio;

import java.util.Map;
import justepicenchantments.ModEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.Nullable;

// ender io scales its own recipes linearly at n ingredients and 3 lapis per level so mixin.enderio reads these tables instead
public final class EnderioEnchanterCosts {
    // items[i] and lapis[i] hold the cost of level i + 1
    public record Table(int[] items, int[] lapis) {
        public int maxLevel() { return items.length; }

        public int level(int ingredientCount) {
            int level = 0;
            while (level < items.length && ingredientCount >= items[level]) level++;
            return level;
        }

        public int items(int level) { return items[clamp(level)]; }
        public int lapis(int level) { return lapis[clamp(level)]; }
        private int clamp(int level) { return Math.max(1, Math.min(level, items.length)) - 1; }
    }

    private static final Table CHANCE_FIVE_LEVELS = new Table(new int[] {2, 11, 23, 35, 50}, new int[] {9, 21, 37, 44, 63});

    // each recipe json under recipe/enderio carries its first level ingredient count
    public static final Map<ResourceKey<Enchantment>, Table> TABLES = Map.ofEntries(
            Map.entry(ModEnchantments.NOXIOUS_ALLURE, CHANCE_FIVE_LEVELS),   // pufferfish
            Map.entry(ModEnchantments.POISON_PULLER, CHANCE_FIVE_LEVELS),    // poisonous potatoes
            Map.entry(ModEnchantments.BORN_TO_FLY, single(16, 40)),          // phantom membranes
            Map.entry(ModEnchantments.WATER_WORKER, single(16, 30)),         // prismarine bricks
            Map.entry(ModEnchantments.WITHERLESS, single(32, 63)),           // wither roses
            Map.entry(ModEnchantments.WARDENLESS, single(8, 63)),            // echo shards
            Map.entry(ModEnchantments.FROSTPROOF, single(49, 51)),           // blue ice
            Map.entry(ModEnchantments.PIERCELESS, single(16, 51)),           // armadillo scutes
            Map.entry(ModEnchantments.NIGHTVISION, single(27, 40)),          // golden carrots
            Map.entry(ModEnchantments.SCUTE_LOOTING, single(33, 63)),        // turtle scutes
            Map.entry(ModEnchantments.BEST_FRIEND, single(1, 63)),           // wolf armor
            Map.entry(ModEnchantments.HEXLESS, single(16, 63)),              // honey bottles
            Map.entry(ModEnchantments.BLAST_SHELTER, single(12, 40)),        // tnt
            Map.entry(ModEnchantments.SCAREDY_CAT, single(60, 63)),          // raw chicken
            Map.entry(ModEnchantments.LIQUID_SENSORY_DILATION,               // spectral arrows
                    new Table(new int[] {9, 22, 35}, new int[] {18, 44, 64})),
            Map.entry(ModEnchantments.FEAR_ME, single(51, 63)),              // jack o lanterns
            Map.entry(ModEnchantments.TRAJECTORY_SIGHT, single(1, 40)),      // spyglasses at 1 since they are unstackable
            Map.entry(ModEnchantments.ANTI_ARCANUM_DRACO, single(3, 63)),    // dragon eggs
            Map.entry(ModEnchantments.FORKLESS, single(1, 57)),              // tridents at 1 since they are unstackable
            Map.entry(ModEnchantments.THREATSENSE,                           // eyes of ender
                    new Table(new int[] {11, 27, 35}, new int[] {23, 33, 43})),
            Map.entry(ModEnchantments.BARBED_HOOK,                           // cactus
                    new Table(new int[] {8, 20, 40}, new int[] {12, 24, 36})),
            Map.entry(ModEnchantments.DOUBLE_HOOK,                           // tripwire hooks
                    new Table(new int[] {2, 5, 9, 14, 20, 27}, new int[] {8, 14, 20, 27, 34, 42})),
            Map.entry(ModEnchantments.ABUNDANCE,                             // sea pickles
                    new Table(new int[] {4, 10, 18, 28, 40, 54}, new int[] {12, 22, 33, 44, 54, 64})),
            Map.entry(ModEnchantments.PRISTINE_RECOVERY,                     // nautilus shells
                    new Table(new int[] {1, 2, 4, 6, 9}, new int[] {14, 24, 34, 44, 54})),
            Map.entry(ModEnchantments.NIGHTCRAWLER,                          // glow ink sacs
                    new Table(new int[] {4, 10, 18}, new int[] {14, 27, 40})),
            Map.entry(ModEnchantments.JUNKLESS, single(1, 63)),             // heart of the sea
            Map.entry(ModEnchantments.MAGNETIC,                              // compasses
                    new Table(new int[] {3, 6, 9, 14, 20}, new int[] {13, 23, 33, 44, 57})),
            Map.entry(ModEnchantments.INDIVISIBLE, single(4, 20)),           // slime blocks
            Map.entry(ModEnchantments.SHELL_STRIKE, single(2, 40)),          // shulker shells
            Map.entry(ModEnchantments.ANTI_INVISIBILITY, single(16, 57)),    // fermented spider eyes
            Map.entry(ModEnchantments.WEBCLEAVER, single(16, 40)),           // cobwebs
            Map.entry(ModEnchantments.CLIPLESS,                              // iron bars
                    new Table(new int[] {12, 24, 40}, new int[] {23, 40, 57})),
            Map.entry(ModEnchantments.CULLING, single(32, 20)),              // wheat
            Map.entry(ModEnchantments.BLEEDING_WOUNDS,                       // pointed dripstone
                    new Table(new int[] {4, 10, 18, 28, 40}, new int[] {12, 22, 33, 44, 54})),
            Map.entry(ModEnchantments.WINGLESS,                              // chains
                    new Table(new int[] {3, 8, 16}, new int[] {9, 21, 37})),
            Map.entry(ModEnchantments.HATCHET_FLURRY, single(8, 57)),        // breeze rods
            Map.entry(ModEnchantments.HATCHET_FURY,                          // rabbit feet
                    new Table(new int[] {3, 6, 12}, new int[] {23, 40, 57})),
            Map.entry(ModEnchantments.PRECISION_HEWING, single(32, 20)),     // wooden slabs of any wood
            Map.entry(ModEnchantments.JOINTLESS, single(32, 20)),            // wooden fences of any wood
            Map.entry(ModEnchantments.PARTITIONER, single(16, 20)),          // wooden chests of any wood
            Map.entry(ModEnchantments.HOOKED_EDGE, single(8, 57)),           // sticky pistons
            Map.entry(ModEnchantments.BRUTAL_INTERRUPTION, single(1, 57)),   // crossbows at 1 since they are unstackable
            Map.entry(ModEnchantments.SHIELDBREAKER,                         // shields which are unstackable
                    new Table(new int[] {1, 2, 3}, new int[] {33, 48, 63})),
            Map.entry(ModEnchantments.SUSSY,                                 // moss blocks
                    new Table(new int[] {6, 14, 24, 36, 50, 64}, new int[] {12, 22, 33, 44, 54, 64})),
            Map.entry(ModEnchantments.WAX_RECLAMATION,                       // waxed copper blocks of any oxidation
                    new Table(new int[] {2, 5, 10, 16}, new int[] {9, 21, 37, 50})));

    public static @Nullable Table of(Holder<Enchantment> enchantment) {
        return enchantment.unwrapKey().map(TABLES::get).orElse(null);
    }

    private static Table single(int items, int lapis) {
        return new Table(new int[] {items}, new int[] {lapis});
    }

    private EnderioEnchanterCosts() {}
}
