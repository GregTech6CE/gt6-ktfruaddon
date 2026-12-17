package com.lombinaxmasson.gt6ktfruaddon.registry;

import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineBlock;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineEntity;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineMenu;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineStructure;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Keep the block, item and per-machine block entity IDs used by existing worlds. */
public final class LocalMachines {
    private LocalMachines() {}

    public static void register(IEventBus bus) {
        var blocks = DeferredRegister.createBlocks(Ktfru.MODID);
        var items = DeferredRegister.createItems(Ktfru.MODID);
        var entities = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Ktfru.MODID);
        Features features = Features.get();
        features.localMachines().forEach((spec, layout) -> {
            String id = spec.casing().id();
            String type = spec.casing().machineType();
            var block = blocks.register(id, () -> new MachineBlock(spec, layout, () -> features.createBehavior(type)));
            items.register(id, () -> new BlockItem(block.get(), new Item.Properties().stacksTo(16)));
            var entity = entities.register(spec.blockEntityPath(), () -> {
                MachineBlock machine = block.get();
                return machine.bindType(BlockEntityType.Builder.of(machine::newBlockEntity, machine).build(null));
            });
            bus.addListener((RegisterCapabilitiesEvent event) -> {
                if (spec.energy().type().equals(gregtech.api.energy.EnergyType.RF))
                    event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, entity.get(), MachineEntity::forgeEnergy);
                if (!spec.items().isEmpty() || spec.hasBulkStorage())
                    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, entity.get(), MachineEntity::items);
                if (!spec.fluids().isEmpty())
                    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, entity.get(), MachineEntity::tanks);
            });
        });
        blocks.register(bus);
        items.register(bus);
        entities.register(bus);
        MachineMenu.register(bus);
        LocalDrums.register(bus);
        bus.addListener(EventPriority.HIGH, (RegisterCapabilitiesEvent event) ->
                MachineStructure.registerPorts(event, features.layouts()));
    }
}
