package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lombinaxmasson.gt6ktfruaddon.registry.Features;
import gregtech.api.addon.platform.StructureProblem;
import gregtech.api.multiblock.CellMatch;
import gregtech.api.multiblock.LayoutRepeat;
import gregtech.api.multiblock.StructureConstraint;
import gregtech.api.multiblock.StructureLayout;
import gregtech.api.multiblock.StructureRole;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.junit.jupiter.api.Test;

class MachineStructureTest {
    private static final BlockPos ORIGIN = new BlockPos(10, 8, 2);
    private static final CellMatch WALL = CellMatch.part("tank_wall");
    private static final CellMatch ROD = CellMatch.part("mantle_drill_rod");
    private static final LayoutScan.Found WALL_FOUND =
            new LayoutScan.Found(ResourceLocation.parse("gt6ce:tank_wall"), WALL, null);
    private static final LayoutScan.Found ROD_FOUND =
            new LayoutScan.Found(ResourceLocation.parse("gt6ktfruaddon:mantle_drill_rod"), ROD, null);

    @Test
    void horizontalFrameFollowsControllerAndMissingChunksCannotForm() {
        var layout = StructureLayout.builder("test").cell(2, 3, 4, WALL, StructureRole.CASING).build();
        var east = new LayoutScan(layout, ORIGIN, Direction.EAST, (pos, cell) -> WALL_FOUND);
        assertEquals(new BlockPos(6, 11, 4), east.accepted.getFirst().pos());
        var north = new LayoutScan(layout, ORIGIN, Direction.NORTH, (pos, cell) -> null);
        assertEquals(List.of(new StructureProblem.Unloaded(new BlockPos(12, 11, 6))), north.problems);
    }

    @Test
    void partialCopyDoesNotAddClaimsAndDownwardRepeatsHonorTheMinimum() {
        var layout = StructureLayout.builder("drill")
                .cell(0, 0, 2, WALL, StructureRole.CASING)
                .repeat(LayoutRepeat.builder("shaft", -1, 2, -1).step(-1)
                        .cell(0, 0, 2, ROD, StructureRole.CASING)
                        .cell(0, 1, 2, ROD, StructureRole.CASING).build())
                .build();
        var complete = new LayoutScan(layout, ORIGIN, Direction.SOUTH, (pos, cell) ->
                pos.getY() == 8 ? WALL_FOUND : pos.getY() > 2 ? ROD_FOUND : null);
        assertTrue(complete.problems.isEmpty());
        assertEquals(2, complete.counts.get("shaft"));
        assertEquals(List.of(8, 7, 6, 5, 4), complete.accepted.stream().map(a -> a.pos().getY()).toList());
        var incomplete = new LayoutScan(layout, ORIGIN, Direction.SOUTH, (pos, cell) ->
                pos.getY() == 8 ? WALL_FOUND : pos.getY() > 4 ? ROD_FOUND : null);
        assertEquals(1, incomplete.counts.get("shaft"));
        assertEquals(new StructureProblem.Layers(ORIGIN, "shaft", 1, 2), incomplete.problems.getLast());
    }

    @Test
    void alternativesSelectActualBlocksForCountsAndDiagnostics() {
        var choice = CellMatch.oneOf(WALL, ROD);
        var layout = StructureLayout.builder("either")
                .cell(1, 0, 0, choice, StructureRole.FLUID_INPUT)
                .cell(-1, 0, 0, choice, StructureRole.FLUID_OUTPUT)
                .require(StructureConstraint.exactly(WALL, 2))
                .require(StructureConstraint.sameBlock(choice)).build();
        var same = new LayoutScan(layout, ORIGIN, Direction.NORTH, (pos, cell) -> WALL_FOUND);
        assertTrue(same.problems.isEmpty());
        var split = new LayoutScan(layout, ORIGIN, Direction.NORTH,
                (pos, cell) -> cell.right() > 0 ? WALL_FOUND : ROD_FOUND);
        assertEquals(1, assertInstanceOf(StructureProblem.Count.class, split.problems.getFirst()).actual());
        assertInstanceOf(StructureProblem.DifferentBlocks.class, split.problems.getLast());
        var occupied = new StructureProblem.Occupied(ORIGIN.east(), ORIGIN.above());
        var conflict = new LayoutScan(layout, ORIGIN, Direction.NORTH, (pos, cell) ->
                new LayoutScan.Found(WALL_FOUND.block(), WALL, occupied));
        assertEquals(List.of(occupied), conflict.problems);
    }

    @Test
    void localLayoutsUseOnlyOrdinaryCasingsAndRoleBasedPorts() {
        var features = Features.get();
        Set<String> specialized = features.parts().stream()
                .filter(p -> p.functional() || p.energy() != null || p.energyInput() != null)
                .map(p -> p.name()).collect(Collectors.toSet());
        for (var layout : features.localMachines().values()) {
            if (layout == null) continue;
            var cells = Stream.concat(layout.cells().stream(), layout.repeats().stream().flatMap(g -> g.cells().stream()));
            cells.forEach(cell -> {
                assertTrue(cell.ports().rules().isEmpty(), layout.name());
                assertEquals(-1, cell.design(), layout.name());
                var choices = cell.match() instanceof CellMatch.OneOf one ? one.members() : List.of(cell.match());
                for (var choice : choices) {
                    if (choice instanceof CellMatch.Part part) {
                        assertFalse(specialized.contains(part.name()), layout.name() + " " + part.name());
                    }
                }
            });
        }
    }

    @Test
    void cachedFluidPortStopsWhenTheClaimIsLost() {
        AtomicBoolean live = new AtomicBoolean(true);
        IFluidHandler tank = new IFluidHandler() {
            @Override public int getTanks() { return 1; }
            @Override public int getTankCapacity(int i) { return 1000; }
            @Override public boolean isFluidValid(int i, FluidStack stack) { return true; }
            @Override public int fill(FluidStack stack, FluidAction action) { return 42; }
            @Override public FluidStack getFluidInTank(int i) { throw new AssertionError(); }
            @Override public FluidStack drain(int max, FluidAction action) { throw new AssertionError(); }
            @Override public FluidStack drain(FluidStack stack, FluidAction action) { throw new AssertionError(); }
        };
        var inlet = new MachinePort.Fluids(tank, true, false, live::get);
        var outlet = new MachinePort.Fluids(tank, false, true, live::get);
        assertEquals(42, inlet.fill(null, IFluidHandler.FluidAction.SIMULATE));
        assertEquals(0, outlet.fill(null, IFluidHandler.FluidAction.EXECUTE));
        live.set(false);
        assertEquals(0, inlet.getTanks());
        assertEquals(0, inlet.fill(null, IFluidHandler.FluidAction.EXECUTE));
    }
}
