package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import gregtech.api.addon.platform.BehaviorState;
import gregtech.api.addon.platform.FluidAccess;
import gregtech.api.addon.platform.MachineBehavior;
import gregtech.api.addon.platform.MachineInventoryAccess;
import gregtech.api.addon.platform.MachinePanel;
import gregtech.api.addon.platform.StructureAccess;
import gregtech.api.multiblock.StructureLayout;
import gregtech.api.transport.FluidPipeConnectable;
import gregtech.api.transport.ItemPipeConnectable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/** All state belongs to this placement, including its own instance of the family algorithm. */
public final class MachineEntity extends MachineEnergy implements MenuProvider, FluidPipeConnectable, ItemPipeConnectable {
    private final MachineSpec spec;
    private final MachineBehavior behavior;
    private final MachineStructure structure;
    private final MachineWorld world;
    private final MachineItems items;
    private final MachineTanks tanks;
    private final MachineState state;

    MachineEntity(BlockEntityType<?> type, BlockPos pos, BlockState block, MachineSpec spec,
                  StructureLayout layout, MachineBehavior behavior) {
        super(type, pos, block, spec);
        this.spec = spec;
        this.behavior = behavior;
        this.structure = new MachineStructure(this, layout);
        this.world = new MachineWorld(this);
        this.items = new MachineItems(this);
        this.tanks = new MachineTanks(this);
        this.state = new MachineState(spec, this::setChanged);
    }

    public void recordEmission(gregtech.api.energy.EnergyType type, long size, long count) {
        if (level != null && count > 0) meter.record(level.getGameTime(), true, type, size, count);
    }

    @Override public Level level() { return level; }
    @Override public BlockPos pos() { return worldPosition; }
    @Override public Direction facing() { return getBlockState().getValue(MachineBlock.FACING); }
    @Override public int tier() { return spec.casing().tier(); }
    @Override public MachineInventoryAccess inventory() { return items; }
    @Override public FluidAccess fluids() { return tanks; }
    @Override public StructureAccess structure() { return structure; }
    @Override public MachinePanel panel() { return state; }
    @Override public MachineWorld world() { return world; }
    @Override public BehaviorState state() { return state; }
    @Override public MachineBehavior behavior() { return behavior; }

    /** NeoForge energy is the early RF assembler's power source. Each accepted unit is stored exactly. */
    public net.neoforged.neoforge.energy.IEnergyStorage forgeEnergy(Direction side) {
        return new net.neoforged.neoforge.energy.IEnergyStorage() {
            @Override public int receiveEnergy(int request, boolean simulate) {
                int accepted = (int) Math.min(request, bufferCapacity() - mainStored());
                if (isRemoved() || accepted < spec.energy().rangeMin()) return 0;
                if (simulate) return accepted;
                int stored = (int) generateMain(accepted);
                meter.record(level.getGameTime(), false, spec.energy().type(), stored, 1);
                return stored;
            }
            @Override public int extractEnergy(int request, boolean simulate) { return 0; }
            @Override public int getEnergyStored() { return (int) mainStored(); }
            @Override public int getMaxEnergyStored() { return (int) bufferCapacity(); }
            @Override public boolean canReceive() { return !isRemoved(); }
            @Override public boolean canExtract() { return false; }
        };
    }

    public String operatingState() {
        if (!structure.formed()) return "unformed";
        if (state.working()) return "running";
        String status = state.getString("status");
        return switch (status) {
            case "no_compute", "no_sample", "no_monitor", "research_locked", "complete",
                    "offline", "unbound", "insufficient", "running", "no_energy", "blocked" -> status;
            default -> "idle";
        };
    }

    public MachineSpec definition() { return spec; }
    @Override public boolean canConnectItemPipe(Direction side) {
        var io = spec.io();
        if (behavior instanceof BulkStorage) return !isRemoved();
        return !spec.items().isEmpty() && !isRemoved() && (io == null || side == null
                || io.itemInputs().contains(relative(side)) || io.itemOutputs().contains(relative(side)));
    }

