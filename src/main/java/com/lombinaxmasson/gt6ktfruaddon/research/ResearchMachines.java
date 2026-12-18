package com.lombinaxmasson.gt6ktfruaddon.research;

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
import gregtech.api.multiblock.StructureLayout;
import gregtech.api.addon.platform.MachineBehavior;
import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Behaviors;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Feature;
import com.lombinaxmasson.gt6ktfruaddon.recipe.RecipeMaps;

/** Tables and active-project workstations. Assemblers check a physical database behind the controller. */
public final class ResearchMachines implements Feature {
    static final String EARLY = "early_research_assembler";
    static final String SUBQUANTUM = "subquantum_structure_analysis_station";
    static final String ASSEMBLER = "research_assembler";
    static final String REACTOR = "research_reactor";
    static final String OPTICAL = "optical_microscope";
    static final String ELECTRON = "electron_microscope";
    static final String ANALYZER = "quantum_state_analysis_station";

    private static final String[] TABLES = {
            "research_monitor",
            "research_table_circuit",
            "research_table_item",
            "research_table_printer",
            "research_database_item",
            "research_database_online",
            "research_table_identify",
            "research_table_compute",
            "research_table_current_control"
    };
    private static final Map<String, Supplier<MachineBehavior>> BEHAVIORS = declareBehaviors();

    @Override
    public List<RecipeTable> recipeTables() {
        List<RecipeTable> maps = new ArrayList<>();
        maps.add(RecipeMaps.table(RecipeMaps.RESEARCH_ASSEMBLER, "Research Assembler", "researchassembler", 9, 6, 0, 3, 3, 0, 1));
        maps.add(RecipeMaps.table(RecipeMaps.RESEARCH_REACTOR, "Research Reactor", "fusion", 9, 6, 0, 6, 6, 0, 1));
        return List.copyOf(maps);
    }

    @Override
    public List<AddonMachine> machines() {
        List<AddonMachine> machines = new ArrayList<>();
        for (String id : TABLES) table(machines, id);
        machines.add(researchMachine(ASSEMBLER, "Aluminium", RecipeMaps.RESEARCH_ASSEMBLER, "gt.recipe.assembler"));
        machines.add(researchMachine(REACTOR, "StainlessSteel", RecipeMaps.RESEARCH_REACTOR));
        machines.add(microscope(OPTICAL, "Aluminium", 128, 16, 512, 16384));
        machines.add(microscope(ELECTRON, "StainlessSteel", 512, 16, 4096, 131072));
        machines.add(analyzer(ANALYZER));
        machines.add(analyzer(SUBQUANTUM));
        machines.add(researchMachine(EARLY, "Bronze", RecipeMaps.RESEARCH_ASSEMBLER));
        return List.copyOf(machines);
    }

    @Override
    public List<StructureLayout> layouts() {
        List<StructureLayout> layouts = new ArrayList<>();
        layouts.add(ResearchLayouts.assembler(ASSEMBLER));
        layouts.add(ResearchLayouts.assembler(REACTOR));
        return List.copyOf(layouts);
    }

    @Override
    public Map<String, Supplier<MachineBehavior>> behaviors() {
        return BEHAVIORS;
    }

    private static Map<String, Supplier<MachineBehavior>> declareBehaviors() {
        Behaviors behaviors = new Behaviors();
        for (String id : TABLES) behaviors.add(id, () -> "research_monitor".equals(id) ? new ResearchMonitor() : new ResearchTable(id));
        return behaviors
                .add(ASSEMBLER, () -> new ResearchAssembler(8, RecipeMaps.RESEARCH_ASSEMBLER, "gt.recipe.assembler"))
                .add(REACTOR, () -> new ResearchAssembler(8, RecipeMaps.RESEARCH_REACTOR))
                .add(OPTICAL, () -> new Microscope(256))
                .add(ELECTRON, () -> new Microscope(4096))
                .add(SUBQUANTUM, () -> new QuantumStateAnalysisStation(true))
                .add(EARLY, () -> new ResearchAssembler(4, RecipeMaps.RESEARCH_ASSEMBLER))
                .add(ANALYZER, QuantumStateAnalysisStation::new)
                .build();
    }

