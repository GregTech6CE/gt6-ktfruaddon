package com.lombinaxmasson.gt6ktfruaddon.fusion;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineSpec.SlotRole;
import gregtech.api.energy.EnergyType;

class TokamakTest {
    @Test void sourceTiersExposeSeparateFuelAndProductRows() {
        var exp = TokamakTier.EXPERIMENTAL.machine();
        var t1 = TokamakTier.T1.machine();
        assertEquals(2, exp.items().size());
        assertEquals(4, exp.fluids().size());
        assertEquals(2_000, exp.fluids().getFirst().capacity());
        assertEquals(6, t1.items().size());
        assertEquals(12, t1.fluids().size());
        assertEquals(8_000, t1.fluids().getLast().capacity());
        assertEquals(SlotRole.INPUT, t1.fluids().get(5).role());
        assertEquals(SlotRole.OUTPUT, t1.fluids().get(6).role());
        assertEquals(EnergyType.LU, t1.auxiliary().type());
        assertEquals(EnergyType.EU, t1.output().type());
        assertEquals(1024, TokamakTier.EXPERIMENTAL.compute);
        assertEquals(8192, TokamakTier.T1.compute);
    }

    @Test void idlePlasmaLosesTheSmallerOfTwentyPercentAndOneHundred() {
        for (var tier : TokamakTier.values()) {
            assertEquals(80, tier.charge(100, 0));
            assertEquals(900, tier.charge(1000, 0));
            assertEquals(1_024, tier.charge(1000, 24));
            assertTrue(tier.charge(tier.maxCharge, 1) > tier.maxCharge);
            assertTrue(tier.charge(1, Long.MAX_VALUE) > tier.maxCharge);
        }
    }

    @Test void fieldRecoveryAndCollapseRespectEachTiersThreshold() {
        for (var tier : TokamakTier.values()) {
            assertEquals(tier.maxField, tier.field(tier.maxField - 1, true, true));
            assertEquals(-1, tier.field(0, false, true));
            assertEquals(0, tier.field(0, false, false));
            assertEquals(3, tier.field(-1, true, true));
        }
        assertFalse(TokamakTier.EXPERIMENTAL.unsafe(1024));
        assertTrue(TokamakTier.EXPERIMENTAL.unsafe(1025));
        assertTrue(TokamakTier.T1.unsafe(1));
    }

    @Test void plasmaProgressScalesWithChargeAndCapsAtOneBatch() {
        long startup = 1_048_576L;
        long total = 400 * startup;
        long work = 0;
        for (int i = 0; i < 800; i++) work = Tokamak.advanceWork(work, startup / 2, total);
        assertEquals(total, work);
        assertEquals(123, Tokamak.advanceWork(123, 0, total));
        assertEquals(total, Tokamak.advanceWork(total - 1, Long.MAX_VALUE, total));
    }

    @Test void outputCapacitorUsesTwentyTicksOfTheLargerRate() {
        assertEquals(2048, TokamakTier.EXPERIMENTAL.buffer(0, 2048));
        assertEquals(20 * 16_384, TokamakTier.EXPERIMENTAL.buffer(20 * 16_384, 16_384));
        assertEquals(20 * 32_768, TokamakTier.T1.buffer(20 * 32_768, 8192));
    }
}
