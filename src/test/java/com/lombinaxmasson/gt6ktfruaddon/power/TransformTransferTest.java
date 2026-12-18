package com.lombinaxmasson.gt6ktfruaddon.power;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import gregtech.api.multiblock.CellMatch;
import gregtech.api.machine.MachineFace;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineSpec;
import org.junit.jupiter.api.Test;

final class TransformTransferTest {
    @Test void transformerRequiresStrictReserveAndWholePacketRoom() {
        assertEquals(0, TransformBattery.packets(128, 32, 4, 128));
        assertEquals(4, TransformBattery.packets(129, 32, 4, 128));
        assertEquals(3, TransformBattery.packets(129, 32, 4, 127));
        assertEquals(0, TransformBattery.packets(129, 32, 4, 31));
        assertEquals(16, TransformBattery.packets(524289, 32768, 16, 524288));
    }

    @Test void transformerPartsReplaceOnlyBottomWallsAndRetainStandaloneRearInput() {
        var parts = new TransformerParts().machines();
        assertEquals(36, parts.size());
        for (var machine : parts) {
            var part = (MachineSpec) machine;
            assertEquals(java.util.List.of(MachineFace.BACK), part.energy().faces());
            assertEquals(part.output().maxSize() * part.output().maxAmount(), part.energy().capacity());
            assertEquals(part.energy().type(), part.output().type());
        }
        for (var layout : new Batteries().layouts()) {
            if (!layout.name().startsWith("transform_battery")) continue;
            var walls = layout.cells().stream().filter(c -> c.match() instanceof CellMatch.OneOf).toList();
            assertEquals(23, walls.size());
            for (var wall : walls) {
                assertTrue(wall.up() < 2);
                var options = ((CellMatch.OneOf) wall.match()).members();
                assertEquals(37, options.size());
                for (var machine : parts) assertTrue(options.contains(CellMatch.part(machine.casing().id())));
            }
        }
    }
}
