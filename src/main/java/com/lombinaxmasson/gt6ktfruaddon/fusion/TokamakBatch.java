package com.lombinaxmasson.gt6ktfruaddon.fusion;

import java.util.List;

import com.lombinaxmasson.gt6ktfruaddon.core.behavior.OutputRolls;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.RecipeRunner;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import gregtech.api.addon.platform.AddonRecipes;
import gregtech.api.addon.platform.MachineBehaviorContext;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/** Kortex consumes the fuel at ignition and holds one batch of products until the plasma finishes. */
final class TokamakBatch {
    private final TokamakTier tier;
    private final RecipeRunner runner;

    TokamakBatch(TokamakTier tier) {
        this.tier = tier;
        runner = new RecipeRunner(tier.slots, List.of(tier.map));
    }

    AddonRecipes.Line find(MachineBehaviorContext ctx) { return runner.find(ctx); }

    boolean ignite(MachineBehaviorContext ctx, AddonRecipes.Line row) {
        var items = row.itemOutputs();
        var fluids = row.fluidOutputs();
        if (items.length > tier.slots.itemsOut().size() || fluids.length > tier.slots.fluidsOut().size()) return false;
        // Use only the consumption half of this matched row. Its products are
        // not available to the inventory or a pipe until the batch completes.
        var inputs = AddonRecipes.Line.read(row.itemInputs(), new ItemStack[0], row.fluidInputs(), new FluidStack[0],
                row.duration(), row.energyPerTick(), row.special(), null, row.keptInputs(), row.keptFluidInputs());
        if (!runner.complete(ctx, inputs)) return false;
        var state = ctx.state();
        var chances = row.outputChances();
        for (int i = 0; i < items.length; i++) {
            if (!items[i].isEmpty() && OutputRolls.succeeds(chances[i], () -> ctx.level().getRandom().nextInt(10000)))
                state.setItem("product" + i, items[i]);
        }
        for (int i = 0; i < fluids.length; i++) {
            if (fluids[i].isEmpty()) continue;
            state.setString("fluid" + i, fluids[i].saveOptional(ctx.level().registryAccess()).toString());
        }
        return true;
    }

    void clear(MachineBehaviorContext ctx) {
        var state = ctx.state();
        for (int i = 0; i < tier.slots.itemsOut().size(); i++)
            if (!state.item("product" + i).isEmpty()) state.setItem("product" + i, ItemStack.EMPTY);
        for (int i = 0; i < tier.slots.fluidsOut().size(); i++)
            state.setString("fluid" + i, "");
        state.setBoolean("unloading", false);
    }

    /** A MatterNeutral product may exceed the physical tanks. Keep the undelivered remainder across saves. */
    boolean discharge(MachineBehaviorContext ctx) {
        var state = ctx.state();
        boolean empty = true;
        for (int i = 0; i < tier.slots.itemsOut().size(); i++) {
            String key = "product" + i;
            var product = state.item(key);
            if (product.isEmpty()) continue;
            ItemStack rest = ctx.inventory().insertOutput(product);
            if (rest.getCount() != product.getCount()) state.setItem(key, rest);
            if (!rest.isEmpty()) empty = false;
        }
        var lookup = ctx.level().registryAccess();
        for (int i = 0; i < tier.slots.fluidsOut().size(); i++) {
            String key = "fluid" + i;
            String raw = state.getString(key);
            if (raw.isEmpty()) continue;
            FluidStack stack;
            try {
                stack = FluidStack.parseOptional(lookup, TagParser.parseTag(raw));
            } catch (CommandSyntaxException ex) {
                return false;
            }
            int previous = stack.getAmount();
            for (int tank : tier.slots.fluidsOut()) {
                if (stack.isEmpty()) break;
                stack.shrink(ctx.fluids().fill(tank, stack, false));
            }
            if (!stack.isEmpty()) empty = false;
            if (previous != stack.getAmount() || stack.isEmpty())
                state.setString(key, stack.isEmpty() ? "" : stack.saveOptional(lookup).toString());
        }
        state.setBoolean("unloading", !empty);
        return empty;
    }
}
