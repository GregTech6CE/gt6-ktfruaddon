package com.lombinaxmasson.gt6ktfruaddon.kinetic;

import java.util.ArrayList;

import gregtech.api.machine.MachineFace;
import gregtech.api.addon.platform.AddonTools;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.energy.EnergyType;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.FlywheelStorage;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.LossTimer;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.Tiers;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Flywheel box: public material properties determine storage and the slowest inserted wheel limits RPM. */
public final class Flywheel extends BehaviorBase {
    private static final long[] VMAX = {8, 32, 128, 512, 2048, 8192};

    private final int ampere;
    private final double lossPercent;

    public Flywheel(int ampere, double lossPercent) {
        this.ampere = ampere;
        this.lossPercent = lossPercent;
    }

    @Override
    public void tick(MachineBehaviorContext context) {
        var box = storage(context);
        FlywheelStorage.resize(context, box.capacity());
        if (box.capacity() == 0) {
            context.panel().working(false);
            return;
        }
        LossTimer.lose(context, lossPercent);
        long size = Math.min(vmax(context), (long) Math.floor(box.rpm()));
        long stored = context.energy().mainStored();
        if (size >= 1 && stored >= size) {
            long packets = Math.min(ampere, stored / size);
            if (packets >= 1) context.energy().emitFromFaces(size, packets);
        }
        context.panel().working(context.energy().mainStored() > 0);
    }

    @Override
    public boolean onUse(MachineBehaviorContext context, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (AddonTools.isMagnifyingGlass(held)) {
            player.displayClientMessage(Component.translatable(
                    "gt6ktfruaddon.flywheel.contents", contents(context)), false);
            return true;
        }
        if (held.isEmpty()) return takeOne(context, player);
        if (!flywheel(held)) return false;
        for (int slot = 0; slot < context.inventory().slots(); slot++) {
            if (!context.inventory().snapshot(slot).isEmpty()) continue;
            context.inventory().set(slot, held.copyWithCount(1));
            if (!player.getAbilities().instabuild) held.shrink(1);
            return true;
        }
        return false;
    }

    private static boolean takeOne(MachineBehaviorContext context, Player player) {
        for (int slot = context.inventory().slots() - 1; slot >= 0; slot--) {
            ItemStack stack = context.inventory().snapshot(slot);
            if (stack.isEmpty()) continue;
            context.inventory().set(slot, ItemStack.EMPTY);
            player.getInventory().placeItemBackInInventory(stack);
            return true;
        }
        return false;
    }

    private static String contents(MachineBehaviorContext context) {
        StringBuilder text = new StringBuilder();
        for (int slot = 0; slot < context.inventory().slots(); slot++) {
            ItemStack stack = context.inventory().snapshot(slot);
            if (stack.isEmpty()) continue;
            if (!text.isEmpty()) text.append(", ");
            text.append(stack.getHoverName().getString());
        }
        return text.isEmpty() ? "-" : text.toString();
    }

    private static boolean flywheel(ItemStack stack) {
        return FlywheelStorage.wheel(stack).storage() > 0;
    }

    @Override
    public boolean acceptsEnergy(MachineBehaviorContext context, EnergyType type, MachineFace face, long size, long amount) {
        return EnergyType.RU.equals(type) && storage(context).capacity() > 0;
    }

    private FlywheelStorage.Box storage(MachineBehaviorContext context) {
        var wheels = new ArrayList<FlywheelStorage.Wheel>();
        for (int slot = 0; slot < context.inventory().slots(); slot++) wheels.add(FlywheelStorage.wheel(context.inventory().snapshot(slot)));
        return FlywheelStorage.box(wheels, vmax(context), ampere);
    }

    private static long vmax(MachineBehaviorContext context) {
        return VMAX[Tiers.index("Flywheel", context.tier(), VMAX.length)];
    }
}
