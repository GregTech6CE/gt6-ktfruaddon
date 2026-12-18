package com.lombinaxmasson.gt6ktfruaddon.registry;

import java.util.List;

import com.lombinaxmasson.gt6ktfruaddon.generated.OreMaterials;
import com.lombinaxmasson.gt6ktfruaddon.recipe.RecipeMaps;
import gregtech.api.addon.platform.AddonFluids;
import gregtech.api.addon.platform.AddonItems;
import gregtech.api.addon.platform.AddonRecipes;
import gregtech.api.material.GregTechMaterials;
import gregtech.api.material.MaterialKey;
import gregtech.api.material.OreProcessingMaterialHelper;
import net.minecraft.world.item.ItemStack;

/** recipe/recipe/listener/recipeOreProcess.java, OneStepOreProcess, after GT publishes material bindings. */
public final class OreProcessingRows {
    private OreProcessingRows() {}

    public static void register() {
        var map = AddonRecipes.map(RecipeMaps.ORE_PROCESS);
        var registered = new java.util.HashSet<net.minecraft.world.item.Item>();
        for (String name : OreMaterials.NAMES) {
            var input = AddonItems.stack("crushed", name, 2);
            if (input.isEmpty() || !registered.add(input.getItem())) continue;
            var key = GregTechMaterials.resolve(name).orElseThrow();
            var byproducts = OreProcessingMaterialHelper.rule(key).byproducts();
            register(map, input, key, byproducts, false);
            register(map, AddonItems.stack("crushedTiny", name), key, byproducts, true);
        }
    }

    private static void register(AddonRecipes.RecipeMap map, ItemStack input, MaterialKey ore,
                                 List<MaterialKey> byproducts, boolean tiny) {
        if (input.isEmpty()) return;
        ItemStack[] outputs = new ItemStack[9];
        outputs[0] = AddonItems.stack(tiny ? "dustDiv72" : "dust", ore.name(), tiny ? 12 : 3);
        for (int i = 0; i < 8; i++) {
            MaterialKey material = i < byproducts.size() ? byproducts.get(i) : ore;
            outputs[i + 1] = AddonItems.stack(tiny ? "dustDiv72" : "dustSmall", material.name());
        }
        // A missing form must not turn into an unrelated byproduct or a cheaper partial recipe.
        for (var output : outputs) if (output.isEmpty()) return;
        int water = tiny ? 200 : 3600;
        var row = AddonRecipes.Line.builder().itemInputs(input).itemOutputs(outputs)
                .fluidInputs(AddonFluids.still("Water", water)).fluidOutputs(AddonFluids.still("Sluice", water))
                .energyPerTick(128).duration(100).build();
        if (map.add(row) == null) throw new IllegalStateException("OreProcessSystem rejected " + input);
    }
}
