package com.lombinaxmasson.gt6ktfruaddon.heat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import gregtech.api.energy.EnergyType;
import gregtech.api.addon.machine.AddonMachine;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineSpec;
import gregtech.api.energy.EnergyInput;
import gregtech.api.energy.EnergyOutput;
import gregtech.api.addon.machine.LayoutPart;
import gregtech.api.machine.MachineCasing;
import gregtech.api.machine.MachineFace;
import gregtech.api.addon.recipe.RecipeTable;
import gregtech.api.multiblock.StructureLayout;
import gregtech.api.addon.platform.MachineBehavior;
import com.lombinaxmasson.gt6ktfruaddon.core.layout.GuiGrid;
import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Behaviors;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Feature;
import com.lombinaxmasson.gt6ktfruaddon.core.layout.Parts;
import com.lombinaxmasson.gt6ktfruaddon.recipe.RecipeMaps;

/**
 * Card 12 controllers. Each layout name is the machine type.
 * A behavior machine still needs one energy input, so a face that the structure
 * leaves open carries it when the source itself has no input.
 */
public final class HeatMachines implements Feature {
    static final String SUN_HEATER = "sun_heater";
    static final String SMALL_MIRROR = "sun_heater_mirror";
    static final String SUN_MIRROR = "sun_heater_mirror_large";
    static final String TIDAL = "tidal_wave_generator";
    static final String OIL_MINER = "oil_miner";
    static final String MANTLE = "mantle_heater";
    /** Layout name, machine type and block id. The recipe map is {@link RecipeMaps#FUEL_DEBURN}. */
    static final String FUEL_DEBURN_TYPE = "fuel_deburn_factory";

    private static final Map<String, Supplier<MachineBehavior>> BEHAVIORS = new Behaviors()
            .add(SUN_HEATER, SunHeater::new)
            .add(SMALL_MIRROR, () -> new SunMirror(true))
            .add(SUN_MIRROR, () -> new SunMirror(false))
            .add(TIDAL, TidalGenerator::new)
            .add(OIL_MINER, OilMiner::new)
            .add(MANTLE, MantleHeater::new)
            .add(FUEL_DEBURN_TYPE, FuelDeburner::new)
            .build();

    @Override
    public List<RecipeTable> recipeTables() {
        List<RecipeTable> maps = new ArrayList<>();
        maps.add(RecipeMaps.table(RecipeMaps.FUEL_DEBURN, "Fuel Deburner", "fueldeburner", 3, 3, 0, 6, 6, 0, 1));
        return List.copyOf(maps);
    }

    @Override
    public List<AddonMachine> machines() {
        List<AddonMachine> machines = new ArrayList<>();
        machines.add(sunHeater());
        machines.add(sunMirror(SMALL_MIRROR, "Aluminium"));
        machines.add(sunMirror(SUN_MIRROR, "StainlessSteel"));
        machines.add(tidal());
        machines.add(oilMiner());
        machines.add(mantle());
        machines.add(fuelDeburn());
        return List.copyOf(machines);
    }

    @Override
    public List<LayoutPart> parts() {
        List<LayoutPart> parts = new ArrayList<>();
        parts.add(Parts.casing("heat_pipe", "Silver", 6.0F));
        parts.add(Parts.casing("heat_pipe_top", "Silver", 6.0F));
        parts.add(Parts.casing("tidal_blade", "StainlessSteel", 6.0F));
        parts.add(Parts.casing("large_sun_mirror_frame", "StainlessSteel", 10.0F));
        parts.add(Parts.casing("large_sun_mirror", "Silver", 10.0F));
        parts.add(Parts.casing("oil_miner_drill", "StainlessSteel", 6.0F));
        parts.add(Parts.casing("mantle_drill_rod", "Tungsten", 6.0F));
        parts.add(Parts.casing("enhanced_frame", "VanadiumSteel", 16.0F));
        parts.add(Parts.casing("chemical_reactor_pipe", "StainlessSteel", 1.0F));
        return List.copyOf(parts);
    }

    @Override
    public List<StructureLayout> layouts() {
        return List.of(
                HeatLayouts.sunHeater(SUN_HEATER),
                HeatLayouts.sunMirror(SUN_MIRROR),
                HeatLayouts.tidal(TIDAL),
                HeatLayouts.oilMiner(OIL_MINER),
                HeatLayouts.mantle(MANTLE),
                FuelDeburnLayout.layout(FUEL_DEBURN_TYPE));
    }

    @Override
    public Map<String, Supplier<MachineBehavior>> behaviors() {
        return BEHAVIORS;
    }

