package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import java.util.UUID;

import com.mojang.authlib.GameProfile;
import gregtech.api.addon.platform.WorldAccess;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.fluids.FluidStack;

/** Per-machine server actions. No action loads another chunk. */
public final class MachineWorld implements WorldAccess {
    private final MachineEntity owner;
    private GameProfile placer;
    private boolean canBreak;
    private int itemsLeft;

    MachineWorld(MachineEntity owner) {
        this.owner = owner;
    }

    void beginTick() {
        canBreak = true;
        itemsLeft = 16;
    }

    void rememberPlacer(Player player) {
        if (player == null) return;
        placer = new GameProfile(player.getUUID(), player.getGameProfile().getName());
        owner.setChanged();
    }

    void save(CompoundTag tag) {
        if (placer == null) return;
        tag.putString("gt.placer", placer.getId().toString());
        tag.putString("gt.placer_name", placer.getName());
    }

    void load(CompoundTag tag) {
        placer = null;
        if (!tag.contains("gt.placer")) return;
        try {
            placer = new GameProfile(UUID.fromString(tag.getString("gt.placer")), tag.getString("gt.placer_name"));
        } catch (IllegalArgumentException ignored) {
            // Older worlds may contain a malformed UUID. Use the default automation profile.
        }
    }

    public static boolean inside(int range, int dx, int dy, int dz) {
        int distance = Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz)));
        return distance > 0 && distance <= range;
    }

    @Override
    public boolean breakBlock(BlockPos target) {
        if (!canBreak || target == null || !(owner.getLevel() instanceof ServerLevel level)) return false;
        BlockPos origin = owner.getBlockPos();
        if (!inside(owner.definition().maxRange(), target.getX() - origin.getX(),
                target.getY() - origin.getY(), target.getZ() - origin.getZ()) || !level.hasChunkAt(target)) return false;
        var state = level.getBlockState(target);
        if (state.isAir() || state.getDestroySpeed(level, target) < 0) return false;
        var actor = placer == null ? FakePlayerFactory.getMinecraft(level) : FakePlayerFactory.get(level, placer);
        actor.setPos(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
        if (!level.mayInteract(actor, target)) return false;
        var event = new BlockEvent.BreakEvent(level, target, state, actor);
        if (NeoForge.EVENT_BUS.post(event).isCanceled() || owner.isRemoved() || level.getBlockState(target) != state)
            return false;
        var drops = Block.getDrops(state, level, target, level.getBlockEntity(target), actor, ItemStack.EMPTY);
        if (!MachineItems.dropsFit(owner, drops) || level.getBlockState(target) != state
                || !level.removeBlock(target, false)) return false;
        canBreak = false;
        for (ItemStack stack : drops) {
            // A neighbour update during removal may have changed or even removed the machine.
            ItemStack left = owner.isRemoved() ? stack : owner.inventory().insertOutput(stack);
            if (!left.isEmpty()) Block.popResource(level, target, left);
        }
        return true;
    }

    @Override
    public int collectItems(int radius, boolean voidThem) {
        int range = owner.definition().maxRange();
        if (range < 1 || radius < 0 || radius > range || itemsLeft < 1
                || !(owner.getLevel() instanceof ServerLevel level)) return 0;
        var area = new AABB(owner.getBlockPos()).inflate(radius);
        int before = itemsLeft;
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, area)) {
            if (itemsLeft == 0) break;
            ItemStack stack = entity.getItem();
            if (!entity.isAlive() || stack.isEmpty()) continue;
            ItemStack left = voidThem ? ItemStack.EMPTY : owner.inventory().insertOutput(stack.copy());
            if (left.getCount() == stack.getCount()) continue;
            if (left.isEmpty()) entity.discard();
            else entity.setItem(left);
            itemsLeft--;
        }
        return before - itemsLeft;
    }

    @Override
    public int pushCompressedGas(Direction face, FluidStack stack) {
        if (face == null || stack == null || stack.isEmpty() || !(owner.getLevel() instanceof ServerLevel level))
            return 0;
        BlockPos target = owner.getBlockPos().relative(face);
        if (!level.hasChunkAt(target)) return 0;
        return level.getBlockEntity(target) instanceof GasDrum.Storage drum ? drum.compress(stack) : 0;
    }
}
