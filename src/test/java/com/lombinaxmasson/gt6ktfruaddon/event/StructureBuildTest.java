package com.lombinaxmasson.gt6ktfruaddon.event;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import gregtech.api.multiblock.CellMatch;
import gregtech.api.multiblock.LayoutRepeat;
import gregtech.api.multiblock.StructureLayout;
import gregtech.api.multiblock.StructureRole;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;

class StructureBuildTest {
    @Test
    void adjacentAndSneakingClicksKeepAlternativesAndOnlyBuildRequiredLayers() {
        var choices = CellMatch.oneOf(CellMatch.part("tank_wall"), CellMatch.part("structure_glass"));
        var drill = CellMatch.part("mantle_drill_rod");
        var layout = StructureLayout.builder("wand")
                .cell(0, 1, 0, CellMatch.air(), StructureRole.AIR)
                .cell(1, 0, 1, choices, StructureRole.CASING)
                .repeat(LayoutRepeat.builder("drill", -2, 2, -1).step(-1)
                        .cell(0, 0, 2, drill, StructureRole.CASING).build())
                .build();
        var near = new StructureBuild.Target(new BlockPos(1, 0, -1), choices);
        assertEquals(List.of(near), StructureBuild.targets(layout, BlockPos.ZERO, Direction.WEST, false));
        assertEquals(List.of(near,
                        new StructureBuild.Target(new BlockPos(2, -2, 0), drill),
                        new StructureBuild.Target(new BlockPos(2, -3, 0), drill)),
                StructureBuild.targets(layout, BlockPos.ZERO, Direction.WEST, true));
    }
}
