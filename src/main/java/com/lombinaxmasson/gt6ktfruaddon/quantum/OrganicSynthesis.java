package com.lombinaxmasson.gt6ktfruaddon.quantum;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.lombinaxmasson.gt6ktfruaddon.core.Gt6ce;
import com.lombinaxmasson.gt6ktfruaddon.recipe.RecipeMaps;
import gregtech.api.addon.platform.AddonFluids;
import gregtech.api.addon.platform.AddonItems;
import gregtech.api.addon.platform.AddonRecipes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/** QuantumOrganic.java and RecipeMapQuantumOrganic. Polycarbonate has no registered GT6CE form. */
public final class OrganicSynthesis {
    private OrganicSynthesis() {}

    private record Target(String material, int tier, String extra) {
        ItemStack output() {
            for (String prefix : List.of("ingot", "plate", "dust")) {
                ItemStack item = AddonItems.stack(prefix, material, 1);
                if (item != null && !item.isEmpty()) return item;
            }
            throw new IllegalStateException("Missing organic product " + material);
        }

        AddonRecipes.Line line(ItemStack stick) {
            var items = new ArrayList<ItemStack>();
            items.add(stick.copyWithCount(1));
            for (String feed : List.of("Carbon", "Nitrogen", "Sulfur", extra)) {
                if (feed.isEmpty()) continue;
                var dust = AddonItems.stack("dustAbsolutelyPure", feed, tier);
                if (dust == null || dust.isEmpty()) throw new IllegalStateException("Missing pure dust " + feed);
                items.add(dust);
            }
            return AddonRecipes.Line.builder().itemInputs(items.toArray(ItemStack[]::new)).keptInputs(0)
                    .fluidInputs(AddonFluids.still("Water", 1000 * tier)).itemOutputs(output())
                    .duration(512L << (2 * (tier - 1))).energyPerTick(128).build();
        }
    }

    private static final Map<String, Target> TARGETS = Map.ofEntries(
            Map.entry("Plastic", new Target("Plastic", 1, "")),
            Map.entry("Rubber", new Target("Rubber", 1, "")),
            Map.entry("SBR", new Target("SBR", 1, "")),
            Map.entry("PolyVinylAcetate", new Target("PolyVinylAcetate", 1, "")),
            Map.entry("PVC", new Target("PVC", 1, "Chlorine")),
            Map.entry("PolymethylMethacrylate", new Target("PolymethylMethacrylate", 2, "")),
            Map.entry("PEEK", new Target("PEEK", 2, "")),
            Map.entry("EpoxyResin", new Target("EpoxyResin", 2, "Chlorine")),
            Map.entry("SiliconeRubber", new Target("SiliconeRubber", 2, "Silicon")),
            Map.entry("Teflon", new Target("Teflon", 2, "Fluorine")),
            Map.entry("PMMAPhotoresist", new Target("PMMAPhotoresist", 3, "")),
            Map.entry("DNQPhotoresist", new Target("DNQPhotoresist", 3, "")),
            Map.entry("PFSA", new Target("PFSA", 3, "Fluorine")));

    public static void register() {
        var map = AddonRecipes.map(RecipeMaps.ORGANIC);
        for (var target : TARGETS.values()) {
            var stick = new ItemStack(BuiltInRegistries.ITEM.get(Gt6ce.id("usb3_stick")));
            if (stick.isEmpty()) throw new IllegalStateException("Missing molecular scan stick");
            Gt6ce.writeScan(stick, target.material);
            if (map.addDisplay(target.line(stick)) == null)
                throw new IllegalStateException("Rejected organic sample " + target.material);
        }
        map.addDynamic((items, fluids) -> {
            if (items.isEmpty()) return null;
            var target = TARGETS.get(Gt6ce.scanMaterial(items.getFirst()));
            if (target == null) return null;
            var line = target.line(items.getFirst());
            var water = line.fluidInputs()[0];
            if (fluids.stream().noneMatch(f -> f != null && f.getAmount() >= water.getAmount()
                    && net.neoforged.neoforge.fluids.FluidStack.isSameFluidSameComponents(f, water))) return null;
            for (var required : line.itemInputs()) {
                long count = items.stream().filter(s -> s != null && ItemStack.isSameItemSameComponents(s, required))
                        .mapToLong(ItemStack::getCount).sum();
                if (count < required.getCount()) return null;
            }
            return line;
        });
    }

    static boolean isScan(ItemStack stack) {
        return TARGETS.containsKey(Gt6ce.scanMaterial(stack));
    }
}
