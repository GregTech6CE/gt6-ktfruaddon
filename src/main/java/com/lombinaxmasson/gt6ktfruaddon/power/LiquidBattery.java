package com.lombinaxmasson.gt6ktfruaddon.power;

import gregtech.api.addon.platform.AddonFluids;
import gregtech.api.addon.platform.MachineBehaviorContext;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.EnergyBridge;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.LossTimer;

import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Liquid battery. RU enters the auxiliary buffer and moves into the main
 * buffer, whose cap is the formed sink. One air cell is layer 0, so the
 * multiplier is 1. Output size follows the adaptive fill between the
 * registered minimum and maximum. Loss runs on the same 200-tick phase
 * as the other batteries, and only while the buffer is above the midpoint.
 */
public final class LiquidBattery extends BehaviorBase {
    static final int TANK = 8_000;
    private static final int HOT = 573;

    private final long outputMin;
    private final long outputMax;
    private final long ampere;
    private final double lossPercent;

    public LiquidBattery(long outputMin, long outputMax, long ampere, double lossPercent) {
        this.outputMin = outputMin;
        this.outputMax = outputMax;
        this.ampere = ampere;
        this.lossPercent = lossPercent;
    }

    @Override
    public void tick(MachineBehaviorContext context) {
        voidUnsafe(context);
        long computed = context.structure().formed() ? capacity(context) : 0;
        long stored = context.energy().mainStored();
        context.energy().setMainCapacity(computed > 0 ? computed : Math.max(stored, 1));
        EnergyBridge.pull(context, "RU");
        stored = context.energy().mainStored();
        long midpoint = (outputMin + outputMax) / 2;
        boolean active = stored > midpoint;
        if (active && computed > 0) emit(context, computed);
        if (active) LossTimer.lose(context, lossPercent);
        long cap = context.energy().mainCapacity();
        context.panel().setProgress(cap <= 0 ? 0 : Math.min(1.0F, context.energy().mainStored() / (float) cap));
        context.panel().working(active && computed > 0);
    }

    @Override
    public boolean canFill(MachineBehaviorContext context, int tank, FluidStack stack) {
        return stack != null && !stack.isEmpty() && !unsafe(stack);
    }

    private void voidUnsafe(MachineBehaviorContext context) {
        FluidStack fluid = context.fluids().snapshot(0);
        if (fluid.isEmpty() || !unsafe(fluid)) return;
        context.fluids().drain(0, fluid.getAmount(), false);
    }

    /**
     * Source voids gas and power-conducting fluids; acid, magic and hot fluids explode.
     * The behavior context has no explosion, so every unsafe fluid is refused and voided.
     */
    private static boolean unsafe(FluidStack stack) {
        return conductive(stack) || corrosive(stack);
    }

    private static boolean conductive(FluidStack stack) {
        return AddonFluids.gas(stack) || AddonFluids.plasma(stack);
    }

    private static boolean corrosive(FluidStack stack) {
        return AddonFluids.acid(stack) || AddonFluids.magic(stack) || temperature(stack) > HOT;
    }

    /** Layer 0 of one 8000 mB cell. Density at or below 10 uses 0.01. */
    private static long capacity(MachineBehaviorContext context) {
        FluidStack fluid = context.fluids().snapshot(0);
        if (fluid.isEmpty()) return 0;
        int density = fluid.getFluid().getFluidType().getDensity(fluid);
        double factor = density <= 10 ? 0.01D : density / 1000.0D;
        return (long) (fluid.getAmount() * factor);
    }

    private void emit(MachineBehaviorContext context, long cap) {
        long stored = Math.min(context.energy().mainStored(), cap);
        if (stored < 1) return;
        long fill = ampere * stored / cap;
        long bound = cap / ampere;
        long size;
        if (bound < 1) {
            size = outputMax;
        } else if (fill * bound == stored) {
            size = outputMax;
        } else {
            size = outputMin + (outputMax - outputMin) * (stored - fill * bound) / bound;
        }
        if (size < 1) size = 1;
        if (size > outputMax) size = outputMax;
        long packets = fill + (stored == cap ? 0 : 1);
        if (packets > ampere) packets = ampere;
        if (packets >= 1) context.energy().emitFromFaces(size, packets);
    }

    private static int temperature(FluidStack stack) {
        return stack.getFluid().getFluidType().getTemperature(stack);
    }
}
