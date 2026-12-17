package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import java.util.function.BooleanSupplier;

import gregtech.api.multiblock.PortChannel;
import gregtech.api.multiblock.StructureRole;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/** A pipe may keep an old view beyond disassembly, so each operation rechecks the original claim. */
record MachinePort(MachineEntity owner, StructureRole role, BooleanSupplier live) {
    IItemHandler items() {
        boolean input = role.allows(PortChannel.ITEM_INPUT);
        boolean output = role.allows(PortChannel.ITEM_OUTPUT);
        if (!(input || output) || !live.getAsBoolean()) return null;
        var handler = owner.items(null);
        return handler == null ? null : new Items(handler, input, output, live);
    }

    IFluidHandler fluids() {
        boolean input = role.allows(PortChannel.FLUID_INPUT);
        boolean output = role.allows(PortChannel.FLUID_OUTPUT);
        if (!(input || output) || !live.getAsBoolean()) return null;
        var handler = owner.tanks(null);
        return handler == null ? null : new Fluids(handler, input, output, live);
    }

    record Items(IItemHandler target, boolean input, boolean output, BooleanSupplier live) implements IItemHandler {
        @Override public int getSlots() { return live.getAsBoolean() ? target.getSlots() : 0; }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return live.getAsBoolean() ? target.getStackInSlot(slot) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return input && live.getAsBoolean() ? target.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return output && live.getAsBoolean() ? target.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override public int getSlotLimit(int slot) { return live.getAsBoolean() ? target.getSlotLimit(slot) : 0; }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return input && live.getAsBoolean() && target.isItemValid(slot, stack);
        }
    }

    record Fluids(IFluidHandler target, boolean input, boolean output, BooleanSupplier live) implements IFluidHandler {
        @Override public int getTanks() { return live.getAsBoolean() ? target.getTanks() : 0; }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return live.getAsBoolean() ? target.getFluidInTank(tank) : FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return live.getAsBoolean() ? target.getTankCapacity(tank) : 0;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return input && live.getAsBoolean() && target.isFluidValid(tank, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return input && live.getAsBoolean() ? target.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return output && live.getAsBoolean() ? target.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return output && live.getAsBoolean() ? target.drain(maxDrain, action) : FluidStack.EMPTY;
        }
    }
}
