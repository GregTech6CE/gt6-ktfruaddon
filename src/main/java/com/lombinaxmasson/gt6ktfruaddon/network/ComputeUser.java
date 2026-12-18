package com.lombinaxmasson.gt6ktfruaddon.network;

import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import gregtech.api.addon.platform.MachineBehaviorContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

/** Upstream's 1103 test user. The removed dream brain remains readable in old saves. */
public final class ComputeUser extends BehaviorBase {
    private final long demand;
    public ComputeUser(long demand) { this.demand = demand; }

    @Override public void tick(MachineBehaviorContext ctx) {
        boolean running = ctx.state().getBoolean("requesting") && demand > 0
                && ComputeNetwork.request(ctx, ComputeNetwork.controller(ctx), "Normal", demand);
        ctx.panel().working(running);
    }

    @Override public void beforeBreak(MachineBehaviorContext ctx) { ComputeNetwork.release(ctx); }

    @Override public boolean onUse(MachineBehaviorContext ctx, Player player, InteractionHand hand) {
        if (demand == 0) return false;
        ComputeNetwork.bind(player.getUUID(), ctx);
        ctx.state().setBoolean("requesting", !player.isShiftKeyDown());
        if (player.isShiftKeyDown()) ComputeNetwork.release(ctx);
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.compute.plain", demand), false);
        return true;
    }
}
