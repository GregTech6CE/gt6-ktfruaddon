package com.lombinaxmasson.gt6ktfruaddon.heat;

import gregtech.api.addon.platform.MachineBehaviorContext;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

/**
 * Tidal generator. Once the structure matches, the top face emits
 * {@code sin(worldTime / 31.4) * 128 + 96} RU. A negative result is not a packet.
 */
public final class TidalGenerator extends BehaviorBase {
    static final int MAX_RATE = 224;

    @Override
    public void tick(MachineBehaviorContext context) {
        if (!context.structure().formed()) {
            context.panel().working(false);
            return;
        }
        int rate = rate(context.level().getGameTime());
        context.state().setInt("rate", rate);
        if (rate < 1) {
            context.panel().working(false);
            return;
        }
        if (context.energy().mainStored() < rate) context.energy().generateMain(rate - context.energy().mainStored());
        if (context.energy().mainStored() >= rate) context.energy().emitFromFaces(rate, 1);
        context.panel().working(true);
    }

    @Override
    public boolean onUse(MachineBehaviorContext context, Player player, InteractionHand hand) {
        if (!gregtech.api.addon.platform.AddonTools.isMagnifyingGlass(player.getItemInHand(hand))) {
            return false;
        }
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.tidal.rate",
                context.state().getInt("rate")), false);
        return true;
    }

    static int rate(long timer) {
        return (int) (Math.sin(timer / 31.4) * 128) + 96;
    }
}
