package com.lombinaxmasson.gt6ktfruaddon.fusion;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import gregtech.api.energy.EnergyType;
import gregtech.api.addon.machine.AddonMachine;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineSpec;
import gregtech.api.energy.EnergyInput;
import gregtech.api.machine.MachineCasing;
import gregtech.api.machine.MachineFace;
import gregtech.api.addon.recipe.RecipeTable;
import gregtech.api.addon.platform.MachineBehavior;
import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Behaviors;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Feature;
import com.lombinaxmasson.gt6ktfruaddon.recipe.RecipeMaps;

/**
 * The experimental and tier 1 tokamaks with LU-driven plasma and EU output,
 * and the two laser fusion controllers (30071, 30072) with
 * discrete LU pulse storage, a peak check and mandatory cooling.
 */
public final class FusionMachines implements Feature {
    static final String LASER_EXP = "laser_fusion_experimental";
    static final String LASER_IND = "laser_fusion_industrial";

    private static final Map<String, Supplier<MachineBehavior>> BEHAVIORS = new Behaviors()
            .add(TokamakTier.EXPERIMENTAL.id, () -> new Tokamak(TokamakTier.EXPERIMENTAL))
            .add(TokamakTier.T1.id, () -> new Tokamak(TokamakTier.T1))
            .add(LASER_EXP, LaserFusion::experimental)
            .add(LASER_IND, LaserFusion::industrial)
            .build();

    @Override
    public List<RecipeTable> recipeTables() {
        List<RecipeTable> maps = new ArrayList<>();
        maps.add(RecipeMaps.table(RecipeMaps.FUSION_TOKAMAK, "Fusion Tokamak", "fusiontokamak", 3, 3, 0, 6, 6, 1, 1));
        maps.add(RecipeMaps.table(RecipeMaps.FUSION_TOKAMAK_EXPERIMENTAL, "Experimental Fusion Tokamak", "fusiontokamak", 1, 1, 0, 2, 2, 1, 1));
        maps.add(RecipeMaps.table(RecipeMaps.LASER_FUSION, "Laser Inertial Fusion", "gascompressor", 3, 3, 0, 3, 3, 0, 1));
        maps.add(RecipeMaps.table(RecipeMaps.LASER_FUSION_EXPERIMENTAL, "Experimental Laser Fusion", "gascompressor", 3, 3, 0, 3, 3, 0, 1));
        return List.copyOf(maps);
    }

    @Override
    public List<AddonMachine> machines() {
        List<AddonMachine> machines = new ArrayList<>();
        for (var tier : TokamakTier.values()) machines.add(tier.machine());
        machines.add(laser(LASER_EXP, RecipeMaps.LASER_FUSION_EXPERIMENTAL, "Tungstensteel", 131_072L, 2L * 8L * 1024L * 1024L));
        machines.add(laser(LASER_IND, RecipeMaps.LASER_FUSION, "Osmium", 2_097_152L, 8L * 134_217_728L));
        return List.copyOf(machines);
    }

    @Override
    public Map<String, Supplier<MachineBehavior>> behaviors() {
        return BEHAVIORS;
    }

    private static MachineSpec laser(String id, String map, String material, long maxPacket, long pulseCapacity) {
        return MachineSpec.builder(MachineCasing.builder(id, material).machineType(id).build())
                .energy(EnergyInput.builder(EnergyType.LU, maxPacket / 2)
                        .faces(MachineFace.TOP)
                        .capacity(pulseCapacity)
                        .build())
                .auxiliaryEnergy(EnergyInput.builder(EnergyType.LU, maxPacket)
                        .range(1, maxPacket)
                        .faces(MachineFace.BOTTOM, MachineFace.BACK, MachineFace.LEFT, MachineFace.RIGHT)
                        .capacity(pulseCapacity)
                        .build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .energyGauge(84, 8)
                .progress(84, 64)
                .item(8, 26, LaserFusion.SLOTS.itemRole(0))
                .item(26, 26, LaserFusion.SLOTS.itemRole(1))
                .item(156, 26, LaserFusion.SLOTS.itemRole(2))
                .fluid(8_000, 46, 8, LaserFusion.SLOTS.fluidRole(0))
                .fluid(8_000, 66, 8, LaserFusion.SLOTS.fluidRole(1))
                .fluid(8_000, 116, 8, LaserFusion.SLOTS.fluidRole(2))
                .fluid(8_000, 136, 8, LaserFusion.SLOTS.fluidRole(3))
                .recipeMaps(map)
                .build();
    }
}
