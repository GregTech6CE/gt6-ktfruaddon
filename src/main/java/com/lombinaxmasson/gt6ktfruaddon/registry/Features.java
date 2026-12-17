package com.lombinaxmasson.gt6ktfruaddon.registry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

import gregtech.api.addon.machine.AddonMachine;
import gregtech.api.addon.machine.CompressedGasTankDeclaration;
import gregtech.api.addon.pipe.FluidPipeDeclaration;
import gregtech.api.addon.pipe.ItemPipeDeclaration;
import gregtech.api.addon.machine.LayoutPart;
import gregtech.api.addon.recipe.RecipeTable;
import gregtech.api.multiblock.StructureLayout;
import gregtech.api.addon.platform.MachineBehavior;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Feature;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineSpec;
import com.lombinaxmasson.gt6ktfruaddon.fusion.FusionMachines;
import com.lombinaxmasson.gt6ktfruaddon.gas.GasMachines;
import com.lombinaxmasson.gt6ktfruaddon.heat.CrucibleMachines;
import com.lombinaxmasson.gt6ktfruaddon.heat.HeatMachines;
import com.lombinaxmasson.gt6ktfruaddon.kinetic.KineticMachines;
import com.lombinaxmasson.gt6ktfruaddon.network.ComputeMachines;
import com.lombinaxmasson.gt6ktfruaddon.network.WirelessMachines;
import com.lombinaxmasson.gt6ktfruaddon.power.Batteries;
import com.lombinaxmasson.gt6ktfruaddon.power.FuelGenerators;
import com.lombinaxmasson.gt6ktfruaddon.power.GasBatteries;
import com.lombinaxmasson.gt6ktfruaddon.power.TransformerParts;
import com.lombinaxmasson.gt6ktfruaddon.power.Turbines;
import com.lombinaxmasson.gt6ktfruaddon.processing.CatalyticMachines;
import com.lombinaxmasson.gt6ktfruaddon.processing.DistillationMachines;
import com.lombinaxmasson.gt6ktfruaddon.processing.OreProcessing;
import com.lombinaxmasson.gt6ktfruaddon.processing.DustSilo;
import com.lombinaxmasson.gt6ktfruaddon.processing.SingleBlockMachines;
import com.lombinaxmasson.gt6ktfruaddon.quantum.QuantumMachines;
import com.lombinaxmasson.gt6ktfruaddon.research.AiCenters;
import com.lombinaxmasson.gt6ktfruaddon.research.MicrogravityMachines;
import com.lombinaxmasson.gt6ktfruaddon.research.ResearchMachines;
import com.lombinaxmasson.gt6ktfruaddon.semiconductor.SemiconductorMachines;

/**
 * Every feature of the addon, and the lists GT6CE asks for, each built once.
 *
 * <p>The order of the features is the order of every list. GT6CE numbers the structure parts by
 * their position in {@link #parts()}, so a new feature goes at the end and no feature is moved.
 */
public final class Features {
    private static Features instance;

    private final List<Feature> features;
    private List<RecipeTable> recipeTables;
    private List<AddonMachine> machines;
    private List<AddonMachine> boundMachines;
    private Map<MachineSpec, StructureLayout> localMachines;
    private List<StructureLayout> layouts;
    private List<LayoutPart> parts;
    private List<CompressedGasTankDeclaration> gasTanks;
    private List<FluidPipeDeclaration> fluidPipes;
    private List<ItemPipeDeclaration> itemPipes;
    private List<String> derivedBlockIds;
    private Map<String, Supplier<MachineBehavior>> behaviors;

    public Features(List<Feature> features) {
        this.features = List.copyOf(features);
    }

    /** The features of this addon. */
    public static synchronized Features get() {
        if (instance == null) {
            instance = new Features(List.of(
                    new SingleBlockMachines(),
                    new DistillationMachines(),
                    new OreProcessing(),
                    new GasMachines(),
                    new KineticMachines(),
                    new GasBatteries(),
                    new TransformerParts(),
                    new SemiconductorMachines(),
                    new FuelGenerators(),
                    new HeatMachines(),
                    new Turbines(),
                    new Batteries(),
                    new ResearchMachines(),
                    new ComputeMachines(),
                    new WirelessMachines(),
                    new FusionMachines(),
                    new CatalyticMachines(),
                    new QuantumMachines(),
                    new MicrogravityMachines(),
                    new AiCenters(),
                    new CrucibleMachines(),
                    new GeneratedStructures(),
                    new DustSilo()));
        }
        return instance;
    }

