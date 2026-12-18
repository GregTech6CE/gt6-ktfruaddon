package com.lombinaxmasson.gt6ktfruaddon.fusion;

import java.util.List;

import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineEntity;
import com.lombinaxmasson.gt6ktfruaddon.generated.KtfruItems;
import com.lombinaxmasson.gt6ktfruaddon.recipe.RecipeMaps;
import com.lombinaxmasson.gt6ktfruaddon.registry.Features;
import gregtech.api.addon.platform.AddonFluids;
import gregtech.api.addon.platform.AddonItems;
import gregtech.api.addon.platform.AddonRecipes;
import gregtech.api.material.GregTechMaterials;
import gregtech.api.material.OreProcessingMaterialHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Ktfru.MODID)
@PrefixGameTestTemplate(false)
public final class SourceRecipeTests {
    @GameTest(template = "machine_test")
    public static void laserVariantsSelectTheirOwnRows(GameTestHelper test) {
        var pos = test.absolutePos(new BlockPos(2, 2, 2));
        for (String variant : List.of("laser_fusion_experimental", "laser_fusion_industrial")) {
            var block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(Ktfru.MODID, variant));
            test.getLevel().setBlockAndUpdate(pos, block.defaultBlockState());
            var machine = (MachineEntity) test.getLevel().getBlockEntity(pos);
            var behavior = (LaserFusion) Features.get().createBehavior(variant);
            boolean experiment = variant.endsWith("experimental");
            for (boolean dt : List.of(true, false)) {
                var item = KtfruItems.stack(dt ? "laser_target_dt" : "laser_target_li6", 1);
                machine.inventory().set(0, item);
                machine.fluids().drain(0, 8000, false);
                machine.fluids().fill(0, AddonFluids.still("Deuterium", dt ? 4000 : 2000), false);
                var line = behavior.target(machine);
                String data = dt ? "laser_fusion_compression_data" : "laser_fusion_neutron_data";
                var expected = KtfruItems.stack(experiment ? data : "neutron", experiment || !dt ? 1 : 4);
                test.assertTrue(line != null && ItemStack.matches(line.itemOutputs()[0], expected), variant + " " + item);
                if (experiment) test.assertValueEqual(line.outputChances()[0], 5000, "experiment chance");
                test.assertValueEqual(line.special(), dt ? 10000000L : 12000000L, "pulse");
            }
        }
        test.succeed();
    }

    @GameTest(template = "machine_test")
    public static void crushedOreAndByproducts(GameTestHelper test) {
        var map = AddonRecipes.map(RecipeMaps.ORE_PROCESS);
        for (String name : List.of("Iron", "Copper", "Magnetite", "Galena", "Chalcopyrite", "Cassiterite")) {
            var by = OreProcessingMaterialHelper.rule(GregTechMaterials.resolve(name).orElseThrow()).byproducts();
            for (boolean tiny : List.of(false, true)) {
                int water = tiny ? 200 : 3600;
                var ore = AddonItems.stack(tiny ? "crushedTiny" : "crushed", name, tiny ? 1 : 2);
                var row = map.find(List.of(ore), List.of(AddonFluids.still("Water", water)), true, 3, 9);
                test.assertTrue(row != null, "Missing " + ore);
                test.assertValueEqual(row.energyPerTick(), 128L, "EU");
                test.assertValueEqual(row.duration(), 100L, "duration");
                test.assertValueEqual(row.fluidOutputs()[0].getAmount(), water, "sluice water");
                var out = row.itemOutputs();
                test.assertValueEqual(out.length, 9, "dust count");
                test.assertTrue(ItemStack.matches(out[0], AddonItems.stack(tiny ? "dustDiv72" : "dust", name,
                        tiny ? 12 : 3)), "main product");
                for (int i = 0; i < 8; i++) {
                    String product = i < by.size() ? by.get(i).name() : name;
                    test.assertTrue(ItemStack.matches(out[i + 1], AddonItems.stack(tiny ? "dustDiv72" : "dustSmall",
                            product)), "product " + i + " of " + ore);
                }
            }
        }
        test.succeed();
    }
}
