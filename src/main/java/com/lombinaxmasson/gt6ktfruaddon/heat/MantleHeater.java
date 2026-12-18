package com.lombinaxmasson.gt6ktfruaddon.heat;

import com.lombinaxmasson.gt6ktfruaddon.core.machine.PacketReceiver;
import gregtech.api.addon.platform.AddonTools;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.energy.EnergyType;
import gregtech.api.machine.MachineFace;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;

/** RU drives the drill. The hot tip then supplies the HU buffer independently. */
public final class MantleHeater extends Heater implements PacketReceiver {
    static final long HEAT_CAPACITY = 5_000_000;
    static final long MAX_RATE = 256;

    private static boolean onBedrock(MachineBehaviorContext context) {
        if (!context.structure().formed()) return false;
        var tip = context.pos().relative(context.facing().getOpposite(), 2)
                .below(context.structure().repeats("drill_rod") + 2);
        return context.level().isLoaded(tip) && context.level().getBlockState(tip).is(Blocks.BEDROCK);
    }

    @Override
    public boolean acceptsEnergy(MachineBehaviorContext context, EnergyType type, MachineFace face, long size, long amount) {
        return EnergyType.RU.equals(type) && context.state().getInt("progress") < 32767
                && amount > 0 && Math.abs(size) > 128 / amount && onBedrock(context);
    }

    @Override
    public long receive(MachineBehaviorContext context, EnergyType type, long voltage, long packets, boolean execute) {
        if (!acceptsEnergy(context, type, null, voltage, packets)) return 0;
        if (execute) {
            long size = Math.abs(voltage);
            long units = size > Long.MAX_VALUE / packets ? Long.MAX_VALUE : size * packets;
            context.state().setInt("progress", progress(context.state().getInt("progress"), units));
        }
        return packets;
    }

    static int progress(int progress, long arrived) {
        return arrived <= 128 ? progress : (int) Math.min(32767, progress + Math.sqrt(arrived - 128));
    }

    static long generated(int progress, long heat) {
        if (progress <= 16384 || heat >= HEAT_CAPACITY) return 0;
        return (long) (((progress - 16384) / 16F) * (1.1F - heat / (float) HEAT_CAPACITY));
    }

    @Override
    public void tick(MachineBehaviorContext context) {
        if (!onBedrock(context)) return;
        var state = context.state();
        var energy = context.energy();
        if (energy.mainCapacity() != HEAT_CAPACITY) {
            energy.setMainCapacity(HEAT_CAPACITY);
            energy.consumeMain(energy.mainStored());
            energy.generateMain(Math.max(0, state.getLong("heat")));
            state.setLong("heat", 0);
        }
        // Older saves may contain one tick of RU waiting in the auxiliary buffer.
        long arrived = energy.auxiliaryStored(EnergyType.RU);
        int progress = state.getInt("progress");
        if (arrived > 0 && energy.consumeAuxiliary(EnergyType.RU, arrived)) {
            progress = progress(progress, arrived);
            state.setInt("progress", progress);
        }
        long rate = Math.min(energy.mainStored(), HEAT_CAPACITY / 10) * MAX_RATE / (HEAT_CAPACITY / 10);
        output(context, rate, MAX_RATE * 20, 1);
        energy.generateMain(generated(progress, energy.mainStored()));
    }

    @Override
    public boolean onUse(MachineBehaviorContext context, Player player, InteractionHand hand) {
        if (!AddonTools.isMagnifyingGlass(player.getItemInHand(hand))) return false;
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.mantle.heat",
                context.energy().mainStored(), context.state().getInt("progress")), false);
        return true;
    }
}