    private static void table(List<AddonMachine> machines, String id) {
        String material = id.equals("research_table_identify") ? "StainlessSteel" : "Iron";
        var builder = MachineSpec.builder(MachineCasing.builder(id, material).machineType(id).build())
                .energy(EnergyInput.builder(EnergyType.EU, 512).faces(MachineFace.BOTTOM).capacity(512).build())
                .gui(Ktfru.PLACEHOLDER_GUI);
        switch (id) {
            case "research_monitor" -> builder.energy(EnergyInput.builder(EnergyType.ANY, 512)
                    .anyType().anyPacket().faces(MachineFace.all()).capacity(Long.MAX_VALUE).build())
                    .fluid(64000, 154, 12, MachineSpec.SlotRole.ANY);
            case "research_table_item" -> builder.item(44, 26, MachineSpec.SlotRole.INPUT)
                    .item(112, 26, MachineSpec.SlotRole.OUTPUT);
            case "research_table_printer" -> builder.item(112, 26, MachineSpec.SlotRole.OUTPUT);
            case "research_database_item" -> {
                builder.progress(126, 30);
                for (int i = 0; i < 9; i++) builder.item(62 + i % 3 * 18, 12 + i / 3 * 18, MachineSpec.SlotRole.ANY);
            }
        }
        machines.add(builder.build());
    }

    /** EU 131072, accepted packets 64–524288 on auxiliary faces. Checks the research database two blocks behind. */
    private static MachineSpec researchMachine(String id, String material, String... maps) {
        var builder = MachineSpec.builder(MachineCasing.builder(id, material).machineType(id).build());
        if (id.equals(EARLY)) {
            builder.energy(EnergyInput.builder(EnergyType.RF, 64).range(8, 256)
                    .faces(MachineFace.values()).capacity(256).build());
        } else {
            builder.energy(EnergyInput.builder(EnergyType.EU, 131072).faces(MachineFace.BOTTOM).capacity(524288).build())
                    .auxiliaryEnergy(EnergyInput.builder(EnergyType.EU, 131072).range(64, 524288)
                            .faces(MachineFace.BACK, MachineFace.LEFT, MachineFace.RIGHT, MachineFace.TOP)
                            .capacity(524288).build());
        }
        // Append the extra inputs after the two legacy outputs to preserve saved slot indices.
        for (int i = 0; i < 11; i++) {
            int input = i < 6 ? i : i - 2;
            boolean output = i == 6 || i == 7;
            builder.item(output ? 132 + 18 * (i - 6) : 17 + 18 * (input % 3),
                    output ? 12 : 11 + 18 * (input / 3), ResearchAssembler.SLOTS.itemRole(i));
        }
        return builder.gui(Ktfru.PLACEHOLDER_GUI).energyGauge(3, 10).progress(137, 42)
                .fluid(16_000, 72, 10, ResearchAssembler.SLOTS.fluidRole(0))
                .fluid(16_000, 90, 10, ResearchAssembler.SLOTS.fluidRole(1))
                .fluid(16_000, 108, 10, ResearchAssembler.SLOTS.fluidRole(2))
                .recipeMaps(maps)
                .build();
    }

    /** The source machine has no energy demand; 512 EU keeps the behavior machine constructible. */
    private static MachineSpec analyzer(String id) {
        return MachineSpec.builder(MachineCasing.builder(id, "Platinum").machineType(id).build())
                .energy(EnergyInput.builder(EnergyType.EU, 512).faces(MachineFace.BOTTOM).capacity(512).build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .item(44, 26, MachineSpec.SlotRole.INPUT)
                .build();
    }

    private static MachineSpec microscope(String id, String material, long eu, long min, long max, long capacity) {
        return MachineSpec.builder(MachineCasing.builder(id, material).machineType(id).build())
                .energy(EnergyInput.builder(EnergyType.EU, eu).faces(MachineFace.BOTTOM).capacity(capacity).build())
                .auxiliaryEnergy(EnergyInput.builder(EnergyType.EU, eu)
                        .range(min, max)
                        .faces(MachineFace.BACK, MachineFace.LEFT, MachineFace.RIGHT, MachineFace.TOP)
                        .capacity(capacity)
                        .build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .item(44, 26, MachineSpec.SlotRole.INPUT)
                .item(112, 26, MachineSpec.SlotRole.OUTPUT)
                .build();
    }
}
