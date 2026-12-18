package com.lombinaxmasson.gt6ktfruaddon.heat;

import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

import gregtech.api.addon.platform.BehaviorState;
import gregtech.api.addon.recipe.CrucibleContent;
import gregtech.api.addon.recipe.CrucibleMold;
import gregtech.api.machine.BlockFace;
import gregtech.api.material.GTValues;
import gregtech.api.material.GregTechMaterials.StackComposition;
import gregtech.api.material.MaterialKey;
import gregtech.api.material.process.MaterialTarget;

/** Ordered material amounts in GT units. Temperatures remain in millikelvin between ticks. */
final class CrucibleCharge {
    static final long CAPACITY = 320L * GTValues.U;
    static final long BASE = 100;
    static final long MAX = 32_768_000;
    static final long AMBIENT = 293_000;
    private static final long KG_PER_ENERGY = 100;
    private static final long MASS = 3200;
    private static final long COOL = 200;

    private final Function<String, CrucibleMaterial> catalog;
    private final Map<String, Long> contents = new LinkedHashMap<>();
    private long temperature = AMBIENT;

    CrucibleCharge(Function<String, CrucibleMaterial> catalog) {
        this.catalog = catalog;
    }

    long temperature() { return temperature; }
    long amount(String material) { return contents.getOrDefault(material, 0L); }
    long total() { return total(contents); }

    private static long total(Map<String, Long> items) {
        long total = 0;
        for (long amount : items.values()) total += amount;
        return total;
    }

    void read(BehaviorState state) {
        contents.clear();
        temperature = Math.max(AMBIENT, state.getLong("temp"));
        int count = state.getInt("charge.count");
        long room = CAPACITY;
        for (int i = 0; i < count && room > 0; i++) {
            String name = state.getString("charge.material." + i);
            long amount = state.getLong("charge.amount." + i);
            if (name.isEmpty() || amount < 1 || amount > room) break;
            contents.merge(name, amount, Long::sum);
            room -= amount;
        }
    }

    void write(BehaviorState state) {
        state.setLong("temp", temperature);
        int oldCount = state.getInt("charge.count");
        int i = 0;
        for (var entry : contents.entrySet()) {
            state.setString("charge.material." + i, entry.getKey());
            state.setLong("charge.amount." + i, entry.getValue());
            i++;
        }
        state.setInt("charge.count", i);
        while (i < oldCount && !state.getString("charge.material." + i).isEmpty()) {
            state.setString("charge.material." + i, "");
            state.setLong("charge.amount." + i, 0);
            i++;
        }
    }

    /** The magnetic field fails even when the operator has switched the controller off. */
    boolean advance(long energy, boolean running) {
        if (energy < BASE && !contents.isEmpty()) {
            contents.clear();
            temperature = AMBIENT;
            return true;
        }
        long before = temperature;
        if (running && energy > BASE && temperature <= MAX) {
            long mass = MASS;
            for (var entry : contents.entrySet()) {
                var material = catalog.apply(entry.getKey());
                if (material != null) mass += (long) material.kilograms(entry.getValue());
            }
            temperature += Math.round((energy - BASE) * 1000D / (1 + mass * 1.66 / KG_PER_ENERGY));
        }
        temperature = Math.max(AMBIENT, temperature - COOL);
        if (temperature != before && !contents.isEmpty()) {
            var result = transform(contents, before, temperature);
            if (result != null) {
                contents.clear();
                contents.putAll(result);
            }
        }
        return false;
    }

