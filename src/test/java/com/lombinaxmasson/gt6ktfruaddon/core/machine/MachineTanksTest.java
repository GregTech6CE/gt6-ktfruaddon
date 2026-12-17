package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import gregtech.api.machine.MachineFace;
import gregtech.api.machine.MachineIo;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

class MachineTanksTest {
    @Test
    void oldRowsKeepLargeGasQuantitiesAndEmptySlots() {
        var old = new CompoundTag();
        old.putString("Fluid", "gt6ce:hydrogen");
        old.putInt("Amount", 1_024_000_000);
        var converted = MachineTanks.stackData(old);
        assertEquals("gt6ce:hydrogen", converted.getString("id"));
        assertEquals(1_024_000_000, converted.getInt("amount"));
        assertFalse(old.contains("id"));
        old.putInt("Amount", 0);
        assertTrue(MachineTanks.stackData(old).isEmpty());
        old.putInt("Amount", 10);
        old.putString("Fluid", "minecraft:empty");
        assertTrue(MachineTanks.stackData(old).isEmpty());
    }

    @Test
    void nativeRowsKeepComponentsForTheFluidStackCodec() {
        var data = new CompoundTag();
        data.putString("id", "minecraft:water");
        data.putInt("amount", 1000);
        var components = new CompoundTag();
        components.putString("minecraft:custom_name", "named");
        data.put("components", components);
        assertSame(data, MachineTanks.stackData(data));
    }

    @Test
    void omittedIoAllowsAllFacesWhileOmittedChannelsOnExplicitIoAreClosed() {
        var io = MachineIo.builder().fluidInputs(MachineFace.LEFT).fluidOutputs(MachineFace.TOP).build();
        assertTrue(MachineTanks.allowed(null, MachineFace.BOTTOM, true));
        assertTrue(MachineTanks.allowed(io, null, false));
        assertTrue(MachineTanks.allowed(io, MachineFace.LEFT, true));
        assertFalse(MachineTanks.allowed(io, MachineFace.LEFT, false));
        assertFalse(MachineTanks.allowed(io, MachineFace.TOP, true));
        assertTrue(MachineTanks.allowed(io, MachineFace.TOP, false));
        assertFalse(MachineTanks.allowed(MachineIo.builder().build(), MachineFace.FRONT, true));
    }
}
