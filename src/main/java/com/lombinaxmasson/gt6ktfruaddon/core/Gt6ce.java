package com.lombinaxmasson.gt6ktfruaddon.core;

import net.minecraft.resources.ResourceLocation;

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
