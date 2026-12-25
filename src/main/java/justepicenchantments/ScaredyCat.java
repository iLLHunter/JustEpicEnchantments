package justepicenchantments;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class ScaredyCat {
    public static final float CREEPER_DISTANCE = 6.0f;
    public static final double PHANTOM_DISTANCE = 16.0;

    @SubscribeEvent
    static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Creeper creeper)) return;
        // priority distance and speeds match the cat avoidance goal of the creeper
        creeper.goalSelector.addGoal(3, new AvoidEntityGoal<>(creeper, Player.class, ScaredyCat::worn, CREEPER_DISTANCE,
                1.0, 1.2, EntitySelector.NO_CREATIVE_OR_SPECTATOR::test));
    }

    // called once a second while a phantom swoops
    public static boolean scaresPhantom(Phantom phantom) {
        var wearers = phantom.level().getEntitiesOfClass(Player.class, phantom.getBoundingBox().inflate(PHANTOM_DISTANCE),
                player -> player.isAlive() && worn(player));
        for (Player wearer : wearers) hiss(wearer);
        return !wearers.isEmpty();
    }

    // source volume and pitch from Cat.hiss
    public static void hiss(Player wearer) {
        wearer.level().playSound(null, wearer.getX(), wearer.getY(), wearer.getZ(), ModSounds.SCAREDY_CAT_HISS.value(), SoundSource.NEUTRAL,
                1.0f, (wearer.getRandom().nextFloat() - wearer.getRandom().nextFloat()) * 0.2f + 1.0f);
    }

    public static boolean worn(LivingEntity entity) {
        return ModEnchantments.has(entity, ModEnchantments.SCAREDY_CAT);
    }

    private ScaredyCat() {}
}
