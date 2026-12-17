package com.lombinaxmasson.gt6ktfruaddon.heat;

import java.util.Collection;
import java.util.List;

import gregtech.api.addon.platform.AddonFluids;
import gregtech.api.addon.platform.EnergyBlock;
import gregtech.api.addon.recipe.CrucibleMold;
import gregtech.api.energy.EnergyType;
import gregtech.api.machine.BlockFace;
import gregtech.api.material.GregTechMaterials;
import gregtech.api.material.GTValues;
import gregtech.api.material.MaterialKey;
import gregtech.api.material.property.MaterialProperties;
import gregtech.api.transport.FluidPipeConnectable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** 10055–10057. Temperature and partial cooling intervals travel with the tank. */
public final class ArtisanTank extends Block implements EntityBlock, FluidPipeConnectable {
    public static final int CAPACITY = 14400;
    private static final int AMBIENT = 293;
    private final String material;
    private BlockEntityType<Vessel> type;

    public ArtisanTank(String material) {
        super(Properties.of().strength(1F, 12.5F).requiresCorrectToolForDrops());
        this.material = material;
    }

    public BlockEntityType<Vessel> createType() {
        type = BlockEntityType.Builder.of(this::newBlockEntity, this).build(null);
        return type;
    }

    @Override public boolean canConnectFluidPipe(Direction side) { return true; }
    @Override public Vessel newBlockEntity(BlockPos pos, BlockState state) {
        int melt = GregTechMaterials.find(material).flatMap(m -> m.property(MaterialProperties.MELTING_POINT)).orElse(0);
        return new Vessel(type, pos, state, melt);
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> t) {
        return level.isClientSide || t != type ? null : (world, pos, block, be) -> ((Vessel) be).tick(world);
    }