    @Override public boolean canConnectFluidPipe(Direction side) { return tanks(side) != null; }

    public IItemHandler items(Direction side) {
        if (!canConnectItemPipe(side)) return null;
        return behavior instanceof BulkStorage bulk ? bulk.automation(this) : items.handler(side);
    }
    public IFluidHandler tanks(Direction side) { return tanks.handler(side); }
    IItemHandlerModifiable menuItems() { return items.menu(); }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    public void writeMenuData(RegistryFriendlyByteBuf data) {
        data.writeBlockPos(pos());
        data.writeResourceLocation(BuiltInRegistries.BLOCK.getKey(getBlockState().getBlock()));
        data.writeEnum(facing());
    }

    @Override public MachineMenu createMenu(int id, Inventory inventory, Player player) {
        return new MachineMenu(id, inventory, this);
    }

    void flipToggle(int index) {
        state.setToggle(index, !state.toggle(index));
        behavior.onToggle(this, index);
    }

    private CompoundTag sentView;

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        return behavior instanceof VisualState view ? view.visualTag(this) : new CompoundTag();
    }

    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider lookup) {
        if (behavior instanceof VisualState view) view.readVisualTag(this, tag);
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return behavior instanceof VisualState ? ClientboundBlockEntityDataPacket.create(this) : null;
    }

    @Override public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet,
                                       HolderLookup.Provider lookup) {
        // A mirror snapshot carries no inventory or energy NBT. Never load it as a saved machine.
        handleUpdateTag(packet.getTag(), lookup);
    }

    void tickServer() {
        world.beginTick();
        boolean wasFormed = structure.formed();
        boolean formed = structure.check();
        if (wasFormed != formed) {
            if (formed) behavior.onStructureFormed(this);
            else behavior.onStructureBroken(this);
        }
        beginEnergyTick();
        boolean powered = mainStored() > 0;
        state.working(false);
        behavior.tick(this);
        finishEnergyTick();
        if (isRemoved()) return;
        BlockState current = getBlockState();
        BlockState next = current.setValue(MachineBlock.LIT, state.working()).setValue(MachineBlock.RUNNING, powered);
        if (current != next) level.setBlock(pos(), next, Block.UPDATE_ALL);
        if (behavior instanceof VisualState view) {
            CompoundTag snapshot = view.visualTag(this);
            if (!snapshot.equals(sentView)) {
                sentView = snapshot;
                level.sendBlockUpdated(pos(), next, next, Block.UPDATE_CLIENTS);
            }
        }
    }

    void invalidateStructure() {
        boolean wasFormed = structure.formed();
        structure.invalidate();
        if (wasFormed && !structure.formed()) behavior.onStructureBroken(this);
    }

    @Override public void setRemoved() {
        invalidateStructure();
        super.setRemoved();
    }

    @Override public void onChunkUnloaded() {
        invalidateStructure();
        super.onChunkUnloaded();
    }

    void dropContents() {
        behavior.beforeBreak(this);
        for (int i = 0; i < items.slots(); i++) {
            drop(items.snapshot(i));
            items.set(i, ItemStack.EMPTY);
        }
        state.dropItems(this::drop);
    }

    private void drop(ItemStack stack) {
        if (!stack.isEmpty()) Containers.dropItemStack(level, pos().getX(), pos().getY(), pos().getZ(), stack);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        if (behavior instanceof BulkStorage bulk) tag.put("bulk", bulk.saveStorage());
        saveEnergy(tag);
        items.save(tag, lookup);
        tanks.save(tag, lookup);
        state.save(tag, lookup);
        world.save(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        if (behavior instanceof BulkStorage bulk) bulk.loadStorage(tag.getCompound("bulk"));
        loadEnergy(tag);
        if (spec.auxiliary() == null && spec.casing().id().startsWith("transform_battery_"))
            generateMain(Math.max(0L, tag.getLong("gt.aux_energy")));
        items.load(tag, lookup);
        tanks.load(tag, lookup);
        state.load(tag, lookup);
        world.load(tag);
    }
}
