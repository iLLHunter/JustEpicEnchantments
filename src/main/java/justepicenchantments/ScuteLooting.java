package justepicenchantments;

import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = JustEpicEnchantments.ID)
public final class ScuteLooting {
    public static final float EXTRA_CHANCE = 0.5f;
    // matches brushing an armadillo
    private static final int BRUSH_DAMAGE = 16;

    public static boolean on(LivingEntity source, ItemStack brush) {
        return ModEnchantments.level(source.level().registryAccess(), ModEnchantments.SCUTE_LOOTING, brush, 1) > 0;
    }

    public static void maybeDropExtra(LivingEntity animal, Item scute) {
        if (!animal.level().isClientSide() && animal.getRandom().nextFloat() < EXTRA_CHANCE)
            animal.spawnAtLocation(new ItemStack(scute));
    }

    public static boolean brushTurtle(Turtle turtle) {
        if (turtle.isBaby()) return false;
        turtle.spawnAtLocation(new ItemStack(Items.TURTLE_SCUTE));
        turtle.gameEvent(GameEvent.ENTITY_INTERACT);
        turtle.playSound(SoundEvents.ARMADILLO_BRUSH);
        maybeDropExtra(turtle, Items.TURTLE_SCUTE);
        return true;
    }

    @SubscribeEvent
    static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Turtle turtle)) return;
        var player = event.getEntity();
        var brush = event.getItemStack();
        if (!brush.canPerformAction(ItemAbilities.BRUSH_BRUSH) || !on(player, brush) || turtle.isBaby()) return;
        if (!player.level().isClientSide()) {
            brushTurtle(turtle);
            brush.hurtAndBreak(BRUSH_DAMAGE, player, LivingEntity.getSlotForHand(event.getHand()));
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide()));
        event.setCanceled(true);
    }

    public static void registerDispenserBehavior() {
        DispenseItemBehavior vanilla = DispenserBlock.DISPENSER_REGISTRY.get(Items.BRUSH);
        DispenseItemBehavior enchanted = new OptionalDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack brush) {
                ServerLevel level = source.level();
                var box = new AABB(source.pos().relative(source.state().getValue(DispenserBlock.FACING)));
                for (var armadillo : level.getEntitiesOfClass(Armadillo.class, box, EntitySelector.NO_SPECTATORS)) {
                    if (armadillo.brushOffScute()) {
                        maybeDropExtra(armadillo, Items.ARMADILLO_SCUTE);
                        return damaged(level, brush);
                    }
                }
                for (var turtle : level.getEntitiesOfClass(Turtle.class, box, EntitySelector.NO_SPECTATORS)) {
                    if (brushTurtle(turtle)) return damaged(level, brush);
                }
                setSuccess(false);
                return brush;
            }
        };
        DispenserBlock.registerBehavior(Items.BRUSH, (source, brush) ->
                ModEnchantments.level(source.level().registryAccess(), ModEnchantments.SCUTE_LOOTING, brush, 1) > 0
                        ? enchanted.dispense(source, brush) : vanilla.dispense(source, brush));
    }

    private static ItemStack damaged(ServerLevel level, ItemStack brush) {
        brush.hurtAndBreak(BRUSH_DAMAGE, level, null, item -> {});
        return brush;
    }

    private ScuteLooting() {}
}