    private static MachineSpec sunHeater() {
        return heater(MachineSpec.builder(MachineCasing.builder(SUN_HEATER, "StainlessSteel")
                        .machineType(SUN_HEATER).tier(3).build())
                .energy(EnergyInput.builder(EnergyType.HU, 640).anyPacket().faces(MachineFace.BOTTOM)
                        .capacity(SunHeater.capacity(1)).build()), SunHeater.PER_LAYER * 16);
    }

    private static MachineSpec heater(MachineSpec.Builder builder, long maximum) {
        return builder.energyOutput(EnergyOutput.builder(EnergyType.HU, maximum, 1).faces(MachineFace.TOP).build())
                .fluid(80000, 26, 8, MachineSpec.SlotRole.INPUT)
                .fluid(80000, 48, 8, MachineSpec.SlotRole.OUTPUT)
                .recipeMaps(RecipeMaps.FLUID_HEATING)
                .toggle("gt6ktfruaddon.heater.hot_liquid", GuiGrid.TOGGLE_X, 8, false)
                .gui(Ktfru.PLACEHOLDER_GUI)
                .build();
    }

    /** The mirror generates sunlight directly at the linked tower. */
    private static MachineSpec sunMirror(String id, String material) {
        return MachineSpec.builder(MachineCasing.builder(id, material)
                        .machineType(id).tier(3).build())
                .energy(EnergyInput.builder(EnergyType.HU, 1).faces().capacity(1).build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .build();
    }

    /**
     * RU leaves the top. The back is the required input: bottom, front and both sides
     * are structure cells. Capacity holds the largest positive sine result, 224.
     */
    private static MachineSpec tidal() {
        return MachineSpec.builder(MachineCasing.builder(TIDAL, "StainlessSteel")
                        .machineType(TIDAL).tier(3).build())
                .energy(EnergyInput.builder(EnergyType.RU, 1).faces(MachineFace.BACK)
                        .capacity(TidalGenerator.MAX_RATE).build())
                .energyOutput(EnergyOutput.builder(EnergyType.RU, TidalGenerator.MAX_RATE, 1)
                        .faces(MachineFace.TOP).build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .build();
    }

    /** KU 128 on the open bottom. The source window is 16 to 1024; this input accepts 64 to 256. */
    private static MachineSpec oilMiner() {
        return MachineSpec.builder(MachineCasing.builder(OIL_MINER, "StainlessSteel")
                        .machineType(OIL_MINER).tier(3).build())
                .energy(EnergyInput.builder(EnergyType.KU, 128).faces(MachineFace.BOTTOM).capacity(1024).build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .progress(70, 8)
                .fluid(32000, 26, 8, MachineSpec.SlotRole.INPUT)
                .fluid(32000, 44, 8, MachineSpec.SlotRole.OUTPUT)
                .build();
    }

    private static MachineSpec mantle() {
        return heater(MachineSpec.builder(MachineCasing.builder(MANTLE, "Tungsten")
                        .machineType(MANTLE).tier(5).build())
                .energy(EnergyInput.builder(EnergyType.HU, 1).faces().capacity(MantleHeater.HEAT_CAPACITY).build())
                .auxiliaryEnergy(EnergyInput.builder(EnergyType.RU, 1).anyPacket()
                        .faces(MachineFace.all()).capacity(1_000_000_000L).build()), MantleHeater.MAX_RATE);
    }

    /**
     * EU window in the source is 32 to 2048. Nominal 512 accepts 256 to 1024.
     * HU is the second input and can be any packet. Tanks cover the five source rows:
     * at most three fluids in and one recycled-fuel out. The map still says 6 and 6.
     */
    private static MachineSpec fuelDeburn() {
        return MachineSpec.builder(MachineCasing.builder(FUEL_DEBURN_TYPE, "Tungsten")
                        .machineType(FUEL_DEBURN_TYPE).tier(5).build())
                .energy(EnergyInput.builder(EnergyType.EU, 512).faces(MachineFace.BOTTOM).capacity(8192).build())
                .auxiliaryEnergy(EnergyInput.builder(EnergyType.HU, 1).anyPacket()
                        .faces(MachineFace.TOP).capacity(1_000_000_000L).build())
                .gui(Ktfru.PLACEHOLDER_GUI)
                .progress(126, 8)
                .item(GuiGrid.INPUT_X, GuiGrid.TOP, FuelDeburner.SLOTS.itemRole(0))
                .fluid(64000, 48, 8, FuelDeburner.SLOTS.fluidRole(0))
                .fluid(64000, 66, 8, FuelDeburner.SLOTS.fluidRole(1))
                .fluid(64000, 84, 8, FuelDeburner.SLOTS.fluidRole(2))
                .fluid(16000, 102, 8, FuelDeburner.SLOTS.fluidRole(3))
                .recipeMaps(RecipeMaps.FUEL_DEBURN)
                .build();
    }

}
