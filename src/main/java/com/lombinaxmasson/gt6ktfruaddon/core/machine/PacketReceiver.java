package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.energy.EnergyType;

/** For consumers whose current job accounts incoming voltage directly, without an energy buffer. */
public interface PacketReceiver {
    long receive(MachineBehaviorContext ctx, EnergyType type, long voltage, long packets, boolean execute);
}
