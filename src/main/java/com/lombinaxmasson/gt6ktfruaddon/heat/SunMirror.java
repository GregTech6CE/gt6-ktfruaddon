package com.lombinaxmasson.gt6ktfruaddon.heat;

import com.lombinaxmasson.gt6ktfruaddon.core.Gt6ce;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineEntity;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.VisualState;
import gregtech.api.addon.platform.AddonTools;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.energy.EnergyType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Each mirror uses a tier-one USB stick to target a tower in the same dimension. */
public final class SunMirror extends BehaviorBase implements VisualState {
    private final boolean small;

    SunMirror(boolean small) { this.small = small; }

    @Override public CompoundTag visualTag(MachineBehaviorContext context) {
        var tag = new CompoundTag();
        tag.putBoolean("formed", context.structure().formed());
        tag.putBoolean("linked", context.state().getBoolean("linked"));
        tag.putLong("target", context.state().getLong("target"));
        return tag;
    }

    @Override public void readVisualTag(MachineBehaviorContext context, CompoundTag tag) {
        context.state().setBoolean("formed", tag.getBoolean("formed"));
        context.state().setBoolean("linked", tag.getBoolean("linked"));
        context.state().setLong("target", tag.getLong("target"));
    }

    private static final String TARGET = "ktfru.sun_heater";
    private static final String DATA = "gt.usb.data";
    private static final String DIMENSION = "ktfru.dimension";
    private long nextCheck;
    private int rate;

    static int generateRate(long dayTime) {
        int time = Math.floorMod(dayTime, 24000);
        return time > 12000 ? 0 : (int) (160 + 1120 * (1 - (12000 - time) / 12000F));
    }

    private boolean clear(MachineBehaviorContext context) {
        if (!context.level().dimensionType().hasSkyLight()) return false;
        if (small) return context.level().canSeeSky(context.pos().above());
        // The original large mirror checks four blocks, at offsets -1 and 0 along each axis.
        for (int x = -1; x < 1; x++) for (int z = -1; z < 1; z++) {
            var pos = context.pos().offset(x, 3, z);
            if (!context.level().isLoaded(pos) || !context.level().canSeeSky(pos)) return false;
        }
        return true;
    }

    private static MachineEntity tower(MachineBehaviorContext context, BlockPos pos) {
        return context.level().isLoaded(pos) && context.level().getBlockEntity(pos) instanceof MachineEntity machine
                && !machine.isRemoved() && machine.definition().casing().id().equals(HeatMachines.SUN_HEATER) ? machine : null;
    }

    @Override
    public void tick(MachineBehaviorContext context) {
        if (!context.structure().formed() || !context.state().getBoolean("linked")) return;
        var pos = BlockPos.of(context.state().getLong("target"));
        var target = tower(context, pos);
        if (target == null) {
            if (context.level().isLoaded(pos)) context.state().setBoolean("linked", false);
            return;
        }
        long now = context.level().getGameTime();
        if (now >= nextCheck) {
            rate = clear(context) ? generateRate(context.level().getDayTime()) : 0;
            if (small) rate /= 10;
            nextCheck = now + 20;
        }
        if (rate <= 0) return;
        long sent = target.doInject(EnergyType.HU, Direction.DOWN, rate, 1, true);
        if (sent > 0 && context instanceof MachineEntity machine) machine.recordEmission(EnergyType.HU, rate, sent);
        context.panel().working(sent > 0);
    }

    private static boolean stick(ItemStack stack) {
        return !stack.isEmpty() && Gt6ce.id("usb1_stick").equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    private static void report(Player player, BlockPos pos) {
        player.displayClientMessage(pos == null ? Component.translatable("gt6ktfruaddon.sun_mirror.no_target")
                : Component.translatable("gt6ktfruaddon.sun_mirror.target", pos.toShortString()), false);
    }

    static boolean record(MachineBehaviorContext context, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stick(stack)) return false;
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        long now = context.level().getGameTime();
        var state = context.state();
        if (tag.contains(DATA) && (!player.getStringUUID().equals(state.getString("confirmPlayer"))
                || now >= state.getLong("confirmUntil"))) {
            state.setString("confirmPlayer", player.getStringUUID());
            state.setLong("confirmUntil", now + 60);
            player.displayClientMessage(Component.translatable("gt6ktfruaddon.sun_mirror.confirm"), false);
            return true;
        }
        state.setLong("confirmUntil", 0);
        var data = new CompoundTag();
        data.putLong(TARGET, context.pos().asLong());
        data.putString(DIMENSION, context.level().dimension().location().toString());
        CustomData.update(DataComponents.CUSTOM_DATA, stack, nbt -> {
            nbt.putByte("gt.usb.tier", (byte) 1);
            nbt.put(DATA, data);
        });
        report(player, context.pos());
        return true;
    }

    @Override
    public boolean onUse(MachineBehaviorContext context, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        var state = context.state();
        if (stick(stack)) {
            var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getCompound(DATA);
            BlockPos target = BlockPos.of(data.getLong(TARGET));
            if (!data.contains(TARGET) || !context.level().dimension().location().toString().equals(data.getString(DIMENSION))
                    || tower(context, target) == null) {
                report(player, null);
                return true;
            }
            state.setLong("target", target.asLong());
            state.setBoolean("linked", true);
            nextCheck = 0;
        } else if (!AddonTools.isMagnifyingGlass(stack)) return false;
        report(player, state.getBoolean("linked") ? BlockPos.of(state.getLong("target")) : null);
        return true;
    }
}
