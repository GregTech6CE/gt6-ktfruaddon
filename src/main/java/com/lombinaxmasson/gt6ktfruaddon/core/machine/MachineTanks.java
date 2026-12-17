package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineSpec.SlotRole;
import gregtech.api.addon.platform.FluidAccess;
import gregtech.api.machine.MachineFace;
import gregtech.api.machine.MachineIo;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Internal recipe access and external pipe/container views of the same component-aware tanks. */
final class MachineTanks implements FluidAccess {
    private static final String KEY = "gt.fluids";
    private final MachineEntity owner;
    private final FluidTank[] storage;

    MachineTanks(MachineEntity owner) {
        this.owner = owner;
        var slots = owner.definition().fluids();
        storage = new FluidTank[slots.size()];
        for (int i = 0; i < storage.length; i++) {
            storage[i] = new FluidTank(slots.get(i).capacity()) {
                @Override protected void onContentsChanged() { owner.setChanged(); }
            };
        }
    }

    @Override public int tanks() { return storage.length; }
    @Override public int capacity(int tank) { return storage[tank].getCapacity(); }
    @Override public FluidStack snapshot(int tank) { return storage[tank].getFluid().copy(); }

    @Override
    public int fill(int tank, FluidStack stack, boolean simulate) {
        var target = storage[tank];
        if (stack == null || stack.isEmpty()) return 0;
        return target.fill(stack, simulate ? FluidAction.SIMULATE : FluidAction.EXECUTE);
    }

    @Override
    public FluidStack drain(int tank, int amount, boolean simulate) {
        var source = storage[tank];
        if (amount < 0) throw new IllegalArgumentException("Negative drain: " + amount);
        if (amount == 0) return FluidStack.EMPTY;
        return source.drain(amount, simulate ? FluidAction.SIMULATE : FluidAction.EXECUTE);
    }

    void save(CompoundTag tag, HolderLookup.Provider lookup) {
        var rows = new ListTag();
        for (var tank : storage) rows.add(tank.getFluid().saveOptional(lookup));
        tag.put(KEY, rows);
    }

    void load(CompoundTag tag, HolderLookup.Provider lookup) {
        var rows = tag.getList(KEY, Tag.TAG_COMPOUND);
        for (int i = 0; i < storage.length; i++) {
            var stack = i < rows.size()
                    ? FluidStack.parseOptional(lookup, stackData(rows.getCompound(i))) : FluidStack.EMPTY;
            stack.limitSize(capacity(i));
            storage[i].setFluid(stack);
        }
    }

    /** Convert the old registry-name/amount pair to NeoForge's normal FluidStack codec. */
    static CompoundTag stackData(CompoundTag row) {
        if (!row.contains("Fluid", Tag.TAG_STRING)) return row;
        var data = new CompoundTag();
        String id = row.getString("Fluid");
        int amount = row.getInt("Amount");
        if (!id.isBlank() && !"minecraft:empty".equals(id) && amount > 0) {
            data.putString("id", id);
            data.putInt("amount", amount);
        }
        return data;
    }

    static boolean allowed(MachineIo io, MachineFace face, boolean input) {
        return io == null || face == null || (input ? io.fluidInputs() : io.fluidOutputs()).contains(face);
    }

    IFluidHandler handler(Direction side) {
        if (storage.length == 0 || owner.isRemoved()) return null;
        var view = new Handler(side);
        return view.allowed(true) || view.allowed(false) ? view : null;
    }

    private final class Handler implements IFluidHandler {
        private final Direction side;

        Handler(Direction side) { this.side = side; }

        // Cached capabilities must also respect a wrench rotation or a removed controller.
        private boolean allowed(boolean input) {
            return !owner.isRemoved() && MachineTanks.allowed(owner.definition().io(), owner.relative(side), input);
        }

        @Override public int getTanks() { return tanks(); }
        @Override public int getTankCapacity(int tank) { return capacity(tank); }
        @Override public FluidStack getFluidInTank(int tank) { return snapshot(tank); }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return stack != null && !stack.isEmpty() && allowed(true)
                    && owner.definition().fluids().get(tank).role() != SlotRole.OUTPUT
                    && owner.behavior().canFill(owner, tank, stack, owner.relative(side));
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            for (int i = 0; i < tanks(); i++) {
                if (!isFluidValid(i, stack)) continue;
                int taken = owner.behavior().acceptFluid(owner, i, stack, action.simulate());
                if (taken > 0) return taken;
            }
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) {
            if (stack == null || stack.isEmpty()) return FluidStack.EMPTY;
            return extract(stack, stack.getAmount(), action);
        }

        @Override
        public FluidStack drain(int amount, FluidAction action) {
            return extract(null, amount, action);
        }

        private FluidStack extract(FluidStack filter, int amount, FluidAction action) {
            if (amount <= 0 || !allowed(false)) return FluidStack.EMPTY;
            for (int i = 0; i < tanks(); i++) {
                if (owner.definition().fluids().get(i).role() == SlotRole.INPUT || storage[i].isEmpty()) continue;
                if (filter == null || FluidStack.isSameFluidSameComponents(filter, storage[i].getFluid()))
                    return storage[i].drain(amount, action);
            }
            return FluidStack.EMPTY;
        }
    }
}
