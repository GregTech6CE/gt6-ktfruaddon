package com.lombinaxmasson.gt6ktfruaddon.network;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import gregtech.api.energy.EnergyType;
import gregtech.api.addon.machine.AddonMachine;
import gregtech.api.addon.machine.BehaviorMachine;
import gregtech.api.energy.EnergyInput;
import gregtech.api.energy.EnergyOutput;
import gregtech.api.machine.MachineCasing;
import gregtech.api.machine.MachineFace;
import gregtech.api.addon.platform.MachineBehavior;
import com.lombinaxmasson.gt6ktfruaddon.core.layout.GuiGrid;
import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Behaviors;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Feature;

/** Inductive tower 30114, quantum hub 30115, and receivers 31117 and 31118. */
public final class WirelessMachines implements Feature {
    static final String INDUCTIVE = "wireless_battery_inductive";
    static final String QUANTUM = "wireless_battery_quantum";
    static final String INDUCTIVE_RECEIVER = "wireless_receiver_inductive";
    static final String QUANTUM_RECEIVER = "wireless_receiver_quantum";

    private static final Map<String, Supplier<MachineBehavior>> BEHAVIORS = new Behaviors()
            .add(INDUCTIVE, () -> new WirelessTower(false))
            .add(QUANTUM, () -> new WirelessTower(true))
            .add(INDUCTIVE_RECEIVER, () -> new WirelessReceiver(false))
            .add(QUANTUM_RECEIVER, () -> new WirelessReceiver(true))
            .build();

    @Override
    public List<AddonMachine> machines() {
        List<AddonMachine> machines = new ArrayList<>();
        machines.add(inductiveTower());
        machines.add(quantumTower());
        machines.add(receiver(INDUCTIVE_RECEIVER, "Tungstensteel", 8192, 4));
        machines.add(receiver(QUANTUM_RECEIVER, "Naquadria", 32768, 16));
        return List.copyOf(machines);
    }

    @Override
    public Map<String, Supplier<MachineBehavior>> behaviors() {
        return BEHAVIORS;
    }

    /** Nominal 4096 accepts 2048–8192 on the main input. */
    private static BehaviorMachine inductiveTower() {
        return BehaviorMachine.builder(MachineCasing.builder(INDUCTIVE, "Tungstensteel").machineType(INDUCTIVE).build())
                .energy(EnergyInput.builder(EnergyType.EU, 4096).faces(MachineFace.BOTTOM).capacity(WirelessTower.INDUCTIVE_CAPACITY).build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .toggle("gt6ktfruaddon.wireless_battery.sealed", GuiGrid.TOGGLE_X, 64, true)
                .build();
    }

    /**
     * Quantum hub accepts 1–32768 EU via auxiliary energy and 8192–32768 EU on the bottom.
     * The main buffer locks its type from the first packet, as the source does.
     */
    private static BehaviorMachine quantumTower() {
        return BehaviorMachine.builder(MachineCasing.builder(QUANTUM, "Naquadria").machineType(QUANTUM).build())
                .energy(EnergyInput.builder(EnergyType.EU, 16384).anyType().faces(MachineFace.BOTTOM)
                        .capacity(WirelessTower.QUANTUM_CAPACITY).build())
                .auxiliaryEnergy(EnergyInput.builder(EnergyType.EU, 16384)
                        .range(1, 32768)
                        .faces(MachineFace.BACK, MachineFace.LEFT, MachineFace.RIGHT, MachineFace.TOP)
                        .capacity(WirelessTower.QUANTUM_CAPACITY)
                        .build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .toggle("gt6ktfruaddon.wireless_battery.sealed", GuiGrid.TOGGLE_X, 64, true)
                .build();
    }

    private static BehaviorMachine receiver(String id, String material, long voltage, long ampere) {
        return BehaviorMachine.builder(MachineCasing.builder(id, material).machineType(id).build())
                .energy(EnergyInput.builder(EnergyType.EU, 1).faces(MachineFace.BOTTOM).capacity(voltage * ampere).build())
                .energyOutput(EnergyOutput.builder(EnergyType.EU, voltage, ampere).faces(MachineFace.FRONT).build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .toggle("gt6ktfruaddon.wireless_receiver.stopped", GuiGrid.TOGGLE_X, 64, false)
                .build();
    }
}
