package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import gregtech.api.addon.platform.BehaviorState;
import gregtech.api.addon.platform.MachinePanel;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/** Preserve the original typed gt.behavior tables and panel NBT across the controller migration. */
final class MachineState implements BehaviorState, MachinePanel {
    private final Runnable changed;
    private final int toggleCount;
    private final int defaults;
    private final Map<String, ItemStack> items = new HashMap<>();
    private CompoundTag data = new CompoundTag();
    private int toggles;
    private int progress;
    private boolean working;

    MachineState(MachineSpec spec, Runnable changed) {
        this.changed = changed;
        toggleCount = spec.toggles().size();
        for (int i = 0; i < toggleCount; i++) if (spec.toggles().get(i).initiallyOn()) toggles |= 1 << i;
        defaults = toggles;
    }

    private CompoundTag table(String group) {
        if (!data.contains(group, Tag.TAG_COMPOUND)) data.put(group, new CompoundTag());
        return data.getCompound(group);
    }

    @Override public int getInt(String key) { return table("i").getInt(key); }
    @Override public long getLong(String key) { return table("l").getLong(key); }
    @Override public boolean getBoolean(String key) { return table("b").getBoolean(key); }
    @Override public String getString(String key) { return table("s").getString(key); }
    @Override public ItemStack item(String key) { return items.getOrDefault(key, ItemStack.EMPTY).copy(); }

    @Override public void setInt(String key, int value) {
        if (getInt(key) == value) return;
        table("i").putInt(key, value);
        changed.run();
    }

    @Override public void setLong(String key, long value) {
        if (getLong(key) == value) return;
        table("l").putLong(key, value);
        changed.run();
    }

    @Override public void setBoolean(String key, boolean value) {
        if (getBoolean(key) == value) return;
        table("b").putBoolean(key, value);
        changed.run();
    }

    @Override public void setString(String key, String value) {
        if (getString(key).equals(value)) return;
        table("s").putString(key, value);
        changed.run();
    }

    @Override public void setItem(String key, ItemStack stack) {
        if (stack == null || stack.isEmpty()) items.remove(key);
        else items.put(key, stack.copy());
        changed.run();
    }

    void dropItems(Consumer<ItemStack> drop) {
        items.values().forEach(drop);
        items.clear();
    }

    @Override public boolean toggle(int index) { return (toggles & 1 << index) != 0; }
    @Override public void setToggle(int index, boolean on) {
        if (index < 0 || index >= toggleCount) throw new IllegalArgumentException("toggle " + index);
        if (toggle(index) == on) return;
        toggles ^= 1 << index;
        changed.run();
    }

    @Override public float progress() { return progress / 1000f; }
    @Override public void setProgress(float fraction) {
        int next = Math.round(Math.clamp(fraction, 0f, 1f) * 1000);
        if (next == progress) return;
        progress = next;
        changed.run();
    }

    @Override public void working(boolean value) { working = value; }
    boolean working() { return working; }

    void save(CompoundTag tag, HolderLookup.Provider lookup) {
        CompoundTag saved = data.copy();
        CompoundTag stacks = new CompoundTag();
        items.forEach((key, stack) -> stacks.put(key, stack.save(lookup)));
        saved.put("t", stacks);
        tag.put("gt.behavior", saved);
        tag.putInt("gt.toggles", toggles);
        tag.putInt("gt.progress", progress);
    }

    void load(CompoundTag tag, HolderLookup.Provider lookup) {
        data = tag.getCompound("gt.behavior").copy();
        items.clear();
        CompoundTag stacks = data.getCompound("t");
        for (String key : stacks.getAllKeys())
            ItemStack.parse(lookup, stacks.getCompound(key)).ifPresent(stack -> items.put(key, stack));
        data.remove("t");
        toggles = tag.contains("gt.toggles") ? tag.getInt("gt.toggles") : defaults;
        progress = Math.clamp(tag.getInt("gt.progress"), 0, 1000);
    }
}
