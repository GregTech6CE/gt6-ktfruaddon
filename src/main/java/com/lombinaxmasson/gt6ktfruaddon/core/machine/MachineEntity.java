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
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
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
    @Override MachineBehavior behavior() { return behavior; }

    public MachineSpec definition() { return spec; }
    @Override public boolean canConnectItemPipe(Direction side) {
        var io = spec.io();
        return !spec.items().isEmpty() && !isRemoved() && (io == null || side == null
                || io.itemInputs().contains(relative(side)) || io.itemOutputs().contains(relative(side)));
    }

    @Override public boolean canConnectFluidPipe(Direction side) { return tanks(side) != null; }

    public IItemHandler items(Direction side) { return canConnectItemPipe(side) ? items.handler(side) : null; }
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
        saveEnergy(tag);
        items.save(tag, lookup);
        tanks.save(tag, lookup);
        state.save(tag, lookup);
        world.save(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        loadEnergy(tag);
        items.load(tag, lookup);
        tanks.load(tag, lookup);
        state.load(tag, lookup);
        world.load(tag);
    }
}
