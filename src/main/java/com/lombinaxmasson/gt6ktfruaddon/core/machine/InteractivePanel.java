package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import gregtech.api.addon.platform.MachineBehaviorContext;

/** The client receives render data and returns only a button number. */
public interface InteractivePanel {
    String view(MachineBehaviorContext ctx);
    /** Expand a compact server snapshot with data already bundled on both sides. */
    default String displayView(String snapshot) { return snapshot; }
    boolean press(MachineBehaviorContext ctx, int button);
}
