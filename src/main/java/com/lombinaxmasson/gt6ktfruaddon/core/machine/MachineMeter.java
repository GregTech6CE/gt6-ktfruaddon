package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import java.util.LinkedHashMap;
import java.util.Map;

import gregtech.api.energy.EnergyType;

/** Accepted transfers from the last complete world tick. Signed packet size preserves polarity. */
public final class MachineMeter {
    public record Packet(boolean output, String type, long size) {}
    private long tick = Long.MIN_VALUE;
    private final Map<Packet, Long> current = new LinkedHashMap<>();
    private Map<Packet, Long> last = Map.of();

    private void advance(long now) {
        if (tick == now) return;
        last = now == tick + 1 ? Map.copyOf(current) : Map.of();
        current.clear();
        tick = now;
    }

    void record(long now, boolean output, EnergyType type, long size, long accepted) {
        if (accepted <= 0 || size == 0) return;
        advance(now);
        current.merge(new Packet(output, type.name(), size), accepted,
                (a, b) -> a > Long.MAX_VALUE - b ? Long.MAX_VALUE : a + b);
    }

    Map<Packet, Long> readings(long now) {
        advance(now);
        return last;
    }
}
