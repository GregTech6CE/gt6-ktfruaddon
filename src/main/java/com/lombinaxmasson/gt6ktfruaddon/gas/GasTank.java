package com.lombinaxmasson.gt6ktfruaddon.gas;

import com.gregtech.gregtech.api.addon.platform.AddonFluids;
import com.gregtech.gregtech.api.addon.platform.MachineBehaviorContext;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;

import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Large compressed-gas valve. The source tank only accepts gas from a compressor
 * and pushes whatever is stored into the fluid handler on its front. This valve
 * accepts gas from pipes into its own tanks, and each tick offers the front
 * neighbor a compressed-gas drum fill. A pipe or an ordinary tank on that face
 * accepts nothing from {@code pushCompressedGas}; pipes can still pull because
 * the tanks are {@code ANY}.
 */
public final class GasTank extends BehaviorBase {
    @Override
    public void tick(MachineBehaviorContext context) {
        if (!context.structureFormed()) {
            context.working(false);
            context.setProgress(0);
            return;
        }
        voidNonGas(context);
        boolean pushed = pushFront(context);
        context.working(pushed);
        context.setProgress(fillFraction(context));
    }

    @Override
    public boolean canFill(MachineBehaviorContext context, int tank, FluidStack stack) {
        if (!AddonFluids.gas(stack)) return false;
        FluidStack resident = resident(context);
        if (!resident.isEmpty() && !FluidStack.isSameFluidSameComponents(resident, stack)) return false;
        FluidStack here = context.fluid(tank);
        return here.isEmpty() || FluidStack.isSameFluidSameComponents(here, stack);
    }

    private static void voidNonGas(MachineBehaviorContext context) {
        for (int tank = 0; tank < context.tanks(); tank++) {
            FluidStack fluid = context.fluid(tank);
            if (!fluid.isEmpty() && !AddonFluids.gas(fluid)) {
                context.drain(tank, fluid.getAmount(), false);
            }
        }
    }

    /** Offers the first occupied tank to the compressed drum in front. */
    private static boolean pushFront(MachineBehaviorContext context) {
        for (int tank = 0; tank < context.tanks(); tank++) {
            FluidStack fluid = context.fluid(tank);
            if (fluid.isEmpty()) continue;
            int accepted = context.pushCompressedGas(context.facing(), fluid.copy());
            if (accepted <= 0) return false;
            context.drain(tank, accepted, false);
            return true;
        }
        return false;
    }

    private static float fillFraction(MachineBehaviorContext context) {
        long stored = 0;
        long capacity = 0;
        for (int tank = 0; tank < context.tanks(); tank++) {
            stored += context.fluid(tank).getAmount();
            capacity += context.tankCapacity(tank);
        }
        if (capacity <= 0) return 0;
        return stored / (float) capacity;
    }

    private static FluidStack resident(MachineBehaviorContext context) {
        for (int tank = 0; tank < context.tanks(); tank++) {
            FluidStack fluid = context.fluid(tank);
            if (!fluid.isEmpty()) return fluid;
        }
        return FluidStack.EMPTY;
    }
}
