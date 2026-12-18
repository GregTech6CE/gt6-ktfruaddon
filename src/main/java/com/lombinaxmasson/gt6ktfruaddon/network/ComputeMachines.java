package com.lombinaxmasson.gt6ktfruaddon.network;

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
import gregtech.api.addon.platform.MachineBehavior;
import com.lombinaxmasson.gt6ktfruaddon.core.layout.GuiGrid;
import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Behaviors;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Feature;

/**
 * Live compute blocks. 1100, 1102 and 1104 stay commented out in the source.
 * 1101 is replaced by the three wireless multiblock controllers.
 */
public final class ComputeMachines implements Feature {
    static final String WIRELESS = "wireless_compute_controller";
    static final String NODE = "wireless_compute_node_aluminium";
    static final String QUANTUM_NODE = "quantum_compute_node_naquadah";

    private static final Map<String, Supplier<MachineBehavior>> BEHAVIORS = new Behaviors()
            .add("compute_user", () -> new ComputeUser(133))
            .add("dream_brain", () -> new ComputeUser(0))
            .add("compute_cluster", () -> new ComputeCluster())
            .add("compute_cluster_simple", () -> new ComputeCluster())
            .add(WIRELESS, () -> new WirelessComputeController())
            .add("wireless_compute_controller_large", () -> new WirelessComputeController())
            .add("wireless_compute_controller_huge", () -> new WirelessComputeController())
            .add("biology_compute_t1", () -> new ComputeArray(262144, 65536, "Biology", 1))
            .add("biology_compute_t2", () -> new ComputeArray(2_097_152, 524288, "Biology", 2))
            .add("biology_compute_t3", () -> new ComputeArray(16_777_216, 4_194_304, "Biology", 4))
            .add("biology_compute_t4", () -> new ComputeArray(67_108_864, 16_777_216, "Biology", 8))
            .add("quantum_compute_t1", () -> new ComputeArray(16_777_216, 65536, "Quantum", 1))
            .add("quantum_compute_t2", () -> new ComputeArray(134_217_728, 262144, "Quantum", 2))
            .add("quantum_compute_t3", () -> new ComputeArray(1_073_741_824, 1_048_576, "Quantum", 3))
            .add("quantum_compute_t4", () -> new ComputeArray(8_589_934_592L, 16_777_216, "Quantum", 4))
            .add("spacetime_compute_t1", () -> new ComputeArray(2_097_152, 2000, "Spacetime", 4))
            .add("spacetime_compute_t2", () -> new ComputeArray(67_108_864, 200000, "Spacetime", 12))
            .add("quantum_compute_center", () -> new ComputeArray(0, 0, "Quantum", 0))
            .add(NODE, () -> new ComputeNode(2000, "Normal", .5f))
            .add("wireless_compute_node_stainless", () -> new ComputeNode(20000, "Normal", .3f))
            .add("wireless_compute_node_chromium", () -> new ComputeNode(200000, "Normal", .2f))
            .add("wireless_compute_node_titanium", () -> new ComputeNode(2000000, "Normal", .1f))
            .add(QUANTUM_NODE, () -> new ComputeNode(65536, "Quantum", 1023f))
            .add("quantum_compute_node_naquadria", () -> new ComputeNode(262144, "Quantum", 1023f))
            .add("quantum_compute_node_enriched", () -> new ComputeNode(1048576, "Quantum", 511f))
            .add("quantum_compute_node_trinaquadalloy", () -> new ComputeNode(16777216, "Quantum", 63f))
            .build();

