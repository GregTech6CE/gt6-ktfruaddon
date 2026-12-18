package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import java.util.List;

import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineSpec.ItemSlot;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineSpec.SlotRole;
import gregtech.api.addon.platform.MachineInventoryAccess;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Keep processing, menu and automation access separate, with a single backing inventory. */
final class MachineItems implements MachineInventoryAccess {
    private final MachineEntity owner;
    private final ItemStackHandler storage;

    MachineItems(MachineEntity owner) {
        this.owner = owner;
        storage = new ItemStackHandler(owner.definition().items().size()) {
            @Override public int getSlotLimit(int slot) {
                return owner.behavior() instanceof MachineItemPolicy policy ? policy.slotLimit(slot) : super.getSlotLimit(slot);
            }
            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (owner.behavior() instanceof MachineItemPolicy policy && !policy.canExtract(owner, slot)) return ItemStack.EMPTY;
                return super.extractItem(slot, amount, simulate);
            }
            @Override protected void onContentsChanged(int slot) { owner.setChanged(); }
        };
    }

    @Override public int slots() { return storage.getSlots(); }
    @Override public ItemStack snapshot(int slot) { return storage.getStackInSlot(slot).copy(); }
    @Override public void set(int slot, ItemStack stack) {
        storage.setStackInSlot(slot, stack == null ? ItemStack.EMPTY : stack.copy());
    }

    private SlotRole role(int slot) {
        return owner.definition().items().get(slot).role();
    }

    @Override
    public ItemStack insertOutput(ItemStack stack) {
        return insertOutput(storage, owner.definition().items(), stack);
    }

    /** Simulate the entire loot roll together so several drops cannot claim the same free space. */
    static boolean dropsFit(MachineEntity owner, List<ItemStack> drops) {
        var slots = owner.definition().items();
        var preview = new ItemStackHandler(slots.size());
        for (int i = 0; i < slots.size(); i++) preview.setStackInSlot(i, owner.inventory().snapshot(i));
        for (ItemStack drop : drops) {
            if (!insertOutput(preview, slots, drop).isEmpty()) return false;
        }
        return true;
    }

    private static ItemStack insertOutput(ItemStackHandler target, List<ItemSlot> slots, ItemStack stack) {
        ItemStack rest = stack.copy();
        for (SlotRole role : List.of(SlotRole.OUTPUT, SlotRole.ANY)) {
            for (int i = 0; i < slots.size() && !rest.isEmpty(); i++)
                if (slots.get(i).role() == role) rest = target.insertItem(i, rest, false);
        }
        return rest;
    }

    IItemHandlerModifiable menu() { return new Menu(); }
    IItemHandler handler(Direction side) { return new Automation(side); }

    private class Automation implements IItemHandler {
        private final Direction side;
        Automation(Direction side) { this.side = side; }
        @Override public int getSlots() { return slots(); }
        @Override public int getSlotLimit(int slot) { return storage.getSlotLimit(slot); }
        @Override public ItemStack getStackInSlot(int slot) { return storage.getStackInSlot(slot); }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            var face = owner.relative(side);
            var io = owner.definition().io();
            return !owner.isRemoved() && role(slot) != SlotRole.OUTPUT
                    && (face == null || io == null || io.itemInputs().contains(face))
                    && owner.behavior().canInsert(owner, slot, stack, face);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return isItemValid(slot, stack) ? storage.insertItem(slot, stack.copy(), simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            var io = owner.definition().io();
            if (owner.isRemoved() || role(slot) == SlotRole.INPUT
                    || side != null && io != null && !io.itemOutputs().contains(owner.relative(side))) return ItemStack.EMPTY;
            return storage.extractItem(slot, amount, simulate);
        }
    }

    private final class Menu extends Automation implements IItemHandlerModifiable {
        Menu() { super(null); }
        @Override public void setStackInSlot(int slot, ItemStack stack) { storage.setStackInSlot(slot, stack); }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return storage.extractItem(slot, amount, simulate);
        }
    }

    void save(CompoundTag tag, HolderLookup.Provider lookup) {
        tag.put("gt.items", storage.serializeNBT(lookup));
    }

    void load(CompoundTag tag, HolderLookup.Provider lookup) {
        var saved = tag.getCompound("gt.items").copy();
        saved.putInt("Size", slots());
        storage.deserializeNBT(lookup, saved);
    }
}
