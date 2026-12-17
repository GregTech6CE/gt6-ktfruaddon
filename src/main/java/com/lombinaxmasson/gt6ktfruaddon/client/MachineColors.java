package com.lombinaxmasson.gt6ktfruaddon.client;

import gregtech.api.addon.machine.AddonMachine;
import gregtech.api.material.GregTechMaterials;
import gregtech.api.material.Material;
import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.registry.Features;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/**
 * The casing layer uses tint index 0. GT only paints its own machines, so the
 * material color is resolved once per handler registration from the public catalog.
 */
@EventBusSubscriber(modid = Ktfru.MODID, value = Dist.CLIENT)
public final class MachineColors {
    private MachineColors() {}

    @SubscribeEvent
    public static void blocks(RegisterColorHandlersEvent.Block event) {
        paintAll((id, material) -> paint(event, id, material));
    }

    @SubscribeEvent
    public static void items(RegisterColorHandlersEvent.Item event) {
        paintAll((id, material) -> paint(event, id, material));
    }

    private static void paintAll(java.util.function.BiConsumer<String, String> paint) {
        for (AddonMachine machine : Features.get().machines())
            paint.accept(machine.casing().id(), machine.casing().material());
        Features.get().artisanTanks().forEach(paint);
        for (var drum : Features.get().gasTanks())
            paint.accept(drum.id(), drum.material());
    }

    private static void paint(RegisterColorHandlersEvent.Block event, String id, String material) {
        Block block = block(id);
        if (block == null) return;
        int tint = color(material);
        event.register((state, level, pos, index) -> tint, block);
    }

    private static void paint(RegisterColorHandlersEvent.Item event, String id, String material) {
        Block block = block(id);
        if (block == null) return;
        int tint = color(material);
        event.register((stack, index) -> tint, block);
    }

    private static Block block(String id) {
        ResourceLocation name = ResourceLocation.fromNamespaceAndPath(Ktfru.MODID, id);
        if (!BuiltInRegistries.BLOCK.containsKey(name)) return null;
        return BuiltInRegistries.BLOCK.get(name);
    }

    private static int color(String material) {
        return GregTechMaterials.find(material).map(Material::color).orElse(0xFFFFFF);
    }
}
