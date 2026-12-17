package com.lombinaxmasson.gt6ktfruaddon.registry;

import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.GasDrum;
import com.lombinaxmasson.gt6ktfruaddon.heat.ArtisanTank;
import com.lombinaxmasson.gt6ktfruaddon.heat.CrucibleMachines;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Keep both registry paths stable so existing compressed drums reload in place. */
public final class LocalDrums {
    private LocalDrums() {}

    public static void register(IEventBus bus) {
        var blocks = DeferredRegister.createBlocks(Ktfru.MODID);
        var items = DeferredRegister.createItems(Ktfru.MODID);
        var entities = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Ktfru.MODID);
        for (var spec : Features.get().gasTanks()) {
            var block = blocks.register(spec.id(), () -> new GasDrum(spec));
            items.register(spec.id(), () -> new BlockItem(block.get(), new Item.Properties().stacksTo(16)));
            var type = entities.register("be_" + spec.id().replace('/', '_'), () -> block.get().createType());
            bus.addListener((RegisterCapabilitiesEvent event) -> event.registerBlockEntity(
                    Capabilities.FluidHandler.BLOCK, type.get(), (drum, side) -> drum.isRemoved() ? null : drum));
        }
        CrucibleMachines.ARTISAN.forEach((id, material) -> {
            var block = blocks.register(id, () -> new ArtisanTank(material));
            items.register(id, () -> new ArtisanTank.Portable(block.get()));
            var type = entities.register("be_" + id, () -> block.get().createType());
            bus.addListener((RegisterCapabilitiesEvent event) -> event.registerBlockEntity(
                    Capabilities.FluidHandler.BLOCK, type.get(), (tank, side) -> tank.handler()));
        });
        blocks.register(bus);
        items.register(bus);
        entities.register(bus);
    }
}
