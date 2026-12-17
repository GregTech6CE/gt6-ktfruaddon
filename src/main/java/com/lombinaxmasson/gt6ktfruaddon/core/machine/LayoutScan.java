package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import gregtech.api.addon.platform.StructureProblem;
import gregtech.api.multiblock.CellMatch;
import gregtech.api.multiblock.LayoutCell;
import gregtech.api.multiblock.LayoutRepeat;
import gregtech.api.multiblock.StructureConstraint;
import gregtech.api.multiblock.StructureLayout;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/** Resolve a layout without mutating the world. Only whole repeat copies enter the result. */
final class LayoutScan {
    interface Probe {
        /** Return null for an unloaded position. */
        Found read(BlockPos pos, LayoutCell cell);
    }

    record Found(ResourceLocation block, CellMatch choice, StructureProblem problem) {}
    record Accepted(BlockPos pos, LayoutCell cell, Found found) {}

    private final BlockPos origin;
    private final Direction front;
    private final Probe probe;
    private final Set<BlockPos> occupied = new HashSet<>();
    final List<Accepted> accepted = new ArrayList<>();
    final Map<String, Integer> counts = new HashMap<>();
    final List<StructureProblem> problems = new ArrayList<>();

    LayoutScan(StructureLayout layout, BlockPos origin, Direction front, Probe probe) {
        this.origin = origin;
        this.front = front;
        this.probe = probe;
        occupied.add(origin);
        for (var cell : layout.cells()) {
            var problem = visit(cell, cell.up());
            if (problem != null) {
                problems.add(problem);
                return;
            }
        }
        for (var repeat : layout.repeats()) {
            scanGroup(repeat);
            if (!problems.isEmpty()) return;
        }
        for (var constraint : layout.constraints()) check(constraint);
    }

    private StructureProblem visit(LayoutCell cell, int up) {
        BlockPos pos = MachineStructure.position(origin, front, cell, up);
        if (occupied.contains(pos)) return new StructureProblem.Rejected(pos);
        var found = probe.read(pos, cell);
        if (found == null) return new StructureProblem.Unloaded(pos);
        if (found.problem() != null) return found.problem();
        if (found.choice() == null) {
            var expected = cell.match() instanceof CellMatch.OneOf one
                    ? one.members().stream().map(Object::toString).toList()
                    : List.of(cell.match().toString());
            return new StructureProblem.WrongBlock(pos, expected, found.block());
        }
        accepted.add(new Accepted(pos, cell, found));
        occupied.add(pos);
        return null;
    }

    private void scanGroup(LayoutRepeat group) {
        int limit = group.unbounded() ? LayoutRepeat.MAX_COPIES : group.max();
        for (int copy = 0; copy < limit; copy++) {
            int start = accepted.size();
            for (var cell : group.cells()) {
                var problem = visit(cell, group.absoluteUp(cell, copy));
                if (problem == null) continue;
                while (accepted.size() > start) occupied.remove(accepted.removeLast().pos());
                if (copy < group.min()) {
                    problems.add(problem);
                    problems.add(new StructureProblem.Layers(origin, group.key(), copy, group.min()));
                }
                counts.put(group.key(), copy);
                return;
            }
        }
        counts.put(group.key(), limit);
    }

    private void check(StructureConstraint rule) {
        Accepted first = null;
        int matches = 0;
        for (var entry : accepted) {
            if (!rule.selection().selects(entry.found().choice(), entry.cell().role())) continue;
            matches++;
            if (first == null) first = entry;
            else if (rule instanceof StructureConstraint.SameBlock
                    && !first.found().block().equals(entry.found().block())) {
                problems.add(new StructureProblem.DifferentBlocks(entry.pos(), rule.selection().toString(),
                        first.pos(), first.found().block(), entry.found().block()));
                return;
            }
        }
        if (rule instanceof StructureConstraint.Count count
                && (matches < count.min() || count.max() >= 0 && matches > count.max())) {
            problems.add(new StructureProblem.Count(origin, rule.selection().toString(), matches, count.min(), count.max()));
        }
    }
}
