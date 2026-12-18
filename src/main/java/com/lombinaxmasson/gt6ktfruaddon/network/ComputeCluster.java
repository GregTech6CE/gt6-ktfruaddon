package com.lombinaxmasson.gt6ktfruaddon.network;

import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineItemPolicy;
import gregtech.api.addon.platform.MachineBehaviorContext;
import net.minecraft.world.item.ItemStack;

/** 32005/32006 expose the sum of installed Normal computers while all card rents are covered. */
public final class ComputeCluster extends ComputeNode implements MachineItemPolicy {
    public ComputeCluster() { super(0, "Normal", -1); }

    @Override ComputeLedger.Part part(MachineBehaviorContext ctx) {
        return ComputeHardware.cluster(ctx.pos(), ComputeNetwork.controller(ctx), ctx.inventory());
    }

    @Override public boolean canInsert(MachineBehaviorContext ctx, int slot, ItemStack stack) {
        return !ComputeNetwork.active(ctx) && ctx.inventory().snapshot(slot).isEmpty()
                && ComputeHardware.of(stack) != null;
    }

    @Override public boolean canExtract(MachineBehaviorContext ctx, int slot) {
        return !ComputeNetwork.active(ctx);
    }
}
