package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;

import gregtech.api.addon.platform.EnergyBlock;
import gregtech.api.energy.EnergyType;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;

final class PacketPullTest {
    private static EnergyBlock endpoint(String callback, Function<Object[], Long> action) {
        return (EnergyBlock) Proxy.newProxyInstance(EnergyBlock.class.getClassLoader(), new Class<?>[]{EnergyBlock.class},
                (self, method, args) -> {
                    assertEquals(callback, method.getName());
                    return action.apply(args);
                });
    }

    @Test void simulatedAllowanceCapsExtractionAndOnlyRealPacketsReachTheMeter() {
        var extracted = new AtomicLong();
        var meter = new MachineMeter();
        var source = endpoint("doEnergyExtraction", args -> {
            assertEquals(Direction.WEST, args[1]);
            assertEquals(128L, args[3]);
            assertEquals(true, args[4]);
            extracted.addAndGet(17);
            return 17L;
        });
        var sink = endpoint("doInject", args -> {
            assertEquals(Direction.EAST, args[1]);
            long accepted = Math.min(128, (long) args[3]);
            if ((boolean) args[4]) meter.record(10, false, (EnergyType) args[0], (long) args[2], accepted);
            return accepted;
        });
        MachineEnergy.pullPackets(source, sink, EnergyType.EU, Direction.EAST, 64, 700);
        assertEquals(17, extracted.get());
        assertEquals(17L, meter.readings(11).get(new MachineMeter.Packet(false, EnergyType.EU.name(), 64)));
    }

    @Test void rejectedPacketNeverDebitsSource() {
        var source = endpoint("doEnergyExtraction", args -> { throw new AssertionError("unexpected extraction"); });
        var sink = endpoint("doInject", args -> {
            assertEquals(false, args[4]);
            return 0L;
        });
        MachineEnergy.pullPackets(source, sink, EnergyType.RU, Direction.UP, 1, 128);
    }
}
