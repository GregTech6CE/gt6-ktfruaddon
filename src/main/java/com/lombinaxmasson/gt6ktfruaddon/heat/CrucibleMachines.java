package com.lombinaxmasson.gt6ktfruaddon.heat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import gregtech.api.energy.EnergyType;
import gregtech.api.addon.machine.AddonMachine;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineSpec;
import gregtech.api.energy.EnergyInput;
import gregtech.api.addon.machine.LayoutPart;
import gregtech.api.machine.MachineCasing;
import gregtech.api.machine.MachineFace;
import gregtech.api.multiblock.StructureLayout;
import gregtech.api.addon.platform.MachineBehavior;
import com.lombinaxmasson.gt6ktfruaddon.core.layout.GuiGrid;
import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Behaviors;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Feature;

/**
 * Electromagnetic crucible and its portable casting vessels.
 */
public final class CrucibleMachines implements Feature {
    public static final Map<String, String> ARTISAN = java.util.Collections.unmodifiableMap(new java.util.TreeMap<>(Map.of(
            "artisan_tank_ceramic", "Ceramic", "artisan_tank_chrome", "Chromium", "artisan_tank_iridium", "Iridium")));
    static final String CRUCIBLE = "electromagnet_crucible";

    private static final Map<String, Supplier<MachineBehavior>> BEHAVIORS = new Behaviors()
            .add(CRUCIBLE, Crucible::new)
            .build();

    @Override
    public List<AddonMachine> machines() {
        List<AddonMachine> machines = new ArrayList<>();
        machines.add(MachineSpec.builder(MachineCasing.builder(CRUCIBLE, "Titanium").machineType(CRUCIBLE).build())
                .energy(EnergyInput.builder(EnergyType.EU, CrucibleCharge.BASE).range(1, 1024)
                        .faces(MachineFace.all()).capacity(8192).build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .item(GuiGrid.INPUT_X, GuiGrid.TOP, MachineSpec.SlotRole.ANY)
                .toggle("gt6ktfruaddon.crucible.stopped", GuiGrid.TOGGLE_X, 64, false)
                .build());
        return List.copyOf(machines);
    }

    @Override public List<String> derivedBlockIds() { return List.copyOf(ARTISAN.keySet()); }

    @Override
    public List<StructureLayout> layouts() {
        List<StructureLayout> layouts = new ArrayList<>();
        layouts.add(CrucibleLayouts.crucible(CRUCIBLE));
        return List.copyOf(layouts);
    }

    @Override
    public List<LayoutPart> parts() {
        List<LayoutPart> parts = new ArrayList<>();
        parts.add(LayoutPart.builder("crucible_screen", "Chromium").hardness(6.0F).build());
        return List.copyOf(parts);
    }

    @Override
    public Map<String, Supplier<MachineBehavior>> behaviors() {
        return BEHAVIORS;
    }
}
