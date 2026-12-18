package com.lombinaxmasson.gt6ktfruaddon.heat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import gregtech.api.multiblock.PortChannel;
import org.junit.jupiter.api.Test;

final class HeaterTransferTest {
    @Test void towerCapsOnlyTheLastRing() {
        for (int height : new int[]{1, 2, 14}) {
            var tower = HeatLayouts.sunHeater("sun_heater", height);
            assertEquals(25 * (height + 3) - 1, tower.cells().size());
            var outlets = tower.cells().stream().filter(c -> c.role().allows(PortChannel.ENERGY_OUTPUT)).toList();
            assertEquals(9, outlets.size());
            for (var cell : outlets) assertEquals(height + 1, cell.up());
            long capacity = SunHeater.capacity(height);
            assertEquals(128L * height, SunHeater.emitRate(capacity / 10, height));
            assertEquals(256L * height, SunHeater.emitRate(capacity / 5, height));
            assertEquals(256L * height, SunHeater.emitRate(capacity, height));
        }
        assertThrows(IllegalArgumentException.class, () -> HeatLayouts.sunHeater("sun_heater", 15));
    }

    @Test void mantleDrillAndFiveOutlets() {
        var layout = HeatLayouts.mantle("mantle_heater");
        assertEquals(5, layout.cells().stream().filter(c -> c.role().allows(PortChannel.ENERGY_OUTPUT)).count());
        assertEquals(0, MantleHeater.progress(0, 128));
        assertEquals(16, MantleHeater.progress(0, 384));
        assertEquals(32, MantleHeater.progress(MantleHeater.progress(0, 384), 384));
        assertEquals(25, MantleHeater.progress(0, 768));
        assertEquals(32767, MantleHeater.progress(32766, 384));
        assertEquals(32767, MantleHeater.progress(30000, Long.MAX_VALUE));
        assertEquals(0, MantleHeater.generated(16384, 0));
        assertEquals(110, MantleHeater.generated(17984, 0));
        assertEquals(0, MantleHeater.generated(32767, MantleHeater.HEAT_CAPACITY));
    }

    @Test void sunCurveFollowsTheSourceUntilNight() {
        assertEquals(160, SunMirror.generateRate(0));
        assertEquals(720, SunMirror.generateRate(6000));
        assertEquals(1280, SunMirror.generateRate(12000));
        assertEquals(0, SunMirror.generateRate(12001));
        assertEquals(160, SunMirror.generateRate(24000));
    }

    @Test void parallelIsBoundByHeatInputAndOutput() {
        assertEquals(0, Heater.parallel(40, 80, 5, 5));
        assertEquals(50, Heater.parallel(9216, 80, 8000, 50));
        assertEquals(1, Heater.parallel(9216, 80, 1, 50));
        assertEquals(0, Heater.parallel(9216, 80, 1, 0));
        assertEquals(115, Heater.parallel(9216, 80, 8000, 8000));
    }
}
