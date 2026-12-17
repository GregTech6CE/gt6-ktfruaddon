package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import java.util.List;

import gregtech.api.energy.EnergyInput;
import gregtech.api.energy.EnergyType;

/** A packet may fill the last partial space. No multiplication is done before checking room. */
final class EnergyBuffer {
    static final List<EnergyType> DYNAMIC_TYPES = List.of(EnergyType.EU, EnergyType.RU, EnergyType.KU,
            EnergyType.HU, EnergyType.CU, EnergyType.LU, EnergyType.MU, EnergyType.NU, EnergyType.QU,
            EnergyType.TU, EnergyType.AU);
    final EnergyInput input;
    private EnergyType locked;
    private long capacity;
    private long stored;

    EnergyBuffer(EnergyInput input) {
        this.input = input;
        capacity = input.capacity();
    }

    long stored() { return stored; }
    long capacity() { return capacity; }
    long limit() { return capacity > 0 ? capacity : maximum(); }
    EnergyType type() { return locked == null ? input.type() : locked; }

    boolean accepts(EnergyType type) {
        return type != null && (type().wildcard() ? DYNAMIC_TYPES.contains(type) : type().equals(type));
    }

    long minimum() {
        if (input.anyPacket()) return 1;
        return input.rangeSpecified() ? input.rangeMin() : Math.max(1, input.perTick() / 2);
    }

    long maximum() {
        if (input.anyPacket()) return Long.MAX_VALUE;
        if (input.rangeSpecified()) return input.rangeMax();
        return input.perTick() > Long.MAX_VALUE / 2 ? Long.MAX_VALUE : input.perTick() * 2;
    }

    long demand(long size) {
        long units = Math.abs(size);
        if (units <= 0 || units > maximum() || stored >= limit()) return 0;
        if (units < minimum() && (input.rangeSpecified() || !input.overload())) return 0;
        return Math.ceilDiv(limit() - stored, units);
    }

    long receive(EnergyType type, long size, long packets, boolean execute) {
        if (!accepts(type) || packets <= 0) return 0;
        long taken = Math.min(packets, demand(size));
        if (execute && taken > 0) {
            long units = Math.abs(size);
            if (input.dynamic()) locked = type;
            stored = taken > (limit() - stored) / units ? limit() : stored + units * taken;
        }
        return taken;
    }

    void resize(long capacity) {
        if (capacity < 0) throw new IllegalArgumentException("negative capacity");
        this.capacity = capacity;
    }

    long add(long units) {
        if (units < 0) throw new IllegalArgumentException("negative energy");
        long accepted = Math.min(Math.max(0, limit() - stored), units);
        stored += accepted;
        return accepted;
    }

    boolean spend(long units) {
        if (units < 0) throw new IllegalArgumentException("negative energy");
        if (units > stored) return false;
        stored -= units;
        return true;
    }

    void finishTick() {
        stored = capacity == 0 ? 0 : Math.min(stored, capacity);
    }

    void restore(long amount, String type) {
        stored = Math.clamp(amount, 0, limit());
        locked = input.dynamic() ? DYNAMIC_TYPES.stream().filter(t -> t.name().equalsIgnoreCase(type))
                .findFirst().orElse(null) : null;
    }
}
