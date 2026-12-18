package com.lombinaxmasson.gt6ktfruaddon.heat;

import java.util.List;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.RecipeRunner;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.Slots;
import com.lombinaxmasson.gt6ktfruaddon.recipe.RecipeMaps;
import gregtech.api.addon.platform.AddonTool;
import gregtech.api.addon.platform.AddonRecipes;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.machine.MachineFace;
import gregtech.api.multiblock.PortChannel;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Both heaters use a fixed parallel count and advance at most one recipe tick per tick. */
abstract class Heater extends BehaviorBase {
    private AddonRecipes.Line previous;
    private String recipeKey;
    private final RecipeRunner recipes = new RecipeRunner(
            new Slots(List.of(), List.of(), List.of(0), List.of(1)), List.of(RecipeMaps.FLUID_HEATING));

    @Override
    public boolean canFill(MachineBehaviorContext context, int tank, FluidStack stack) {
        return tank == 0 && stack != null && !stack.isEmpty();
    }

    @Override
    public boolean onTool(MachineBehaviorContext context, AddonTool tool, Player player, InteractionHand hand, MachineFace face) {
        if (tool != AddonTool.SCREWDRIVER) return false;
        context.panel().setToggle(0, !context.panel().toggle(0));
        return true;
    }

    void output(MachineBehaviorContext context, long rate, long liquidRate, int reservePackets) {
        context.state().setLong("rate", rate);
        boolean liquid = context.panel().toggle(0);
        if (liquid) heat(context, liquidRate);
        else {
            context.panel().working(context.energy().mainStored() > 0);
            context.panel().setProgress(0);
        }
        boolean send = !liquid && rate > 0 && context.energy().mainStored() > rate * reservePackets;
        if (!send && context.fluids().snapshot(1).isEmpty()) return;
        for (var cell : context.structure().cells()) {
            if (!cell.role().allows(PortChannel.ENERGY_OUTPUT)) continue;
            var pos = cell.pos().above();
            if (!context.level().isLoaded(pos)) continue;
            if (send && context.energy().mainStored() > rate)
                context.energy().emitTo(pos, Direction.DOWN, rate, 1);
            var fluid = context.fluids().snapshot(1);
            if (fluid.isEmpty()) continue;
            var sink = context.level().getCapability(Capabilities.FluidHandler.BLOCK, pos, Direction.DOWN);
            if (sink == null) continue;
            int moved = sink.fill(fluid, IFluidHandler.FluidAction.EXECUTE);
            if (moved > 0) context.fluids().drain(1, moved, false);
        }
    }

    static int parallel(long rate, long cost, int inputs, int outputs) {
        return cost <= 0 ? 0 : (int) Math.min(rate / cost, Math.min(inputs, outputs));
    }

    private void heat(MachineBehaviorContext context, long rate) {
        var state = context.state();
        var line = recipes.find(context);
        if (line == null || line.fluidInputs().length != 1 || line.fluidOutputs().length != 1) return;
        var in = line.fluidInputs()[0];
        var out = line.fluidOutputs()[0];
        var tanks = context.fluids();
        if (in == null || out == null || in.isEmpty() || out.isEmpty()) return;
        if (previous != line) {
            var lookup = context.level().registryAccess();
            recipeKey = in.saveOptional(lookup) + "/" + out.saveOptional(lookup)
                    + "/" + line.duration() + "/" + line.energyPerTick();
            previous = line;
        }
        if (!recipeKey.equals(state.getString("heating"))) {
            state.setString("heating", recipeKey);
            state.setLong("heatingTicks", 0);
        }
        int n = parallel(rate, line.energyPerTick(), tanks.snapshot(0).getAmount() / in.getAmount(),
                tanks.fill(1, out.copyWithAmount(tanks.capacity(1)), true) / out.getAmount());
        long ticks = state.getLong("heatingTicks");
        if (ticks > 0) {
            if (n < state.getInt("parallel")) return;
            n = state.getInt("parallel");
        }
        if (n <= 0 || !context.energy().consumeMain(line.energyPerTick() * n)) return;
        state.setInt("parallel", n);
        if (++ticks >= line.duration()) {
            tanks.drain(0, n * in.getAmount(), false);
            tanks.fill(1, out.copyWithAmount(n * out.getAmount()), false);
            ticks = 0;
        }
        state.setLong("heatingTicks", ticks);
        context.panel().working(true);
        context.panel().setProgress(ticks / (float) Math.max(1, line.duration()));
    }
}
