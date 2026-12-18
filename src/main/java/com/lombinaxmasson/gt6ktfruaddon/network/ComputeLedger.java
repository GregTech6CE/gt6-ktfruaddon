package com.lombinaxmasson.gt6ktfruaddon.network;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import net.minecraft.core.BlockPos;

/** A tick's reservations. Stage the entire demand graph before making any node active. */
final class ComputeLedger {
    record Part(BlockPos pos, String unit, long capacity, float loss, BlockPos upstream, Map<String, Long> rent) {
        boolean partial() { return loss >= 0; }

        long requested(long share) {
            if (share <= 0 || !partial()) return 0;
            double extra = Math.ceil(share * (double) loss);
            return extra >= Long.MAX_VALUE - share ? Long.MAX_VALUE : share + (long) extra;
        }
    }

    /** A positive fixed cost is charged once per array, regardless of the number of its users. */
    record Source(String unit, long capacity, long fixedCost, List<Part> parts, boolean limited) {
        static Source build(String input, int count, long required, String output, long provided,
                            boolean wireless, List<Part> parts) {
            if (count > 0 && count != parts.size()) return null;
            if (!wireless && parts.stream().anyMatch(p -> !input.equals(p.unit))) return null;
            var matching = parts.stream().filter(p -> input.equals(p.unit)).toList();
            long total = matching.stream().mapToLong(Part::capacity).sum();
            if (total <= 0 || total < required) return null;
            return new Source(output, required > 0 ? provided : total, required, matching, wireless);
        }
    }

    private record Demand(BlockPos controller, String unit, long amount, Source local) {}
    private final Map<BlockPos, Demand> requests = new LinkedHashMap<>();
    private final Function<BlockPos, Source> lookup;
    private Plan current = new Plan();

    ComputeLedger(Function<BlockPos, Source> lookup) { this.lookup = lookup; }

    boolean request(BlockPos user, BlockPos controller, String unit, long amount) {
        if (controller == null || amount <= 0 || controller.equals(user)) return false;
        return replace(user, new Demand(controller, unit, amount, null));
    }

    boolean start(BlockPos host, Source local) {
        return local != null && replace(host, new Demand(host, local.unit, 0, local));
    }

    void release(BlockPos user) {
        if (requests.remove(user) != null) {
            Plan result = plan();
            if (result != null) current = result;
        }
    }

    long available(BlockPos controller, String unit) {
        if (controller == null) return 0;
        Source supply = lookup.apply(controller);
        if (supply == null || !supply.unit.equals(unit)) return 0;
        return Math.max(0, supply.capacity - used(controller));
    }

    boolean active(BlockPos pos) { return current.owners.containsKey(pos); }
    long used(BlockPos controller) { return current.totals.getOrDefault(controller, 0L); }

    private boolean replace(BlockPos user, Demand demand) {
        Demand previous = requests.put(user, demand);
        Plan next = plan();
        if (next == null) {
            if (previous == null) requests.remove(user);
            else requests.put(user, previous);
            return false;
        }
        current = next;
        return true;
    }

    private Plan plan() {
        var result = new Plan();
        for (var entry : requests.entrySet()) {
            Demand d = entry.getValue();
            Source supply = d.local == null ? lookup.apply(d.controller) : d.local;
            if (!result.charge(entry.getKey(), d.controller, supply, d.unit, d.amount)) return null;
        }
        return result;
    }

    private final class Plan {
        private final Map<BlockPos, Long> totals = new HashMap<>();
        private final Map<BlockPos, BlockPos> owners = new HashMap<>();
        private final Set<BlockPos> path = new HashSet<>();

        private boolean charge(BlockPos user, BlockPos id, Source supply, String unit, long delta) {
            if (supply == null || !supply.unit.equals(unit)
                    || supply.limited && !ComputeNetwork.reachable(id, user) || !path.add(id)) return false;
            try {
                boolean first = !totals.containsKey(id);
                long before = totals.getOrDefault(id, 0L);
                if (delta > supply.capacity - before) return false;
                totals.put(id, before + delta);
                if (supply.fixedCost > 0 && !first) return true;
                long prior = supply.fixedCost > 0 ? 0 : before;
                long required = supply.fixedCost > 0 ? supply.fixedCost : before + delta;
                // Fixed hardware is started first. Partial wireless parts pay the rounded
                // overhead on the total held by each part, never once per downstream user.
                for (int pass = 0; pass < 2; pass++) {
                    for (Part part : supply.parts) {
                        if (part.partial() != (pass == 1)) continue;
                        BlockPos owner = owners.putIfAbsent(part.pos, id);
                        if (owner != null && !owner.equals(id)) return false;
                        long oldShare = Math.min(prior, part.capacity);
                        long share = Math.min(required, part.capacity);
                        prior -= oldShare;
                        required -= share;
                        if (part.partial()) {
                            long extra = part.requested(share) - part.requested(oldShare);
                            // WirelessQuantumComputePart rents Normal, just like its Normal counterpart.
                            if (extra > 0 && !rent(part, "Normal", extra)) return false;
                        } else if (first) {
                            for (var rent : part.rent.entrySet())
                                if (!rent(part, rent.getKey(), rent.getValue())) return false;
                        }
                    }
                }
                return required == 0;
            } finally {
                path.remove(id);
            }
        }

        private boolean rent(Part part, String unit, long amount) {
            return part.upstream != null
                    && charge(part.pos, part.upstream, lookup.apply(part.upstream), unit, amount);
        }
    }
}