    @Override
    public List<AddonMachine> machines() {
        List<AddonMachine> machines = new ArrayList<>();
        emitter(machines, "compute_user");
        emitter(machines, "dream_brain");
        node(machines, "compute_cluster", "Chromium", 4);
        node(machines, "compute_cluster_simple", "StainlessSteel", 2);
        wireless(machines, WIRELESS);
        wireless(machines, "wireless_compute_controller_large");
        wireless(machines, "wireless_compute_controller_huge");
        array(machines, "biology_compute_t1", "StainlessSteel");
        array(machines, "biology_compute_t2", "Chromium");
        array(machines, "biology_compute_t3", "Graphene");
        array(machines, "biology_compute_t4", "Trinaquadalloy");
        array(machines, "quantum_compute_t1", "Naquadah");
        array(machines, "quantum_compute_t2", "Naquadria");
        array(machines, "quantum_compute_t3", "Naquadria");
        array(machines, "quantum_compute_t4", "Trinaquadalloy");
        array(machines, "spacetime_compute_t1", "Naquadria");
        array(machines, "spacetime_compute_t2", "Trinaquadalloy");
        array(machines, "quantum_compute_center", "Trinaquadalloy");
        computeNode(machines, NODE, "Aluminium");
        computeNode(machines, "wireless_compute_node_stainless", "StainlessSteel");
        computeNode(machines, "wireless_compute_node_chromium", "Chromium");
        computeNode(machines, "wireless_compute_node_titanium", "Titanium");
        computeNode(machines, QUANTUM_NODE, "Naquadah");
        computeNode(machines, "quantum_compute_node_naquadria", "Naquadria");
        computeNode(machines, "quantum_compute_node_enriched", "Naquadria");
        computeNode(machines, "quantum_compute_node_trinaquadalloy", "Trinaquadalloy");
        return List.copyOf(machines);
    }

    @Override
    public Map<String, Supplier<MachineBehavior>> behaviors() {
        return BEHAVIORS;
    }

    private static void emitter(List<AddonMachine> machines, String id) {
        machines.add(MachineSpec.builder(MachineCasing.builder(id, "StainlessSteel").machineType(id).build())
                .energy(EnergyInput.builder(EnergyType.EU, 512).faces(MachineFace.BOTTOM).capacity(512).build())
                .energyOutput(EnergyOutput.builder(EnergyType.EU, 512, 1).faces(MachineFace.FRONT).build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .build());
    }

    /** The source emits 512 EU. The bottom input keeps the behavior block able to form a structure. */
    private static void wireless(List<AddonMachine> machines, String id) {
        machines.add(MachineSpec.builder(MachineCasing.builder(id, "StainlessSteel").machineType(id).build())
                .energy(EnergyInput.builder(EnergyType.EU, 1).faces(MachineFace.BOTTOM).capacity(1).build())
                .energyOutput(EnergyOutput.builder(EnergyType.EU, 512, 1).faces(MachineFace.FRONT).build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .toggle("gt6ktfruaddon.wireless_receiver.stopped", GuiGrid.TOGGLE_X, 8, false)
                .build());
    }

    private static void array(List<AddonMachine> machines, String id, String material) {
        machines.add(MachineSpec.builder(MachineCasing.builder(id, material).machineType(id).build())
                .energy(EnergyInput.builder(EnergyType.EU, 1).faces(MachineFace.BOTTOM).capacity(1).build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .toggle("gt6ktfruaddon.wireless_receiver.stopped", GuiGrid.TOGGLE_X, 8, false)
                .build());
    }

    private static void node(List<AddonMachine> machines, String id, String material, int slots) {
        var builder = MachineSpec.builder(MachineCasing.builder(id, material).machineType(id).build())
                .energy(EnergyInput.builder(EnergyType.EU, 1).faces(MachineFace.BOTTOM).capacity(1).build())
                .gui(Ktfru.PLACEHOLDER_GUI);
        for (int slot = 0; slot < slots; slot++) {
            builder.item(GuiGrid.INPUT_X + slot * GuiGrid.SLOT_PITCH, GuiGrid.TOP, MachineSpec.SlotRole.INPUT);
        }
        machines.add(builder.build());
    }

    private static void computeNode(List<AddonMachine> machines, String id, String material) {
        machines.add(MachineSpec.builder(MachineCasing.builder(id, material).machineType(id).build())
                .energy(EnergyInput.builder(EnergyType.EU, 1).faces(MachineFace.BOTTOM).capacity(1).build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .build());
    }
}
