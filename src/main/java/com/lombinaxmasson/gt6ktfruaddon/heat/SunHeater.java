package com.lombinaxmasson.gt6ktfruaddon.heat;

import gregtech.api.addon.platform.AddonTools;
import gregtech.api.addon.platform.MachineBehaviorContext;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

/**
 * Sun heater fixed at one absorb layer. HU stays in the buffer. The source dumps it
 * from the 3×3 above the top layer, and {@code emit} only reaches a declared face.
 */
public final class SunHeater extends BehaviorBase {
    static final long PER_LAYER = 256;
    static final long STORE_PER_LAYER = 5_000_000;
    static final long LAYERS = 1;

    @Override
    public void tick(MachineBehaviorContext context) {
        boolean formed = context.structure().formed();
        long stored = context.energy().mainStored();
        long rate = formed ? emitRate(stored, context.energy().mainCapacity()) : 0;
        context.state().setLong("rate", rate);
        context.panel().working(formed && rate > 0 && stored > rate * 9);
    }

    @Override
    public boolean onUse(MachineBehaviorContext context, Player player, InteractionHand hand) {
        if (!AddonTools.isMagnifyingGlass(player.getItemInHand(hand))) return false;
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.sun_heater.heat",
                context.energy().mainStored(), context.state().getLong("rate")), false);
        return true;
    }

    static long capacity() {
        return STORE_PER_LAYER * LAYERS + 10_000_000;
    }

    /** Source {@code getEmitRate} for one absorb layer. */
    static long emitRate(long stored, long capacity) {
        long max = PER_LAYER * LAYERS;
        long hot = capacity / 5;
        if (hot < 1 || stored > hot) return max;
        return stored * max / hot;
    }
}
