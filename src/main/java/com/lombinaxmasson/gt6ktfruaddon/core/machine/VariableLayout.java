package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.multiblock.StructureLayout;

/** A controller with multiple immutable structure variants. Reuse the same layout while unchanged. */
public interface VariableLayout {
    StructureLayout selectedLayout(MachineBehaviorContext context);
}
