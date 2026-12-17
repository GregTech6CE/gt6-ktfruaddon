package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import java.util.List;
import java.util.function.Supplier;

import gregtech.api.addon.platform.AddonTool;
import gregtech.api.addon.platform.AddonTools;
import gregtech.api.addon.platform.MachineBehavior;
import gregtech.api.multiblock.StructureLayout;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

public final class MachineBlock extends Block implements EntityBlock {
    static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    static final BooleanProperty LIT = BlockStateProperties.LIT;
    static final BooleanProperty RUNNING = BooleanProperty.create("running");
    private final MachineSpec spec;
    private final StructureLayout layout;
    private final Supplier<MachineBehavior> factory;
    private BlockEntityType<MachineEntity> type;

    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> text, TooltipFlag flag) {
        if (layout == null) return;
        String prefix = "gt6ktfruaddon.structure." + spec.casing().id() + ".";
        for (int line = 1; Language.getInstance().has(prefix + line); line++)
            text.add(Component.translatable(prefix + line));
    }

    public MachineBlock(MachineSpec spec, StructureLayout layout, Supplier<MachineBehavior> factory) {
        super(Properties.of().mapColor(MapColor.METAL).strength(5).requiresCorrectToolForDrops());
        this.spec = spec;
        this.layout = layout;
        this.factory = factory;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH)
                .setValue(LIT, false).setValue(RUNNING, false));
    }

    public BlockEntityType<MachineEntity> bindType(BlockEntityType<MachineEntity> type) {
        this.type = type;
        return type;
    }

    @Override
    public MachineEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MachineEntity(type, pos, state, spec, layout, factory.get());
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != this.type) return null;
        return (world, pos, current, entity) -> ((MachineEntity) entity).tickServer();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT, RUNNING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide && placer instanceof Player player && level.getBlockEntity(pos) instanceof MachineEntity machine)
            machine.world().rememberPlacer(player);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (held.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MachineEntity machine) {
            for (AddonTool tool : AddonTool.values()) {
                if (!AddonTools.matches(held, tool)) continue;
                boolean handled = machine.behavior().onTool(machine, tool, player, hand, machine.relative(hit.getDirection()));
                if (!handled && (tool == AddonTool.WRENCH || tool == AddonTool.MONKEY_WRENCH)) {
                    Direction face = hit.getDirection();
                    if (face.getAxis().isVertical()) face = state.getValue(FACING).getClockWise();
                    if (player.isShiftKeyDown()) face = face.getOpposite();
                    if (face != state.getValue(FACING)) {
                        machine.invalidateStructure();
                        level.setBlock(pos, state.setValue(FACING, face), UPDATE_ALL);
                        level.invalidateCapabilities(pos);
                        handled = true;
                    }
                }
                if (!handled) break;
                if (!player.isCreative()) AddonTools.damageForUse(held, 1, player,
                        hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                return ItemInteractionResult.CONSUME;
            }
            var tanks = machine.tanks(hit.getDirection());
            if (tanks != null && FluidUtil.interactWithFluidHandler(player, hand, tanks))
                return ItemInteractionResult.CONSUME;
            interact(machine, player, hand);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MachineEntity machine)
            interact(machine, player, InteractionHand.MAIN_HAND);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void interact(MachineEntity machine, Player player, InteractionHand hand) {
        if (!machine.behavior().onUse(machine, player, hand) && player instanceof ServerPlayer server)
            server.openMenu(machine, machine::writeMenuData);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof MachineEntity machine) machine.dropContents();
        super.onRemove(state, level, pos, replacement, moving);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        var item = new ItemStack(this);
        if (spec.hasBulkStorage() && params.getOptionalParameter(
                net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY) instanceof MachineEntity machine)
            machine.saveToItem(item, params.getLevel().registryAccess());
        return List.of(item);
    }
}
