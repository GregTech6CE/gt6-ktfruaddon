package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import java.util.List;

import gregtech.api.addon.machine.CompressedGasTankDeclaration;
import gregtech.api.addon.platform.AddonFluids;
import gregtech.api.material.GregTechMaterials;
import gregtech.api.material.property.MaterialProperties;
import gregtech.api.transport.FluidPipeConnectable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** kTFRUAddon 10050–10054. Only the compressor and gas valve can pressurize these drums. */
public final class GasDrum extends Block implements EntityBlock, FluidPipeConnectable {
    private final CompressedGasTankDeclaration spec;
    private BlockEntityType<Storage> type;

    public GasDrum(CompressedGasTankDeclaration spec) {
        super(Properties.of().mapColor(MapColor.METAL).sound(SoundType.METAL)
                .strength(1, 6).requiresCorrectToolForDrops());
        this.spec = spec;
    }

    public BlockEntityType<Storage> createType() {
        type = BlockEntityType.Builder.of(this::newBlockEntity, this).build(null);
        return type;
    }

    @Override
    public Storage newBlockEntity(BlockPos pos, BlockState state) {
        return new Storage(type, pos, state, spec);
    }

    @Override
    public boolean canConnectFluidPipe(Direction side) {
        return true;
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot) {
        ItemStack dropped = new ItemStack(this);
        if (loot.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof Storage drum
                && !drum.tank.isEmpty()) {
            drum.saveToItem(dropped, loot.getLevel().registryAccess());
        }
        return List.of(dropped);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> text, TooltipFlag flag) {
        text.add(Component.translatable("gt6ktfruaddon.gas_drum.usage", spec.capacity()));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (held.isEmpty() || FluidUtil.getFluidHandler(held).isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof Storage drum && FluidUtil.interactWithFluidHandler(player, hand, drum))
            return ItemInteractionResult.CONSUME;
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof Storage drum) {
            FluidStack stored = drum.tank.getFluid();
            player.displayClientMessage(Component.translatable("gt6ktfruaddon.gas_drum.contents",
                    stored.isEmpty() ? Component.empty() : stored.getHoverName(), stored.getAmount(), spec.capacity()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** The exposed NeoForge fluid capability is drain-only, even for unsided access. */
    public static final class Storage extends BlockEntity implements IFluidHandler {
        private final CompressedGasTankDeclaration spec;
        private final FluidTank tank;
        private final int meltingPoint;

        private Storage(BlockEntityType<Storage> type, BlockPos pos, BlockState state,
                        CompressedGasTankDeclaration spec) {
            super(type, pos, state);
            this.spec = spec;
            meltingPoint = GregTechMaterials.find(spec.material())
                    .flatMap(material -> material.property(MaterialProperties.MELTING_POINT)).orElse(0);
            tank = new FluidTank(spec.capacity()) {
                @Override protected void onContentsChanged() { setChanged(); }
            };
        }

        private boolean accepts(FluidStack stack) {
            return AddonFluids.gas(stack)
                    && stack.getFluidType().getTemperature(stack) < meltingPoint
                    && (spec.acidProof() || !AddonFluids.acid(stack))
                    && (spec.plasmaProof() || !AddonFluids.plasma(stack))
                    && (spec.magicProof() || !AddonFluids.magic(stack));
        }

        int compress(FluidStack stack) {
            return !isRemoved() && accepts(stack) ? tank.fill(stack, FluidAction.EXECUTE) : 0;
        }

        @Override public int getTanks() { return 1; }
        @Override public int getTankCapacity(int index) { return index == 0 ? tank.getCapacity() : 0; }
        @Override public boolean isFluidValid(int index, FluidStack stack) { return false; }
        @Override public int fill(FluidStack stack, FluidAction action) { return 0; }
        @Override public FluidStack getFluidInTank(int index) {
            return index == 0 ? tank.getFluid().copy() : FluidStack.EMPTY;
        }
        @Override public FluidStack drain(int amount, FluidAction action) {
            return isRemoved() || amount <= 0 ? FluidStack.EMPTY : tank.drain(amount, action);
        }
        @Override public FluidStack drain(FluidStack stack, FluidAction action) {
            return isRemoved() || stack.isEmpty() ? FluidStack.EMPTY : tank.drain(stack, action);
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
            super.saveAdditional(tag, lookup);
            tag.putLong("Capacity", tank.getCapacity());
            tag.putLong("Amount", tank.getFluidAmount());
            if (!tank.isEmpty()) tag.put("Fluid", tank.getFluid().save(lookup));
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
            super.loadAdditional(tag, lookup);
            // Old GT drums stored only the fluid identity inside Fluid and the actual volume separately.
            var stack = FluidStack.parseOptional(lookup, tag.getCompound("Fluid"));
            long volume = tag.contains("Amount") ? tag.getLong("Amount") : stack.getAmount();
            if (!stack.isEmpty()) stack.setAmount(Math.clamp(volume, 0, tank.getCapacity()));
            tank.setFluid(accepts(stack) ? stack : FluidStack.EMPTY);
        }
    }
}
