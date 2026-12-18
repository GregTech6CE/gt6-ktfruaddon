package com.lombinaxmasson.gt6ktfruaddon.power;

import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.energy.EnergyType;
import gregtech.api.machine.MachineFace;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineStructure;

/**
 * Source {@code TransformerPart}. One energy type, one packet size, one ampere.
 * The buffer holds ampere packets. While the stop toggle is off, the front
 * emits as many of those packets as the buffer can pay.
 */
public final class TransformerPart extends BehaviorBase {
    private static final long[] PACKET = {32, 128, 512, 2048, 8192, 32768};

    private final int ampere;

    public TransformerPart(int ampere) {
        this.ampere = ampere;
    }

    public static long packet(int tier) {
        if (tier < 1 || tier > PACKET.length) return PACKET[0];
        return PACKET[tier - 1];
    }

    @Override
    public boolean acceptsEnergy(MachineBehaviorContext context, EnergyType type, MachineFace face, long size, long amount) {
        // The standalone transformer retains its rear input even with its output stopped.
        // A battery-bound transformer receives only its controller's internal packets.
        boolean bound = MachineStructure.controller(context.level(), context.pos()) != null;
        if (!bound) return face == MachineFace.BACK;
        return face == null && !context.panel().toggle(0) && size == packet(context.tier());
    }

    @Override
    public void tick(MachineBehaviorContext context) {
        if (context.panel().toggle(0)) {
            context.panel().working(false);
            return;
        }
        long size = packet(context.tier());
        long stored = context.energy().mainStored();
        if (size >= 1 && stored >= size) {
            long packets = Math.min(ampere, stored / size);
            if (packets >= 1) context.energy().emitFromFaces(size, packets);
        }
        context.panel().working(context.energy().mainStored() > 0);
    }
}
