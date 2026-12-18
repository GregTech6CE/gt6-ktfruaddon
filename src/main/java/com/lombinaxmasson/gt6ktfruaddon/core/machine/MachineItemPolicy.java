package com.lombinaxmasson.gt6ktfruaddon.core.machine;

/** Extra slot constraints shared by container clicks and side handlers. */
public interface MachineItemPolicy {
    default int slotLimit(int slot) { return 64; }
    default boolean canExtract(gregtech.api.addon.platform.MachineBehaviorContext context, int slot) {
        return canExtract(slot);
    }
    default boolean canExtract(int slot) { return true; }
}
