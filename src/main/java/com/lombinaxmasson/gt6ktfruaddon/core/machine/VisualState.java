package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import gregtech.api.addon.platform.MachineBehaviorContext;
import net.minecraft.nbt.CompoundTag;

/** Transmit only fields needed to draw the controller. Inventory and task state stay on the server. */
public interface VisualState {
    CompoundTag visualTag(MachineBehaviorContext context);
    void readVisualTag(MachineBehaviorContext context, CompoundTag tag);
}
