package com.lombinaxmasson.gt6ktfruaddon.network;

import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.StateChanges;
import gregtech.api.addon.platform.AddonTools;
import gregtech.api.addon.platform.MachineBehaviorContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

/** A converter requires the exact upstream control-part count. Aggregators expose their sum. */
public class ComputeArray extends BehaviorBase {
    private final long provided;
    private final long required;
    private final String unit;
    private final int count;

    ComputeArray(long required, long provided, String unit, int count) {
        this.provided = provided;
        this.required = required;
        this.unit = unit;
        this.count = count;
    }

    ComputeLedger.Source source(MachineBehaviorContext ctx) {
        if (!ctx.structure().formed() || ctx.panel().toggle(0)) return null;
        boolean wireless = this instanceof WirelessComputeController;
        String input = required == 0 ? unit : "Spacetime".equals(unit) ? "Quantum" : "Normal";
        var parts = ComputeNetwork.parts(ctx);
        if (wireless) parts.removeIf(part -> ctx.pos().equals(part.upstream()));
        return ComputeLedger.Source.build(input, count, required, unit, provided, wireless, parts);
    }

    @Override public void tick(MachineBehaviorContext ctx) {
        var source = source(ctx);
        boolean active = ComputeNetwork.start(ctx, source);
        StateChanges.setLong(ctx.state(), "available", active ? source.capacity() : 0L);
        ctx.panel().working(active);
    }

    @Override public boolean onUse(MachineBehaviorContext ctx, Player player, InteractionHand hand) {
        if (!AddonTools.isMagnifyingGlass(player.getItemInHand(hand))) return false;
        ComputeNetwork.select(player.getUUID(), ctx);
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.compute.array",
                ctx.structure().formed() ? 1 : 0, required, ctx.state().getLong("available"), unit), false);
        return true;
    }

    @Override public void beforeBreak(MachineBehaviorContext ctx) { ComputeNetwork.release(ctx); }
    @Override public void onStructureBroken(MachineBehaviorContext ctx) { ComputeNetwork.release(ctx); }
    @Override public void onToggle(MachineBehaviorContext ctx, int index) {
        if (ctx.panel().toggle(0)) ComputeNetwork.release(ctx);
    }
}
