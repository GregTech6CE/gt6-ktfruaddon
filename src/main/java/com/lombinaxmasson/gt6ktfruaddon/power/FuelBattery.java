package com.lombinaxmasson.gt6ktfruaddon.power;

import java.util.List;

import gregtech.api.addon.platform.AddonFluids;
import gregtech.api.addon.platform.AddonRecipes;
import gregtech.api.addon.platform.AddonTools;
import gregtech.api.addon.platform.MachineBehaviorContext;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.RecipeRunner;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.Slots;
import com.lombinaxmasson.gt6ktfruaddon.recipe.RecipeMaps;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Gas battery. Poles stay in the slots. The electrolyte tank has to hold its amount and is not drained.
 * Nickel with CaTiO3 requires yttrium-zirconium oxide. Carbon with platinum requires sulfuric acid.
 * Each recipe row lists that fluid as its last fluid input, 1 mB, and marks it kept: the tank is checked
 * and the recipe does not use it up.
 * Toggle 0 stops processing. Toggle 1 opens the electrolyte tank and closes the fuel tanks.
 */
public final class FuelBattery extends BehaviorBase {
    static final int FUEL_A = 0;
    static final int FUEL_B = 1;
    static final int OUT_A = 2;
    static final int OUT_B = 3;
    static final int ELECTROLYTE = 4;
    /** Same order as the toggles on the behavior machine. */
    private static final int STOPPED = 0;
    private static final int EDITING = 1;
    /** Largest {@code |EUt| * duration} on the source rows, 384 * 13. */
    private static final long RECIPE_HEADROOM = 4992;

    static final Slots SLOTS = new Slots(List.of(0, 1), List.of(), List.of(FUEL_A, FUEL_B, ELECTROLYTE), List.of(OUT_A, OUT_B));
    private final RecipeRunner runner = new RecipeRunner(SLOTS, List.of(RecipeMaps.FUEL_BATTERY));

    @Override
    public void tick(MachineBehaviorContext context) {
        long rate = rate(context);
        if (context.energy().mainStored() >= rate) context.energy().emitFromFaces(rate, 1);
        pushDown(context);
        boolean crafted = false;
        if (ready(context, rate)) crafted = craft(context, rate);
        context.panel().working(crafted);
    }

    @Override
    public boolean canInsert(MachineBehaviorContext context, int slot, ItemStack stack) {
        return (slot == 0 || slot == 1) && !stack.isEmpty()
                && context.inventory().snapshot(slot).isEmpty() && pole(stack) != null;
    }

    @Override
    public boolean canFill(MachineBehaviorContext context, int tank, FluidStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (context.panel().toggle(EDITING)) return tank == ELECTROLYTE;
        return tank == FUEL_A || tank == FUEL_B;
    }

