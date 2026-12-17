package com.lombinaxmasson.gt6ktfruaddon.core;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * GT6CE registry naming conventions, not public SDK lookup contracts.
 * Layout parts use their declared names; display fluid items live in the fluid's own namespace,
 * with fluid_item_ plus the fluid path. Builder tools contain builder_wand; source blocks use
 * fluid_spring_ plus the fluid path.
 * Keep these compatibility assumptions here until the SDK provides dedicated lookups.
 */
public final class Gt6ce {
    public static final String NAMESPACE = "gt6ce";
    private static final String SPRING = "fluid_spring_";

    private Gt6ce() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(NAMESPACE, path);
    }

    public static boolean owns(ResourceLocation id) {
        return id != null && NAMESPACE.equals(id.getNamespace());
    }

    public static ResourceLocation fluidItem(ResourceLocation fluid) {
        String namespace = "minecraft".equals(fluid.getNamespace()) ? NAMESPACE : fluid.getNamespace();
        return ResourceLocation.fromNamespaceAndPath(namespace, "fluid_item_" + fluid.getPath());
    }

    /** Molecular scanner save format in GT6CE 1.0.10. Do not interpret arbitrary USB data as a scan. */
    public static String scanMaterial(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !id("usb3_stick").equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) return "";
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.getByte("gt.usb.tier") == 3
                ? tag.getCompound("gt.usb.data").getString("gt.replicator.data") : "";
    }

    public static void writeScan(ItemStack stick, String material) {
        CompoundTag scan = new CompoundTag();
        scan.putString("gt.replicator.data", material);
        CustomData.update(DataComponents.CUSTOM_DATA, stick, tag -> {
            tag.putByte("gt.usb.tier", (byte) 3);
            tag.put("gt.usb.data", scan);
        });
    }

    public static boolean builderWand(ResourceLocation id) {
        return owns(id) && id.getPath().contains("builder_wand");
    }

    public static String springPath(ResourceLocation id) {
        return owns(id) && id.getPath().startsWith(SPRING) ? id.getPath() : "";
    }

    public static String springFluid(String path) {
        if (!path.startsWith(SPRING)) throw new IllegalArgumentException("not a fluid spring: " + path);
        return path.substring(SPRING.length());
    }
}
