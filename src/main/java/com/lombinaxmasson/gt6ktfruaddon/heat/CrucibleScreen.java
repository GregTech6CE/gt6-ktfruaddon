package com.lombinaxmasson.gt6ktfruaddon.heat;

import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineStructure;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.addon.recipe.CrucibleMold;
import gregtech.api.multiblock.StructureRole;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Screen faces point away from the five-by-five base. Each screen owns one automatic request bit. */
@EventBusSubscriber(modid = Ktfru.MODID)
public final class CrucibleScreen {
    private static final ResourceLocation SCREEN = ResourceLocation.fromNamespaceAndPath(Ktfru.MODID, "crucible_screen");
    private static final String AUTO = "screen.auto";

    private CrucibleScreen() {}

    private static BlockPos center(MachineBehaviorContext context) {
        return context.pos().relative(context.facing().getOpposite(), 2);
    }

    static Direction front(BlockPos center, BlockPos screen) {
        int x = screen.getX() - center.getX(), z = screen.getZ() - center.getZ();
        if (screen.getY() != center.getY()) return null;
        if (Math.abs(x) == 2 && Math.abs(z) < 2) return x > 0 ? Direction.EAST : Direction.WEST;
        if (Math.abs(z) == 2 && Math.abs(x) < 2) return z > 0 ? Direction.SOUTH : Direction.NORTH;
        return null;
    }

    static int bit(BlockPos center, BlockPos screen) {
        return 1 << ((screen.getX() - center.getX() + 2) * 5 + screen.getZ() - center.getZ() + 2);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void request(PlayerInteractEvent.RightClickBlock event) {
        var level = event.getLevel();
        var screen = event.getPos();
        var player = event.getEntity();
        if (level.isClientSide || !event.getItemStack().isEmpty() || event.getUseBlock() == TriState.FALSE
                || player.isSpectator() || !player.getAbilities().mayBuild || !level.isLoaded(screen)
                || !SCREEN.equals(BuiltInRegistries.BLOCK.getKey(level.getBlockState(screen).getBlock()))) return;
        var machine = MachineStructure.controller(level, screen);
        if (machine == null || !(machine.behavior() instanceof Crucible crucible)
                || !level.mayInteract(player, screen) || !level.mayInteract(player, screen.below())) return;
        BlockPos center = center(machine);
        var hit = event.getHitVec();
        if (hit.getDirection() != front(center, screen)) return;
        double y = hit.getLocation().y - screen.getY();
        if (y < 1D / 16) return;
        if (y > 15D / 16) {
            int bit = bit(center, screen);
            int next = machine.state().getInt(AUTO) ^ bit;
            machine.state().setInt(AUTO, next);
            player.displayClientMessage(Component.translatable((next & bit) == 0 ? "options.off" : "options.on"), true);
        } else {
            pour(machine, crucible, screen);
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    static void automatic(MachineBehaviorContext context, Crucible crucible) {
        int mask = context.state().getInt(AUTO);
        if (mask == 0 || context.level().getGameTime() % 5 != 0) return;
        BlockPos center = center(context);
        for (var cell : context.structure().cells()) {
            var screen = cell.pos();
            if (cell.role() != StructureRole.CASING || front(center, screen) == null
                    || (mask & bit(center, screen)) == 0 || context.level().hasNeighborSignal(screen)) continue;
            pour(context, crucible, screen);
        }
    }

    private static void pour(MachineBehaviorContext context, Crucible crucible, BlockPos screen) {
        var pos = screen.below();
        if (context.level().isLoaded(pos) && context.level().getBlockEntity(pos) instanceof CrucibleMold mold)
            crucible.fillMoldAtSide(context, mold, Direction.DOWN, Direction.UP);
    }
}
