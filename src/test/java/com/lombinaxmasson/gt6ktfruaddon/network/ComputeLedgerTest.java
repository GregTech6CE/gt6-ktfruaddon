package com.lombinaxmasson.gt6ktfruaddon.network;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.lombinaxmasson.gt6ktfruaddon.network.ComputeLedger.Part;
import com.lombinaxmasson.gt6ktfruaddon.network.ComputeLedger.Source;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

class ComputeLedgerTest {
    private final BlockPos supply = BlockPos.ZERO;
    private final BlockPos center = supply.east(8);
    private final BlockPos user = supply.east(20);
    private final Map<BlockPos, Source> sources = new HashMap<>();
    private final ComputeLedger ledger = new ComputeLedger(sources::get);

    private static Part fixed(BlockPos pos, long capacity) {
        return new Part(pos, "Normal", capacity, -1, null, Map.of());
    }

    private void install(long capacity) {
        sources.put(supply, Source.build("Normal", 0, 0, "Normal", 0, true,
                List.of(fixed(supply.north(), capacity))));
    }

    @Test void hardwareUsesRuntimeValuesAndStackCounts() {
        assertNull(ComputeHardware.find("industry_control_computer"));
        assertEquals(60, ComputeHardware.find("computer_tf3386_s").provided());
        assertEquals(30_000, ComputeHardware.find("under_clocked_advanced_computer").provided());
        assertEquals(4_571_340, ComputeHardware.find("computer_gt3699_v4_e").times(2).provided());
        assertEquals(new ComputeHardware("Quantum", 500_000, 550_000),
                ComputeHardware.find("wireless_compute_node_quantum_t4"));
    }

    @Test void centerProvidesSumButPaysNormalOnlyForRentedShares() {
        install(67_108_864);
        var a = new Part(center.north(), "Quantum", 65_536, 1023, supply, Map.of());
        var b = new Part(center.south(), "Quantum", 262_144, 1023, supply, Map.of());
        Source combined = Source.build("Quantum", 0, 0, "Quantum", 0, false, List.of(a, b));
        assertNull(Source.build("Quantum", 0, 0, "Quantum", 0, false, List.of(a, fixed(user, 1))));
        assertEquals(327_680, combined.capacity());
        sources.put(center, combined);
        assertTrue(ledger.start(center, combined));
        assertEquals(0, ledger.used(supply));
        assertTrue(ledger.request(user, center, "Quantum", 65_536));
        assertEquals(67_108_864, ledger.used(supply));
        assertFalse(ledger.request(user, center, "Quantum", 65_537));
        assertEquals(65_536, ledger.used(center));
        assertTrue(ledger.request(user, center, "Quantum", 9));
        assertEquals(9 * 1024, ledger.used(supply));
        ledger.release(user);
        assertEquals(0, ledger.used(supply));
    }

    @Test void fixedFirstAndRoundingAreIndependentOfClientCount() {
        install(100);
        var partial = new Part(center.north(), "Normal", 100, .5f, supply, Map.of());
        sources.put(center, Source.build("Normal", 0, 0, "Normal", 0, true,
                List.of(partial, fixed(center.south(), 40))));
        assertTrue(ledger.request(user, center, "Normal", 41));
        assertEquals(2, ledger.used(supply));
        assertTrue(ledger.request(user.above(), center, "Normal", 1));
        assertEquals(3, ledger.used(supply));
        assertTrue(ledger.request(user, center, "Normal", 41));
        assertEquals(3, ledger.used(supply));
        assertFalse(ledger.request(user.east(513), center, "Normal", 1));
    }

    @Test void mismatchedControlPartsAndUnderpoweredArraysCannotConvert() {
        var controls = List.of(fixed(center.north(), 262_144));
        assertNull(Source.build("Normal", 2, 262_144, "Biology", 65_536, false, controls));
        assertNull(Source.build("Normal", 1, 262_145, "Biology", 65_536, false, controls));
        assertNull(Source.build("Quantum", 1, 1, "Spacetime", 2_000, false, controls));
        sources.put(center, Source.build("Normal", 1, 262_144, "Biology", 65_536, false, controls));
        assertTrue(ledger.request(user, center, "Biology", 65_536));
        assertFalse(ledger.request(user.above(), center, "Biology", 1));
        assertFalse(ledger.request(user, center, "Normal", 1));
    }

    @Test void cycleAndFailedReservationsLeaveNoHardwareLocked() {
        var a = new Part(center.north(), "Normal", 100, .5f, supply, Map.of());
        var b = new Part(supply.south(), "Normal", 100, .5f, center, Map.of());
        sources.put(center, Source.build("Normal", 0, 0, "Normal", 0, true, List.of(a)));
        sources.put(supply, Source.build("Normal", 0, 0, "Normal", 0, true, List.of(b)));
        assertFalse(ledger.request(user, center, "Normal", 1));
        assertFalse(ledger.active(a.pos()));
        assertFalse(ledger.active(b.pos()));
        assertEquals(0, ledger.used(center));
    }

    @Test void wirelessCardRentsOnceAndASecondStructureCannotClaimTheSamePart() {
        install(3_000);
        var card = new Part(center.above(), "Normal", 2_000, -1, supply, Map.of("Normal", 3_000L));
        Source local = Source.build("Normal", 1, 1_000, "Normal", 1_000, false, List.of(card));
        assertTrue(ledger.start(center, local));
        assertTrue(ledger.start(center, local));
        assertFalse(ledger.start(user, local));
        assertEquals(3_000, ledger.used(supply));
        ledger.release(center);
        assertFalse(ledger.active(card.pos()));
        assertTrue(ledger.start(user, local));
    }
}
