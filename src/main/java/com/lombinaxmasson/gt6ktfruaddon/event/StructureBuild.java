package com.lombinaxmasson.gt6ktfruaddon.event;

import java.util.ArrayList;
import java.util.List;

import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.Gt6ce;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineEntity;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineStructure;
import gregtech.api.addon.platform.AddonTools;
import gregtech.api.multiblock.CellMatch;
import gregtech.api.multiblock.LayoutCell;
import gregtech.api.multiblock.StructureLayout;
import gregtech.api.multiblock.StructureRole;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** GT6CE handles its own controllers. Local ones use their actual bound layout, even for tiered ids. */
@EventBusSubscriber(modid = Ktfru.MODID)
public final class StructureBuild {
    private static final int WAND_DAMAGE = 10;

    private StructureBuild() {}

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void useWand(PlayerInteractEvent.RightClickBlock event) {
        ItemStack wand = event.getItemStack();
        if (wand.isEmpty() || !Gt6ce.builderWand(BuiltInRegistries.ITEM.getKey(wand.getItem()))) return;
        if (event.getUseBlock() == TriState.FALSE || event.getUseItem() == TriState.FALSE) return;
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos origin = event.getPos();
        if (player.isSpectator() || !player.getAbilities().mayBuild || !level.isLoaded(origin)
                || !(level.getBlockEntity(origin) instanceof MachineEntity machine)
                || !(machine.structure() instanceof MachineStructure structure) || structure.layout() == null) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (level.isClientSide() || !level.mayInteract(player, origin)) return;

        boolean placed = false;
        Direction front = machine.facing();
        for (var target : targets(structure.layout(), origin, front, player.isShiftKeyDown())) {
            if (machine.isRemoved() || machine.facing() != front || player.getItemInHand(event.getHand()) != wand) break;
            if (place(level, player, event.getHand(), target)) placed = true;
        }
        if (placed) {
            if (!player.isCreative()) AddonTools.damageForUse(wand, WAND_DAMAGE, player,
                    event.getHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            level.playSound(null, origin, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }

    record Target(BlockPos pos, CellMatch match) {}

    /** Ordinary clicks reach the adjacent ring. Sneaking also builds the minimum repeat copies. */
    static List<Target> targets(StructureLayout layout, BlockPos origin, Direction front, boolean whole) {
        var cells = new ArrayList<Target>();
        for (var cell : layout.cells()) add(cells, origin, front, cell, cell.up(), whole);
        for (var group : layout.repeats()) {
            for (int copy = 0; copy < group.min(); copy++) {
                for (var cell : group.cells()) add(cells, origin, front, cell, group.absoluteUp(cell, copy), whole);
            }
        }
        return cells;
    }

    private static void add(List<Target> targets, BlockPos origin, Direction front, LayoutCell cell, int up,
                            boolean whole) {
        if (cell.role() == StructureRole.AIR) return;
        if (!whole && (Math.abs(cell.right()) > 1 || Math.abs(up) > 1 || Math.abs(cell.back()) > 1)) return;
        targets.add(new Target(MachineStructure.position(origin, front, cell, up), cell.match()));
    }

    private static boolean place(Level level, Player player, InteractionHand hand, Target target) {
        BlockPos pos = target.pos();
        if (!level.isInWorldBounds(pos) || !level.isLoaded(pos) || !level.getWorldBorder().isWithinBounds(pos)
                || !level.mayInteract(player, pos) || !level.isEmptyBlock(pos)) return false;
        var choices = target.match() instanceof CellMatch.OneOf one ? one.members() : List.of(target.match());
        if (choices.contains(CellMatch.air())) return false;
        for (var choice : choices) {
            ResourceLocation id;
            if (choice instanceof CellMatch.Part part) id = MachineStructure.partId(part);
            else if (choice instanceof CellMatch.Block block) id = ResourceLocation.parse(block.id());
            else continue;
            Block expected = BuiltInRegistries.BLOCK.get(id);
            if (!(expected.asItem() instanceof BlockItem item) || item.getBlock() != expected) continue;
            ItemStack source = source(player, expected);
            if (source.isEmpty() || !player.mayUseItemAt(pos, Direction.UP, source)) continue;
            var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
            var context = new BlockPlaceContext(player, hand, source, hit);
            // ItemStack.useOn runs NeoForge placement hooks and restores the item if placement is denied.
            return context.getClickedPos().equals(pos) && source.useOn(context).consumesAction()
                    && level.getBlockState(pos).is(expected);
        }
        return false;
    }

    private static ItemStack source(Player player, Block part) {
        if (player.getAbilities().instabuild) return new ItemStack(part);
        for (int slot = player.getInventory().getContainerSize() - 1; slot >= 0; slot--) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(part.asItem())) return stack;
        }
        return ItemStack.EMPTY;
    }
}