    @Override
    public boolean onUse(MachineBehaviorContext context, Player player, InteractionHand hand) {
        if (!AddonTools.isMagnifyingGlass(player.getItemInHand(hand))) return false;
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.fuel_battery.composition",
                name(context.fluids().snapshot(ELECTROLYTE)), name(context.inventory().snapshot(0)), name(context.inventory().snapshot(1))), false);
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.fuel_battery.input",
                name(context.fluids().snapshot(FUEL_A)), name(context.fluids().snapshot(FUEL_B))), false);
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.fuel_battery.output",
                name(context.fluids().snapshot(OUT_A)), name(context.fluids().snapshot(OUT_B))), false);
        return true;
    }

    private static boolean ready(MachineBehaviorContext context, long rate) {
        return !context.panel().toggle(STOPPED)
                && !context.panel().toggle(EDITING)
                && context.energy().mainStored() < rate * 2
                && !context.inventory().snapshot(0).isEmpty()
                && !context.inventory().snapshot(1).isEmpty()
                && context.fluids().snapshot(ELECTROLYTE).getAmount() >= electrolyte(context)
                && electrolyteMatches(context);
    }

    /** Either order of the same registered electrode pair uses the same electrolyte. */
    private static boolean electrolyteMatches(MachineBehaviorContext context) {
        String field = Electrode.electrolyte(pole(context.inventory().snapshot(0)), pole(context.inventory().snapshot(1)));
        return !field.isEmpty() && sameFluid(context.fluids().snapshot(ELECTROLYTE), field);
    }

    private static Electrode pole(ItemStack stack) {
        return stack.isEmpty() ? null : Electrode.find(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    private static boolean sameFluid(FluidStack tank, String field) {
        FluidStack want = AddonFluids.still(field, 1);
        return want != null && !want.isEmpty() && FluidStack.isSameFluidSameComponents(tank, want);
    }

    private boolean craft(MachineBehaviorContext context, long rate) {
        if (!electrolyteMatches(context)) return false;
        AddonRecipes.Line line = runner.find(context);
        if (line == null || !runner.canComplete(context, line)) return false;
        alignFuels(context, line);
        boolean crafted = false;
        for (int pass = 0; pass < 16 && context.energy().mainStored() < rate * 2; pass++) {
            if (!runner.complete(context, line)) break;
            long gain = Math.abs(line.energyPerTick()) * Math.max(1, line.duration());
            context.energy().generateMain(gain);
            crafted = true;
        }
        return crafted;
    }

    /** Put the recipe's first fuel into tank 0 when it is sitting in tank 1. */
    private static void alignFuels(MachineBehaviorContext context, AddonRecipes.Line line) {
        FluidStack[] inputs = line.fluidInputs();
        if (inputs == null || inputs.length == 0 || inputs[0] == null || inputs[0].isEmpty()) return;
        FluidStack first = context.fluids().snapshot(FUEL_A);
        if (!first.isEmpty() && FluidStack.isSameFluidSameComponents(first, inputs[0])) return;
        FluidStack second = context.fluids().snapshot(FUEL_B);
        if (second.isEmpty() || !FluidStack.isSameFluidSameComponents(second, inputs[0])) return;
        int firstAmount = first.getAmount();
        int secondAmount = second.getAmount();
        if (firstAmount > 0) context.fluids().drain(FUEL_A, firstAmount, false);
        context.fluids().drain(FUEL_B, secondAmount, false);
        context.fluids().fill(FUEL_A, second, false);
        if (firstAmount > 0) context.fluids().fill(FUEL_B, first, false);
    }

    private static Component name(FluidStack stack) {
        return stack == null || stack.isEmpty()
                ? Component.translatable("gt6ktfruaddon.fuel_battery.empty") : stack.getHoverName();
    }

    private static Component name(ItemStack stack) {
        return stack == null || stack.isEmpty()
                ? Component.translatable("gt6ktfruaddon.fuel_battery.empty") : stack.getHoverName();
    }

    private static void pushDown(MachineBehaviorContext context) {
        IFluidHandler handler = context.level().getCapability(
                Capabilities.FluidHandler.BLOCK, context.pos().below(), Direction.UP);
        if (handler == null) return;
        for (int tank = OUT_A; tank <= OUT_B; tank++) {
            FluidStack fluid = context.fluids().snapshot(tank);
            if (fluid.isEmpty()) continue;
            int moved = handler.fill(fluid.copy(), IFluidHandler.FluidAction.EXECUTE);
            if (moved > 0) context.fluids().drain(tank, moved, false);
        }
    }

    static long rate(int tier) { return tier <= 1 ? 128 : 512; }

    static int electrolyte(int tier) { return tier <= 1 ? 1000 : 4000; }

    private static long rate(MachineBehaviorContext context) { return rate(context.tier()); }

    private static int electrolyte(MachineBehaviorContext context) { return electrolyte(context.tier()); }

    static long capacity(long rate) { return rate * 2 + RECIPE_HEADROOM; }
}
