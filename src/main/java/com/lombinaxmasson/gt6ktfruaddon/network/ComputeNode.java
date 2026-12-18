package com.lombinaxmasson.gt6ktfruaddon.network;

import java.util.Map;

import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import gregtech.api.addon.platform.AddonTools;
import gregtech.api.addon.platform.MachineBehaviorContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

/** A wireless part advertises a maximum. It only delivers a share backed by an upstream request. */
public class ComputeNode extends BehaviorBase {
    private final long provided;
    private final String unit;
    private final float loss;

    ComputeNode(long provided, String unit, float loss) {
        this.provided = provided;
        this.unit = unit;
        this.loss = loss;
    }

    ComputeLedger.Part part(MachineBehaviorContext ctx) {
        return new ComputeLedger.Part(ctx.pos(), unit, provided, loss, ComputeNetwork.controller(ctx), Map.of());
    }

    @Override public void tick(MachineBehaviorContext ctx) {
        ctx.panel().working(ComputeNetwork.active(ctx));
    }

    @Override public boolean onUse(MachineBehaviorContext ctx, Player player, InteractionHand hand) {
        if (!AddonTools.isMagnifyingGlass(player.getItemInHand(hand))) return false;
        ComputeNetwork.bind(player.getUUID(), ctx);
        var part = part(ctx);
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.compute.node", part.capacity(), unit), false);
        return true;
    }
}
