package com.lombinaxmasson.gt6ktfruaddon.processing;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.feature.Feature;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineSpec;
import gregtech.api.addon.machine.AddonMachine;
import gregtech.api.addon.machine.LayoutPart;
import gregtech.api.addon.platform.MachineBehavior;
import gregtech.api.energy.EnergyInput;
import gregtech.api.energy.EnergyType;
import gregtech.api.machine.MachineCasing;
import gregtech.api.multiblock.CellMatch;
import gregtech.api.multiblock.StructureLayout;
import gregtech.api.multiblock.StructureRole;

/** DustStorage 30044. Each five-by-three middle layer has three 31209 cells. */
public final class DustSilo implements Feature {
    static final String ID = "dust_storage";
    static final String CELL = "dust_storage_cell";

    @Override public List<AddonMachine> machines() {
        return List.of(MachineSpec.builder(MachineCasing.builder(ID, "StainlessSteel").machineType(ID).build())
                .energy(EnergyInput.builder(EnergyType.EU, 1).faces().capacity(1).build())
                .gui(Ktfru.PLACEHOLDER_GUI).bulkStorage().build());
    }
    @Override public List<LayoutPart> parts() {
        return List.of(LayoutPart.builder(CELL, "StainlessSteel").hardness(6F).build());
    }
    @Override public Map<String, Supplier<MachineBehavior>> behaviors() { return Map.of(ID, DustStorage::new); }
    @Override public List<StructureLayout> layouts() { return List.of(layout(1)); }

    static StructureLayout layout(int layers) {
        var builder = StructureLayout.builder(ID);
        for (int y = 0; y <= layers + 1; y++) {
            for (int x = -2; x <= 2; x++) {
                for (int z = 0; z <= 2; z++) {
                    if (y == 0 && x == 0 && z == 0) continue;
                    boolean cell = y > 0 && y <= layers && z == 1 && Math.abs(x) <= 1;
                    builder.cell(x, y, z, CellMatch.part(cell ? CELL : "tank_wall"),
                            cell ? StructureRole.CASING : StructureRole.ITEM_IO);
                }
            }
        }
        return builder.build();
    }
}
