package com.lombinaxmasson.gt6ktfruaddon.quantum;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import gregtech.api.energy.EnergyType;
import gregtech.api.addon.machine.AddonMachine;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineSpec;
import gregtech.api.energy.EnergyInput;
import gregtech.api.energy.EnergyOutput;
import gregtech.api.machine.MachineCasing;
import gregtech.api.machine.MachineFace;
import gregtech.api.machine.MachineIo;
import gregtech.api.addon.recipe.RecipeMachine;
import gregtech.api.addon.recipe.RecipeTable;
import gregtech.api.addon.platform.MachineBehavior;
import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Behaviors;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Feature;
import com.lombinaxmasson.gt6ktfruaddon.recipe.RecipeMaps;

/**
 * The quantum chain, whose recipes the source keeps in QuantumEntry and QuantumObservation: the two mirror
 * gold machines, the quantum gold chamber, the quantum observation tower and the quantum communication
 * relay (30074), a paired EU-to-QU recipe runner that emits 128 QU/tick from the top face.
 */
public final class QuantumMachines implements Feature {
    static final String QUANTUM_RELAY = "quantum_communication_relay";

    private static final Map<String, Supplier<MachineBehavior>> BEHAVIORS = new Behaviors()
            .add(QuantumProcessor.ORGANIC, () -> new QuantumProcessor(QuantumProcessor.ORGANIC))
            .add(QuantumProcessor.INTERFEROMETER, () -> new QuantumProcessor(QuantumProcessor.INTERFEROMETER))
            .add(QuantumProcessor.COUPLER, () -> new QuantumProcessor(QuantumProcessor.COUPLER))
            .add(QUANTUM_RELAY, QuantumRelay::new)
            .build();

    @Override
    public List<RecipeTable> recipeTables() {
        List<RecipeTable> maps = new ArrayList<>();
        maps.add(RecipeMaps.table(RecipeMaps.MIRROR_GOLD_SYNTHESIS, "Mirror Gold Synthesis", "gascompressor", 5, 5, 0, 2, 2, 0, 1));
        maps.add(RecipeMaps.table(RecipeMaps.MIRROR_GOLD_QUANTUMIZATION, "Mirror Gold Quantumization", "gascompressor", 5, 5, 0, 2, 2, 0, 1));
        maps.add(RecipeMaps.table(RecipeMaps.QUANTUM_GOLD, "Quantum Gold Synthesis", "gascompressor", 4, 4, 0, 2, 2, 0, 1));
        maps.add(RecipeMaps.table(RecipeMaps.QUANTUM_OBSERVATION, "Quantum Observation", "gascompressor", 4, 4, 0, 2, 2, 0, 1));
        maps.add(RecipeMaps.table(RecipeMaps.QUANTUM_COMMUNICATION, "Quantum Communication", "gascompressor", 1, 1, 0, 0, 0, 0, 1));
        maps.add(RecipeMaps.table(RecipeMaps.SUBQUANTUM, "Subquantum Interferometry", "gascompressor", 4, 4, 0, 1, 0, 0, 1));
        maps.add(RecipeMaps.table(RecipeMaps.QUARK_COUPLING, "Quark Coupling", "gascompressor", 12, 3, 0, 0, 0, 0, 1));
        maps.add(RecipeMaps.table(RecipeMaps.ORGANIC, "Quantum Organic Synthesis", "gascompressor", 5, 1, 1, 1, 0, 1, 1));
        return List.copyOf(maps);
    }

    @Override
    public List<AddonMachine> machines() {
        List<AddonMachine> machines = new ArrayList<>();
        machines.add(mirrorGold("mirror_gold_synthesis", "Iridium", 8192, RecipeMaps.MIRROR_GOLD_SYNTHESIS));
        machines.add(mirrorGold("mirror_gold_quantumization", "Naquadria", 16384, RecipeMaps.MIRROR_GOLD_QUANTUMIZATION));
        machines.add(large("quantum_gold_chamber", "Naquadria", 65536, RecipeMaps.QUANTUM_GOLD));
        machines.add(large("quantum_observation_tower", "Trinaquadalloy", 16384, RecipeMaps.QUANTUM_OBSERVATION));
        machines.add(quantumRelay());
        machines.add(QuantumProcessor.machine(QuantumProcessor.ORGANIC, 512, 128, 2048));
        machines.add(QuantumProcessor.machine(QuantumProcessor.INTERFEROMETER, 4096, 1024, 8192));
        machines.add(QuantumProcessor.machine(QuantumProcessor.COUPLER, 4194304, 32768, 4194304));
        return List.copyOf(machines);
    }

    @Override
    public Map<String, Supplier<MachineBehavior>> behaviors() {
        return BEHAVIORS;
    }

    private static RecipeMachine mirrorGold(String id, String material, long eu, String map) {
        var io = MachineIo.builder()
                .itemInputs(MachineFace.TOP).itemAutoInput(MachineFace.TOP)
                .itemOutputs(MachineFace.BOTTOM).itemAutoOutput(MachineFace.BOTTOM)
                .fluidInputs(MachineFace.LEFT).fluidAutoInput(MachineFace.LEFT)
                .fluidOutputs(MachineFace.RIGHT).fluidAutoOutput(MachineFace.RIGHT);
        return RecipeMachine.builder(MachineCasing.builder(id, material).machineType(id).build())
                .recipeMap(map)
                .basic()
                .energy(EnergyInput.builder(EnergyType.EU, eu).faces(MachineFace.BACK).build())
                .io(io.build())
                .build();
    }

    private static RecipeMachine large(String id, String material, long eu, String map) {
        return RecipeMachine.builder(MachineCasing.builder(id, material).machineType(id).build())
                .recipeMap(map)
                .largeRecipe()
                .energy(EnergyInput.builder(EnergyType.EU, eu).faces().build())
                .structureKeys(List.of("gt6ktfruaddon.structure." + id + ".1"))
                .build();
    }

    private static MachineSpec quantumRelay() {
        return MachineSpec.builder(MachineCasing.builder(QUANTUM_RELAY, "Iridium")
                        .machineType(QUANTUM_RELAY).build())
                .energy(EnergyInput.builder(EnergyType.QU, QuantumRelay.QU_PER_TICK)
                        .faces(MachineFace.BOTTOM)
                        .capacity(QuantumRelay.ENERGY_CAPACITY)
                        .build())
                .auxiliaryEnergy(EnergyInput.builder(EnergyType.EU, 8192)
                        .range(2048, 32768)
                        .faces(MachineFace.BACK, MachineFace.LEFT, MachineFace.RIGHT)
                        .capacity(QuantumRelay.ENERGY_CAPACITY)
                        .build())
                .energyOutput(EnergyOutput.builder(EnergyType.QU, QuantumRelay.QU_PER_TICK, 1)
                        .faces(MachineFace.TOP)
                        .build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .progress(76, 26)
                .toggle("gt6ktfruaddon.wireless_receiver.stopped", 150, 8, false)
                .item(44, 26, QuantumRelay.SLOTS.itemRole(0))
                .item(112, 26, QuantumRelay.SLOTS.itemRole(1))
                .recipeMaps(RecipeMaps.QUANTUM_COMMUNICATION)
                .build();
    }
}
