package com.lombinaxmasson.gt6ktfruaddon.power;

import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.energy.EnergyType;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;

/**
 * RU to EU. Efficiency is {@code outputMax * 10000 / inputMax}, the same fallback
 * {@code MultiTransformerBase} uses when the registration has no efficiency key.
 * A separate-excite dynamo spends {@code floor(inputMin * 0.02)} EU before that conversion.
 * Waste is off, so RU left in the buffer stays.
 */
public final class Dynamo extends BehaviorBase {
    private final long outputMax;
    private final long efficiency;
    private final int ampere;
    private final long excite;

    Dynamo(long inputMax, long outputMax, int ampere, long excite) {
        this.outputMax = outputMax;
        this.efficiency = outputMax * 10_000L / inputMax;
        this.ampere = ampere;
        this.excite = excite;
    }

    @Override
    public void tick(MachineBehaviorContext context) {
        if (!context.structure().formed() || !excited(context)) {
            context.panel().working(false);
            return;
        }
        long stored = context.energy().mainStored();
        long usable = stored * efficiency / 10_000L;
        if (usable < 1) {
            context.panel().working(false);
            return;
        }
        long packets = Math.min(ampere, (usable + outputMax - 1) / outputMax);
        long voltage = Math.min(outputMax, usable / packets);
        if (voltage < 1) {
            context.panel().working(false);
            return;
        }
        long sent = context.energy().emitFromPorts(voltage, packets).transferredUnits();
        if (sent < 1) {
            context.panel().working(false);
            return;
        }
        // The endpoint has already debited the transferred units, including the voltage.
        long spent = Math.ceilDiv(sent * 10_000L, efficiency);
        long extra = spent - sent;
        if (extra > 0) context.energy().consumeMain(Math.min(extra, context.energy().mainStored()));
        context.panel().working(true);
    }

    private boolean excited(MachineBehaviorContext context) {
        if (excite < 1) return true;
        long have = context.energy().auxiliaryStored(EnergyType.EU);
        if (have < excite) {
            if (have > 0) context.energy().consumeAuxiliary(EnergyType.EU, have);
            return false;
        }
        return context.energy().consumeAuxiliary(EnergyType.EU, excite);
    }
}
