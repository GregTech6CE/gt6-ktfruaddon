package com.lombinaxmasson.gt6ktfruaddon.heat;

import static gregtech.api.material.GTValues.U;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineSpec;
import gregtech.api.addon.platform.BehaviorState;
import gregtech.api.machine.BlockFace;
import gregtech.api.material.GregTechMaterials.Component;
import gregtech.api.material.GregTechMaterials.StackComposition;
import gregtech.api.material.MaterialKey;
import gregtech.api.material.process.MaterialTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.Test;

final class CrucibleTransferTest {
    private static MaterialTarget target(String name, long amount) {
        return new MaterialTarget(new MaterialKey(name), amount);
    }

    private static CrucibleMaterial properties(String name) {
        var same = target(name, U);
        return switch (name) {
            case "Titanium" -> new CrucibleMaterial(name, 1941, 4.54F, true, same, same, same, 1);
            case "Iron" -> new CrucibleMaterial(name, 1811, 7.874F, true, same, same, same, 1);
            case "Stone" -> new CrucibleMaterial(name, 2300, 2F, false, same, same, same, 1);
            case "Raw" -> new CrucibleMaterial(name, 1000, 1F, false, same, same, target("Cold", U / 2), 3);
            case "Cold" -> new CrucibleMaterial(name, 1000, 1F, true, target("Hot", U / 2), same, same, 1);
            case "Hot" -> new CrucibleMaterial(name, 1000, 1F, true, same, target("Cold", 2 * U), same, 1);
            default -> null;
        };
    }

    private static CrucibleCharge charge(long temp) {
        var charge = new CrucibleCharge(CrucibleTransferTest::properties);
        var state = new Saved();
        state.setLong("temp", temp);
        charge.read(state);
        return charge;
    }

    private static StackComposition item(String name, long amount) {
        return new StackComposition("ingot", List.of(new Component(name, amount)));
    }

    @Test void realInputSlotAndNoFreeIron() {
        var spec = (MachineSpec) new CrucibleMachines().machines().getFirst();
        assertEquals(1, spec.items().size());
        assertEquals(1, spec.energy().rangeMin());
        assertEquals(1024, spec.energy().rangeMax());
        var charge = charge(293000);
        assertFalse(charge.feed(item("Iron", U)));
        for (int i = 0; i < 120; i++) charge.advance(1024, true);
        assertEquals(0, charge.total());
        assertFalse(charge.feed(StackComposition.EMPTY));
        assertFalse(charge.feed(item("Unknown", U)));
        assertFalse(charge.feed(item("Stone", U)));
        assertTrue(charge.feed(item("Iron", U)));
        assertEquals(U, charge.molten().amount());
    }

    @Test void mixedChargePersistsInOrderAndLosesMaterialOnPowerFailure() {
        var charge = charge(2200000);
        var composite = new StackComposition("", List.of(new Component("Iron", U), new Component("Stone", U / 9)));
        assertTrue(charge.feed(composite));
        assertEquals(U + U / 9, charge.total());
        var state = new Saved();
        charge.write(state);
        var restored = charge(0);
        restored.read(state);
        assertEquals(charge.temperature(), restored.temperature());
        assertEquals(charge.molten(), restored.molten());
        assertEquals(U / 9, restored.amount("Stone"));
        assertFalse(restored.advance(100, true));
        assertTrue(restored.advance(99, false));
        assertEquals(0, restored.total());
        assertEquals(293000, restored.temperature());
        restored.write(state);
        charge.read(state);
        assertEquals(0, charge.total());
    }

    @Test void chargeCapacityIsInMaterialUnitsAndRejectsTheWholeExcessBatch() {
        var charge = charge(2200000);
        assertTrue(charge.feed(item("Iron", 320 * U)));
        assertFalse(charge.feed(item("Iron", 1)));
        assertEquals(320 * U, charge.total());
        assertEquals(160 * U, CrucibleCharge.scale(320 * U, U / 2));
        assertEquals(0, CrucibleCharge.scale(320 * U, Long.MAX_VALUE));
    }

    @Test void materialTransitionsUseCrushingAndSmeltingMultipliersOncePerCrossing() {
        var charge = charge(1020000);
        var ore = new StackComposition("oreDense", List.of(new Component("Raw", U)));
        assertTrue(charge.feed(ore));
        assertEquals(3 * U / 2, charge.amount("Hot"));
        for (int i = 0; i < 200; i++) charge.advance(100, true);
        assertEquals(3 * U, charge.amount("Cold"));
        assertFalse(charge.molten().present());
        for (int i = 0; i < 4; i++) charge.advance(1024, true);
        assertEquals(3 * U / 2, charge.amount("Hot"));
    }

    @Test void moldRejectionAndPartialAcceptanceAreAccountedExactly() {
        var charge = charge(2200000);
        assertTrue(charge.feed(item("Iron", 2 * U)));
        assertFalse(charge.pour((k, units, temp, side) -> 0, BlockFace.UP));
        assertEquals(2 * U, charge.total());
        assertTrue(charge.pour((k, units, temp, side) -> {
            assertEquals("Iron", k.name());
            assertEquals(U, units);
            assertEquals(charge.temperature() / 1000, temp);
            assertEquals(BlockFace.UP, side);
            return U / 144;
        }, BlockFace.UP));
        assertEquals(2 * U - U / 144, charge.total());
    }

    @Test void screenRequestsAreIndependentAndFaceOutwards() {
        var center = new BlockPos(193, 0, 520);
        assertEquals(Direction.WEST, CrucibleScreen.front(center, center.west(2)));
        assertEquals(Direction.SOUTH, CrucibleScreen.front(center, center.south(2).east()));
        assertNull(CrucibleScreen.front(center, center.west(2).north(2)));
        assertNull(CrucibleScreen.front(center, center.east(2).above()));
        assertNotEquals(CrucibleScreen.bit(center, center.north(2)), CrucibleScreen.bit(center, center.south(2)));
    }

    private static class Saved implements BehaviorState {
        private final Map<String, Object> fields = new HashMap<>();
        @Override public long getLong(String key) { return (long) fields.getOrDefault(key, 0L); }
        @Override public int getInt(String key) { return (int) fields.getOrDefault(key, 0); }
        @Override public String getString(String key) { return (String) fields.getOrDefault(key, ""); }
        @Override public void setLong(String key, long v) { fields.put(key, v); }
        @Override public void setInt(String key, int v) { fields.put(key, v); }
        @Override public void setString(String key, String v) { fields.put(key, v); }
        @Override public boolean getBoolean(String key) { throw new AssertionError(); }
        @Override public void setBoolean(String key, boolean value) { throw new AssertionError(); }
        @Override public ItemStack item(String key) { throw new AssertionError(); }
        @Override public void setItem(String key, ItemStack stack) { throw new AssertionError(); }
    }
}