    /** A swap is all-or-nothing, including mixed inputs and the temperature drop on loading. */
    boolean feed(StackComposition stack) {
        if (!stack.present()) return false;
        var incoming = new LinkedHashMap<String, Long>();
        int ores = CrucibleMaterial.oreCount(stack.prefix());
        boolean suitable = false;
        long room = CAPACITY - total();
        for (var unit : stack.units()) {
            var material = catalog.apply(unit.material());
            long units = unit.amount();
            if (material == null || units <= 0) return false;
            if (ores > 0) {
                long multiplier = (long) ores * material.oreMultiplier();
                if (material.crush().amount() > room / multiplier) return false;
                units = material.crush().amount() * multiplier;
                material = catalog.apply(material.crush().material().name());
                if (material == null || units <= 0) return false;
            }
            if (units > room) return false;
            room -= units;
            incoming.merge(material.name(), units, Long::sum);
            if (material.metal() && material.meltingMilli() < temperature) suitable = true;
            if (ores > 0) break;
        }
        if (!suitable) return false;
        var hull = catalog.apply("Titanium");
        if (hull == null) return false;
        double oldMass = weight(contents) + hull.kilograms(100 * GTValues.U);
        long allMass = (long) (oldMass + weight(incoming));
        // The upstream mixing calculation truncates both mass and the temperature difference.
        long deltaKelvin = (temperature - AMBIENT) / 1000;
        long mixed = allMass > 0 ? AMBIENT + 1000 * (deltaKelvin * (long) oldMass / allMass) : temperature;
        var existing = transform(contents, temperature, mixed);
        var added = transform(incoming, AMBIENT, mixed);
        if (existing == null || added == null || total(existing) + total(added) > CAPACITY) return false;
        added.forEach((name, amount) -> existing.merge(name, amount, Long::sum));
        temperature = mixed;
        contents.clear();
        contents.putAll(existing);
        return true;
    }

    private double weight(Map<String, Long> units) {
        double mass = 0;
        for (var entry : units.entrySet()) {
            var material = catalog.apply(entry.getKey());
            if (material != null) mass += material.kilograms(entry.getValue());
        }
        return mass;
    }

    /** Apply each declared transition once, in original charge order. No alloy synthesis. */
    private Map<String, Long> transform(Map<String, Long> input, long before, long after) {
        var output = new LinkedHashMap<String, Long>();
        long room = CAPACITY;
        for (var entry : input.entrySet()) {
            String name = entry.getKey();
            long amount = entry.getValue();
            var material = catalog.apply(name);
            if (material == null) return null;
            long point = material.meltingMilli();
            MaterialTarget target = null;
            if (before < point && after >= point) target = material.smelt();
            if (before >= point && after < point) target = material.solidify();
            if (target != null) {
                name = target.material().name();
                amount = scale(amount, target.amount());
                if (amount <= 0 || catalog.apply(name) == null) return null;
            }
            if (amount > room) return null;
            room -= amount;
            output.merge(name, amount, Long::sum);
        }
        return output;
    }

    /** A full 320 U charge times even a 1 U target exceeds the range of a long. */
    static long scale(long amount, long perUnit) {
        if (amount <= 0 || perUnit <= 0) return 0;
        if (perUnit == GTValues.U) return amount;
        var result = BigInteger.valueOf(amount).multiply(BigInteger.valueOf(perUnit))
                .divide(BigInteger.valueOf(GTValues.U));
        return result.compareTo(BigInteger.valueOf(CAPACITY)) > 0 ? 0 : result.longValue();
    }

    CrucibleContent molten() {
        for (var entry : contents.entrySet()) {
            var material = catalog.apply(entry.getKey());
            if (material != null && material.meltingMilli() < temperature)
                return new CrucibleContent(material.name(), entry.getValue(), temperature / 1000);
        }
        return CrucibleContent.EMPTY;
    }

    boolean pour(CrucibleMold mold, BlockFace side) {
        var content = molten();
        if (!content.present()) return false;
        var material = catalog.apply(content.material());
        // The source screen requests one ingot by default, allowing the final partial cast.
        long offer = Math.min(content.amount(), material.solidify().amount());
        if (offer <= 0) return false;
        long taken = Math.clamp(mold.fillMold(new MaterialKey(content.material()), offer,
                content.temperature(), side), 0, offer);
        if (taken == 0) return false;
        long left = content.amount() - taken;
        if (left > 0) contents.put(content.material(), left);
        else contents.remove(content.material());
        return true;
    }
}
