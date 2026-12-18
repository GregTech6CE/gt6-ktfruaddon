package com.lombinaxmasson.gt6ktfruaddon.heat;

import com.lombinaxmasson.gt6ktfruaddon.core.Gt6ce;
import gregtech.api.material.DataKey;
import gregtech.api.material.GTValues;
import gregtech.api.material.GregTechMaterials;
import gregtech.api.material.Material;
import gregtech.api.material.process.MaterialProcessKey;
import gregtech.api.material.process.MaterialProcessKeys;
import gregtech.api.material.process.MaterialProcessRule;
import gregtech.api.material.process.MaterialTarget;
import gregtech.api.material.property.MaterialProperties;

/** Physical properties and per-unit transformations published by the material catalog. */
record CrucibleMaterial(String name, int meltingPoint, float density, boolean metal,
                        MaterialTarget smelt, MaterialTarget solidify, MaterialTarget crush, int oreMultiplier) {
    private static final DataKey METAL = new DataKey(Gt6ce.NAMESPACE, "metal");
    private static final DataKey ALLOY = new DataKey(Gt6ce.NAMESPACE, "alloy");
    private static final DataKey INVALID = new DataKey(Gt6ce.NAMESPACE, "invalid_material");

    static CrucibleMaterial resolve(String name) {
        var material = GregTechMaterials.find(name).orElse(null);
        if (material == null) return null;
        var smelt = target(material, MaterialProcessKeys.SMELTING);
        boolean valid = material.flags().contains(INVALID)
                ? GregTechMaterials.find(smelt.material()).map(CrucibleMaterial::metal).orElse(false)
                : metal(material);
        return new CrucibleMaterial(material.name(),
                material.property(MaterialProperties.MELTING_POINT).orElse(Integer.MAX_VALUE),
                material.property(MaterialProperties.DENSITY).orElse(0F), valid,
                smelt, target(material, MaterialProcessKeys.SOLIDIFYING), target(material, MaterialProcessKeys.CRUSHING),
                material.process(MaterialProcessKeys.ORE_PROCESSING).map(rule -> rule.value().oreMultiplier()).orElse(1));
    }

    private static boolean metal(Material material) {
        return material.flags().contains(METAL) || material.flags().contains(ALLOY);
    }

    private static MaterialTarget target(Material material, MaterialProcessKey<MaterialTarget> process) {
        return material.process(process).map(MaterialProcessRule::value)
                .orElseGet(() -> new MaterialTarget(material.key(), GTValues.U));
    }

    long meltingMilli() {
        return meltingPoint * 1000L;
    }

    double kilograms(long units) {
        return density * 111.111111D * units / GTValues.U;
    }

    static int oreCount(String prefix) {
        return switch (prefix) {
            case "oreRaw", "ore" -> 1;
            case "oreDense" -> 2;
            case "blockRaw" -> 9;
            case "crateGtRaw" -> 16;
            case "crateGt64Raw" -> 64;
            default -> 0;
        };
    }
}