    /** The features, in the order of the registry. */
    public List<Feature> features() {
        return features;
    }

    public synchronized List<RecipeTable> recipeTables() {
        if (recipeTables == null) recipeTables = merged(Feature::recipeTables);
        return recipeTables;
    }

    public synchronized List<AddonMachine> machines() {
        if (machines == null) machines = merged(Feature::machines);
        return machines;
    }

    /** GT6CE only accepts its own recipe and fuel controllers. */
    public synchronized List<AddonMachine> boundMachines() {
        bindLayouts();
        return boundMachines;
    }

    /** Local machines in registration order. Single blocks have a null layout. */
    public synchronized Map<MachineSpec, StructureLayout> localMachines() {
        bindLayouts();
        return localMachines;
    }

    private void bindLayouts() {
        if (boundMachines != null) return;
        Map<String, StructureLayout> byType = new LinkedHashMap<>();
        for (StructureLayout layout : layouts()) byType.put(layout.name(), layout);
        List<AddonMachine> bound = new ArrayList<>();
        Map<MachineSpec, StructureLayout> local = new LinkedHashMap<>();
        for (AddonMachine machine : machines()) {
            StructureLayout layout = byType.get(machine.casing().machineType());
            if (machine instanceof MachineSpec spec) local.put(spec, layout);
            else bound.add(layout == null ? machine : machine.withStructure(layout));
        }
        localMachines = Collections.unmodifiableMap(local);
        boundMachines = List.copyOf(bound);
    }

    public synchronized List<StructureLayout> layouts() {
        if (layouts == null) layouts = merged(Feature::layouts);
        return layouts;
    }

    public synchronized List<LayoutPart> parts() {
        if (parts == null) parts = merged(Feature::parts);
        return parts;
    }

    public Map<String, String> artisanTanks() { return CrucibleMachines.ARTISAN; }

    public synchronized List<CompressedGasTankDeclaration> gasTanks() {
        if (gasTanks == null) gasTanks = merged(Feature::gasTanks);
        return gasTanks;
    }

    public synchronized List<FluidPipeDeclaration> fluidPipes() {
        if (fluidPipes == null) fluidPipes = merged(Feature::fluidPipes);
        return fluidPipes;
    }

    public synchronized List<ItemPipeDeclaration> itemPipes() {
        if (itemPipes == null) itemPipes = merged(Feature::itemPipes);
        return itemPipes;
    }

    /** Blocks that GT6CE builds from a declaration without the declaration naming them: the pipes. */
    public synchronized List<String> derivedBlockIds() {
        if (derivedBlockIds == null) derivedBlockIds = merged(Feature::derivedBlockIds);
        return derivedBlockIds;
    }

    /** The id of every block registered for this addon: machines, structure parts, drums and pipes. */
    public List<String> blockIds() {
        List<String> ids = new ArrayList<>();
        for (AddonMachine machine : machines()) ids.add(machine.casing().id());
        for (LayoutPart part : parts()) ids.add(part.name());
        for (CompressedGasTankDeclaration tank : gasTanks()) ids.add(tank.id());
        ids.addAll(derivedBlockIds());
        return List.copyOf(ids);
    }

    /** The machine types that have a behavior, from all features. */
    public Set<String> machineTypes() {
        return behaviors().keySet();
    }

    public MachineBehavior createBehavior(String machineType) {
        Supplier<MachineBehavior> behavior = behaviors().get(machineType);
        if (behavior == null) throw new IllegalArgumentException(machineType);
        return behavior.get();
    }

    private synchronized Map<String, Supplier<MachineBehavior>> behaviors() {
        if (behaviors == null) {
            Map<String, Supplier<MachineBehavior>> all = new LinkedHashMap<>();
            for (Feature feature : features) {
                for (Map.Entry<String, Supplier<MachineBehavior>> entry : feature.behaviors().entrySet()) {
                    if (all.putIfAbsent(entry.getKey(), entry.getValue()) != null) {
                        throw new IllegalStateException("Machine type '" + entry.getKey()
                                + "' has a behavior in two features, the second is " + feature.getClass().getSimpleName());
                    }
                }
            }
            behaviors = Collections.unmodifiableMap(all);
        }
        return behaviors;
    }

    private <T> List<T> merged(Function<Feature, List<T>> part) {
        List<T> all = new ArrayList<>();
        for (Feature feature : features) all.addAll(part.apply(feature));
        return List.copyOf(all);
    }
}
