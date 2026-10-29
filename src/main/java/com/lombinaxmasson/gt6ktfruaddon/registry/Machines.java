package com.lombinaxmasson.gt6ktfruaddon.registry;

import java.util.List;
import java.util.Set;

import gregtech.api.addon.machine.AddonMachine;
import gregtech.api.addon.machine.AddonMachineContributor;
import gregtech.api.addon.machine.CompressedGasTankDeclaration;
import gregtech.api.addon.pipe.FluidPipeDeclaration;
import gregtech.api.addon.pipe.ItemPipeDeclaration;
import gregtech.api.addon.machine.LayoutPart;
import gregtech.api.addon.recipe.RecipeTable;
import gregtech.api.multiblock.StructureLayout;
import gregtech.api.addon.platform.BehaviorMachineContributor;
import gregtech.api.addon.platform.MachineBehavior;
import com.lombinaxmasson.gt6ktfruaddon.Ktfru;

/**
 * What GT6CE finds through ServiceLoader. Every list comes from the feature registry, which builds
 * each of them once, however many times GT6CE or the addon asks.
 */
public final class Machines implements AddonMachineContributor, BehaviorMachineContributor {
    @Override
    public String addonId() {
        return Ktfru.MODID;
    }

    @Override
    public List<RecipeTable> recipeTables() {
        return Features.get().recipeTables();
    }

    @Override
    public List<AddonMachine> addonMachines() {
        return Features.get().machines();
    }

    @Override
    public List<StructureLayout> structureLayouts() {
        return Features.get().layouts();
    }

    @Override
    public List<LayoutPart> layoutParts() {
        return Features.get().parts();
    }

    @Override
    public List<FluidPipeDeclaration> fluidPipes() {
        return Features.get().fluidPipes();
    }

    @Override
    public List<ItemPipeDeclaration> itemPipes() {
        return Features.get().itemPipes();
    }

    @Override
    public List<CompressedGasTankDeclaration> compressedGasTanks() {
        return Features.get().gasTanks();
    }

    @Override
    public Set<String> machineTypes() {
        return Features.get().machineTypes();
    }

    @Override
    public MachineBehavior create(String machineType) {
        return Features.get().createBehavior(machineType);
    }
}