    @Override protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot) {
        var item = new ItemStack(this);
        if (loot.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof Vessel tank)
            tank.saveToItem(item, loot.getLevel().registryAccess());
        return List.of(item);
    }

    @Override protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (held.isEmpty() || FluidUtil.getFluidHandler(held).isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof Vessel tank)
            FluidUtil.interactWithFluidHandler(player, hand, tank.handler());
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof Vessel tank) {
            var stack = tank.storage.getFluid();
            player.displayClientMessage(Component.translatable("gt6ktfruaddon.artisan.status",
                    stack.isEmpty() ? Component.empty() : stack.getHoverName(), stack.getAmount(), tank.heat.kelvin), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    static final class Heat {
        long kelvin = AMBIENT, ticks, last = -1;

        void cool(long now, int volume) {
            long elapsed = last < 0 ? 0 : Math.max(0, now - last);
            last = now;
            if (kelvin <= AMBIENT) { ticks = 0; return; }
            int interval = 20 + 40 * Math.clamp(volume, 0, CAPACITY) / CAPACITY;
            ticks += elapsed;
            kelvin = Math.max(AMBIENT, kelvin - ticks / interval);
            ticks %= interval;
        }
        void load(CompoundTag data) {
            kelvin = data.contains("temperature") ? Math.max(1, data.getLong("temperature")) : AMBIENT;
            ticks = Math.clamp(data.getLong("partial"), 0, 59);
            last = data.contains("time") ? data.getLong("time") : -1;
        }
        void save(CompoundTag data) {
            data.putLong("temperature", kelvin);
            data.putLong("partial", ticks);
            data.putLong("time", last);
        }
    }

    public static final class Portable extends BlockItem {
        public Portable(Block block) { super(block, new Properties().stacksTo(1)); }

        @Override public void inventoryTick(ItemStack item, Level level, Entity entity, int slot, boolean selected) {
            if (level.isClientSide || level.getGameTime() % 20 != 0) return;
            var saved = item.get(DataComponents.BLOCK_ENTITY_DATA);
            if (saved == null) return;
            var data = saved.copyTag();
            var heat = new Heat();
            heat.load(data);
            if (heat.kelvin <= AMBIENT) return;
            heat.cool(level.getGameTime(), data.getInt("volume"));
            heat.save(data);
            item.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(data));
        }

        @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            var data = stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag();
            var heat = new Heat();
            heat.load(data);
            lines.add(Component.translatable("gt6ktfruaddon.artisan.status", Component.empty(),
                    data.getInt("volume"), heat.kelvin));
        }
    }

    public static final class Vessel extends BlockEntity implements EnergyBlock, CrucibleMold {
        private static final long UNITS_PER_MB = GTValues.U / 144;
        private final Heat heat = new Heat();
        private final int limit;
        private String molten = "";
        private final FluidTank storage = new FluidTank(CAPACITY) {
            @Override protected void onContentsChanged() { setChanged(); }
            @Override public int fill(FluidStack fluid, FluidAction action) {
                if (isRemoved() || fluid.isEmpty() || !allowed(fluid)) return 0;
                int temp = fluid.getFluidType().getTemperature(fluid);
                if (!isEmpty() && heat.kelvin != temp) return 0;
                return accept(fluid, temp, "", action);
            }
            @Override public FluidStack drain(int count, FluidAction action) {
                if (isRemoved() || isEmpty() || count < 1 || heat.kelvin < getFluid().getFluidType().getTemperature(getFluid()))
                    return FluidStack.EMPTY;
                if (action.execute() && count >= getFluidAmount()) molten = "";
                return super.drain(count, action);
            }
            @Override public FluidStack drain(FluidStack stack, FluidAction action) {
                return FluidStack.isSameFluidSameComponents(stack, getFluid()) ? drain(stack.getAmount(), action) : FluidStack.EMPTY;
            }
        };

        Vessel(BlockEntityType<?> type, BlockPos pos, BlockState state, int limit) {
            super(type, pos, state);
            this.limit = limit;
        }

        public IFluidHandler handler() { return storage; }
        public long temperature() { return heat.kelvin; }

        private boolean allowed(FluidStack stack) {
            return !AddonFluids.acid(stack) && !AddonFluids.magic(stack) && !AddonFluids.plasma(stack);
        }

        private int accept(FluidStack stack, long temp, String name, IFluidHandler.FluidAction action) {
            if (temp < 1 || temp >= limit || !allowed(stack) || (!storage.isEmpty()
                    && !FluidStack.isSameFluidSameComponents(storage.getFluid(), stack))) return 0;
            int accepted = Math.min(stack.getAmount(), CAPACITY - storage.getFluidAmount());
            if (action.execute() && accepted > 0) {
                int old = storage.getFluidAmount();
                heat.kelvin = (heat.kelvin * old + temp * accepted) / (old + accepted);
                heat.last = level == null ? -1 : level.getGameTime();
                heat.ticks = 0;
                if (old == 0 || !name.isEmpty()) molten = name;
                storage.setFluid(stack.copyWithAmount(old + accepted));
                setChanged();
            }
            return accepted;
        }

        @Override public long fillMold(MaterialKey key, long units, long temp, BlockFace side) {
            if (isRemoved() || key == null || side != BlockFace.UP || units < UNITS_PER_MB) return 0;
            var stack = AddonFluids.still("GenMolten_" + key.name(), (int) Math.min(CAPACITY, units / UNITS_PER_MB));
            if (stack == null || stack.isEmpty()) return 0;
            return accept(stack, temp, key.name(), IFluidHandler.FluidAction.EXECUTE) * UNITS_PER_MB;
        }

        private void tick(Level world) {
            if (world.getGameTime() % 20 != 0) return;
            boolean hot = heat.kelvin > AMBIENT;
            heat.cool(world.getGameTime(), storage.getFluidAmount());
            if (hot) setChanged();
            if (!molten.isEmpty() && !storage.isEmpty() && world.hasChunkAt(worldPosition.below())
                    && world.getBlockEntity(worldPosition.below()) instanceof CrucibleMold mold
                    && heat.kelvin >= storage.getFluid().getFluidType().getTemperature(storage.getFluid())) {
                long sent = mold.fillMold(new MaterialKey(molten), storage.getFluidAmount() * UNITS_PER_MB, heat.kelvin, BlockFace.UP);
                if (sent > 0) storage.drain((int) Math.ceilDiv(sent, UNITS_PER_MB), IFluidHandler.FluidAction.EXECUTE);
            }
        }

        @Override public Collection<EnergyType> getEnergyTypes(Direction side) { return List.of(EnergyType.HU, EnergyType.CU); }
        @Override public boolean isEnergyType(EnergyType type, Direction side, boolean emitting) {
            return !emitting && !isRemoved() && (type.equals(EnergyType.CU) || type.equals(EnergyType.HU));
        }
        @Override public long getEnergySizeInputRecommended(EnergyType type, Direction side) { return 2048; }
        @Override public long getEnergySizeInputMax(EnergyType type, Direction side) { return Long.MAX_VALUE; }
        @Override public long getEnergySizeInputMin(EnergyType type, Direction side) { return 1; }
        @Override public long getEnergySizeOutputRecommended(EnergyType type, Direction side) { return 0; }
        @Override public long getEnergyOffered(EnergyType type, Direction side, long size) { return 0; }
        @Override public long getEnergyDemanded(EnergyType type, Direction side, long size) {
            if (!isEnergyType(type, side, false) || Math.abs(size) <= 0) return 0;
            long room = type.equals(EnergyType.CU) ? heat.kelvin - 1 : limit - 1L - heat.kelvin;
            return Math.max(0, room) / Math.abs(size);
        }
        @Override public long doInject(EnergyType type, Direction side, long size, long amount, boolean execute) {
            long accepted = Math.min(Math.max(0, amount), getEnergyDemanded(type, side, size));
            if (execute && accepted > 0) {
                heat.kelvin += (type.equals(EnergyType.CU) ? -1 : 1) * Math.abs(size) * accepted;
                setChanged();
            }
            return accepted;
        }

        @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
            super.saveAdditional(tag, lookup);
            heat.save(tag);
            tag.putInt("volume", storage.getFluidAmount());
            tag.putString("material", molten);
            tag.put("fluid", storage.getFluid().saveOptional(lookup));
        }
        @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
            super.loadAdditional(tag, lookup);
            heat.load(tag);
            molten = tag.getString("material");
            var stack = FluidStack.parseOptional(lookup, tag.getCompound("fluid"));
            stack.limitSize(CAPACITY);
            storage.setFluid(stack);
        }
    }
}
