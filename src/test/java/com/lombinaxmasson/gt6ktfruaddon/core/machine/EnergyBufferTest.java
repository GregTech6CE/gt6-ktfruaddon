package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import static org.junit.jupiter.api.Assertions.*;

import gregtech.api.energy.EnergyInput;
import gregtech.api.energy.EnergyType;
import org.junit.jupiter.api.Test;

class EnergyBufferTest {
    @Test
    void signedPacketsAndTheLastPartialSpaceAreAccountedOnce() {
        var tank = new EnergyBuffer(EnergyInput.builder(EnergyType.RU, 32).range(16, 64).capacity(100).build());
        assertEquals(0, tank.receive(EnergyType.RU, 65, 1, true));
        assertEquals(0, tank.receive(EnergyType.RU, 15, 1, true));
        assertEquals(0, tank.receive(EnergyType.KU, 32, 1, true));
        assertEquals(4, tank.receive(EnergyType.RU, -32, 8, false));
        assertEquals(0, tank.stored());
        assertEquals(4, tank.receive(EnergyType.RU, -32, 8, true));
        assertEquals(100, tank.stored());
        assertEquals(0, tank.demand(16));
        assertFalse(tank.spend(101));
        assertTrue(tank.spend(40));
        tank.finishTick();
        assertEquals(60, tank.stored());
    }

    @Test
    void firstExecutedPacketLocksTypeAcrossReload() {
        var input = EnergyInput.builder(EnergyType.EU, 64).anyType().capacity(400).build();
        var tank = new EnergyBuffer(input);
        assertEquals(1, tank.receive(EnergyType.KU, 64, 1, false));
        assertEquals(EnergyType.ANY, tank.type());
        assertEquals(0, tank.receive(EnergyType.RF, 64, 1, true));
        assertEquals(1, tank.receive(EnergyType.QU, 64, 1, true));
        var copy = new EnergyBuffer(input);
        copy.restore(tank.stored(), tank.type().name());
        assertEquals(0, copy.receive(EnergyType.KU, 64, 1, true));
        assertEquals(64, copy.stored());
        assertEquals(EnergyType.QU, copy.type());
    }

    @Test
    void zeroCapacityDrainsAndResizedStorageClampsAtTickEnd() {
        var tank = new EnergyBuffer(EnergyInput.builder(EnergyType.KU, 32).build());
        assertEquals(64, tank.add(100));
        tank.finishTick();
        assertEquals(0, tank.stored());
        tank.resize(150);
        tank.add(145);
        tank.resize(50);
        assertEquals(145, tank.stored());
        tank.finishTick();
        assertEquals(50, tank.stored());
    }

    @Test
    void maximumPacketCannotOverflowOrCreateSpace() {
        var tank = new EnergyBuffer(EnergyInput.builder(EnergyType.HU, 1).anyPacket().capacity(Long.MAX_VALUE).build());
        assertEquals(0, tank.demand(Long.MIN_VALUE));
        assertEquals(0, tank.demand(0));
        assertEquals(2, tank.receive(EnergyType.HU, Long.MAX_VALUE - 1, Long.MAX_VALUE, true));
        assertEquals(Long.MAX_VALUE, tank.stored());
        assertThrows(IllegalArgumentException.class, () -> tank.spend(-1));
        assertThrows(IllegalArgumentException.class, () -> tank.resize(-1));
    }
}
