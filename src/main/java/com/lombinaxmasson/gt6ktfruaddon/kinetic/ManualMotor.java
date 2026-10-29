package com.lombinaxmasson.gt6ktfruaddon.kinetic;

import gregtech.api.addon.platform.MachineBehaviorContext;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

/**
 * Hand crank. A click adds 8 ticks, up to the tier cap, and exhausts the player.
 * While time remains, one positive packet leaves the front. KU sign alternation
 * is not available on {@code emit}.
 */
public final class ManualMotor extends BehaviorBase {
    private static final long GAIN = 8;
    /** output min, output max, max time. Tiers: wood RU, bronze RU, wood KU, bronze KU. */
    private static final long[][] TIER = {
            {4, 10, 400},
            {14, 22, 800},
            {3, 8, 200},
            {6, 16, 400}
    };

    @Override
    public void tick(MachineBehaviorContext context) {
        long[] tier = tier(context);
        long time = context.state().getLong("time");
        long before = rate(time, tier[2], tier[0], tier[1]);
        if (time > 0) {
            if (before > 0) context.energy().generateMain(before);
            time--;
            context.state().setLong("time", time);
        }
        long after = rate(time, tier[2], tier[0], tier[1]);
        if (after >= 1 && context.energy().mainStored() >= after) {
            context.energy().emitFromFaces(after, 1);
            if (context.energy().mainStored() >= after) context.energy().consumeMain(after);
        }
        context.panel().working(time > 0);
        context.panel().setProgress(tier[2] <= 0 ? 0 : time / (float) tier[2]);
    }

    @Override
    public boolean onUse(MachineBehaviorContext context, Player player, InteractionHand hand) {
        long[] tier = tier(context);
        long time = context.state().getLong("time");
        if (player.isAlive() && time <= tier[2]) {
            context.state().setLong("time", time + GAIN);
            player.causeFoodExhaustion(0.5F);
        }
        return true;
    }

    /** Same steps as the source {@code getRate}: the top fifth is the maximum. */
    private static long rate(long time, long maxTime, long min, long max) {
        if (time <= 0 || maxTime <= 0) return 0;
        float fraction = time / (float) maxTime;
        long span = max - min;
        if (fraction > 0.8F) return max;
        if (fraction > 0.6F) return (long) (max - span * 0.25);
        if (fraction > 0.4F) return (long) (max - span * 0.5);
        if (fraction > 0.2F) return (long) (max - span * 0.75);
        return min;
    }

    private static long[] tier(MachineBehaviorContext context) {
        int index = context.tier() - 1;
        if (index < 0 || index >= TIER.length) return TIER[0];
        return TIER[index];
    }
}
