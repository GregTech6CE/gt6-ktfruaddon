package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import gregtech.api.multiblock.StructureLayout;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.items.IItemHandler;

/** A material ledger presents virtual stacks to pipes without populating the menu inventory. */
public interface BulkStorage {
    StructureLayout selectedLayout();
    IItemHandler automation(MachineEntity owner);
    CompoundTag saveStorage();
    void loadStorage(CompoundTag tag);
}
