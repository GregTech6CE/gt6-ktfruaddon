package com.lombinaxmasson.gt6ktfruaddon;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Proxy;
import com.lombinaxmasson.gt6ktfruaddon.power.TransformBattery;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.addon.platform.StructureAccess;
import gregtech.api.energy.EnergyType;
import org.junit.jupiter.api.Test;

final class PacketReceiverTest {
    private static MachineBehaviorContext placed(FakeMachine fake, boolean formed) {
        var loader = MachineBehaviorContext.class.getClassLoader();
        var structure = Proxy.newProxyInstance(loader, new Class<?>[]{StructureAccess.class}, (self, method, args) -> {
            assertEquals("formed", method.getName());
            return formed;
        });
        return (MachineBehaviorContext) Proxy.newProxyInstance(loader, new Class<?>[]{MachineBehaviorContext.class},
                (self, method, args) -> method.getName().equals("structure") ? structure : method.invoke(fake.context, args));
    }

    @Test void batteryCapsPacketsWithoutChargingDuringSimulation() {
        var battery = new TransformBattery("LU", 0.0002, 1024, true);
        var machine = new FakeMachine();
        var placed = placed(machine, true);
        machine.capacity = 367_001_600_000L;
        assertEquals(0, battery.receive(placed(machine, false), EnergyType.LU, 64, 8, true));
        assertEquals(0, battery.receive(placed, EnergyType.EU, 64, 8, true));
        assertEquals(1024, battery.receive(placed, EnergyType.LU, 64, Long.MAX_VALUE, false));
        assertEquals(0, machine.energy);
        assertEquals(1024, battery.receive(placed, EnergyType.LU, 64, Long.MAX_VALUE, true));
        assertEquals(65536, machine.energy);
        machine.energy = machine.capacity - 66;
        assertEquals(2, battery.receive(placed, EnergyType.LU, 64, 12, true));
        assertEquals(machine.capacity, machine.energy);
        assertEquals(0, battery.receive(placed, EnergyType.LU, 64, 12, true));
        machine.energy = 0;
        machine.capacity = 1;
        assertEquals(0, battery.receive(placed, EnergyType.LU, 64, 1, true));
        assertEquals(0, machine.energy);
    }
}
