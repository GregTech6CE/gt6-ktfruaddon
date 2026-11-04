package com.lombinaxmasson.gt6ktfruaddon.research;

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
import gregtech.api.addon.recipe.RecipeTable;
import gregtech.api.multiblock.StructureLayout;
import gregtech.api.addon.platform.MachineBehavior;
import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Behaviors;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Feature;
import com.lombinaxmasson.gt6ktfruaddon.recipe.RecipeMaps;

/**
 * Research blocks from {@code tileEntityInit0}. The assembler and reactor check
 * the {@code research_monitor} two blocks behind the controller before running a recipe.
 * Microscopes unlock examined items into their bound or adjacent monitor.
 */
public final class ResearchMachines implements Feature {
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
        for (String id : TABLES) behaviors.add(id, () -> "research_monitor".equals(id) ? new ResearchMonitor() : new ResearchTable());
        return behaviors
                .add(ASSEMBLER, () -> new ResearchAssembler(RecipeMaps.RESEARCH_ASSEMBLER, "gt.recipe.assembler"))
                .add(REACTOR, () -> new ResearchAssembler(RecipeMaps.RESEARCH_REACTOR))
                .add(OPTICAL, () -> new Microscope(256))
                .add(ELECTRON, () -> new Microscope(4096))
                .add(ANALYZER, QuantumStateAnalysisStation::new)
                .build();
    }

    /** Bottom EU satisfies the required behavior input; front emits one 512 EU packet. */
    private static void table(List<AddonMachine> machines, String id) {
        machines.add(BehaviorMachine.builder(MachineCasing.builder(id, "StainlessSteel").machineType(id).build())
                .energy(EnergyInput.builder(EnergyType.EU, 512).faces(MachineFace.BOTTOM).capacity(512).build())
                .energyOutput(EnergyOutput.builder(EnergyType.EU, 512, 1).faces(MachineFace.FRONT).build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .build());
    }

    /** EU 131072, accepted packets 64–524288 on auxiliary faces. Checks the research monitor two blocks behind. */
    private static BehaviorMachine researchMachine(String id, String material, String... maps) {
        return BehaviorMachine.builder(MachineCasing.builder(id, material).machineType(id).build())
                .energy(EnergyInput.builder(EnergyType.EU, 131072).faces(MachineFace.BOTTOM).capacity(524288).build())
                .auxiliaryEnergy(EnergyInput.builder(EnergyType.EU, 131072)
                        .range(64, 524288)
                        .faces(MachineFace.BACK, MachineFace.LEFT, MachineFace.RIGHT, MachineFace.TOP)
                        .capacity(524288)
                        .build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .energyGauge(6, 8)
                .progress(100, 26)
                .item(22, 8, ResearchAssembler.SLOTS.itemRole(0))
                .item(40, 8, ResearchAssembler.SLOTS.itemRole(1))
                .item(22, 26, ResearchAssembler.SLOTS.itemRole(2))
                .item(40, 26, ResearchAssembler.SLOTS.itemRole(3))
                .item(22, 44, ResearchAssembler.SLOTS.itemRole(4))
                .item(40, 44, ResearchAssembler.SLOTS.itemRole(5))
                .item(148, 17, ResearchAssembler.SLOTS.itemRole(6))
                .item(148, 35, ResearchAssembler.SLOTS.itemRole(7))
                .fluid(16_000, 60, 8, ResearchAssembler.SLOTS.fluidRole(0))
                .fluid(16_000, 80, 8, ResearchAssembler.SLOTS.fluidRole(1))
                .fluid(16_000, 126, 8, ResearchAssembler.SLOTS.fluidRole(2))
                .recipeMaps(maps)
                .build();
    }

    /** The source machine has no energy demand; 512 EU keeps the behavior machine constructible. */
    private static BehaviorMachine analyzer(String id) {
        return BehaviorMachine.builder(MachineCasing.builder(id, "Platinum").machineType(id).build())
                .energy(EnergyInput.builder(EnergyType.EU, 512).faces(MachineFace.BOTTOM).capacity(512).build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .item(44, 26, BehaviorMachine.SlotRole.INPUT)
                .build();
    }

    private static BehaviorMachine microscope(String id, String material, long eu, long min, long max, long capacity) {
        return BehaviorMachine.builder(MachineCasing.builder(id, material).machineType(id).build())
                .energy(EnergyInput.builder(EnergyType.EU, eu).faces(MachineFace.BOTTOM).capacity(capacity).build())
                .auxiliaryEnergy(EnergyInput.builder(EnergyType.EU, eu)
                        .range(min, max)
                        .faces(MachineFace.BACK, MachineFace.LEFT, MachineFace.RIGHT, MachineFace.TOP)
                        .capacity(capacity)
                        .build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .item(44, 26, BehaviorMachine.SlotRole.INPUT)
                .item(112, 26, BehaviorMachine.SlotRole.OUTPUT)
                .build();
    }
}
