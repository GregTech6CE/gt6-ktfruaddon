package com.lombinaxmasson.gt6ktfruaddon.processing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.BulkStorage;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineEntity;
import gregtech.api.addon.platform.AddonItems;
import gregtech.api.addon.platform.AddonTool;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.machine.MachineFace;
import gregtech.api.multiblock.StructureLayout;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** Balances are measured in 1/72 dust units. Keep the same five slot numbers for each material. */
public final class DustStorage extends BehaviorBase implements BulkStorage {
    private static final List<String> FORMS = List.of("blockDust", "dust", "dustSmall", "dustTiny", "dustDiv72");
    private static final int[] UNITS = {648, 72, 18, 8, 1};
    private static final int MAX = 512;
    private final Map<String, Long> balances = new HashMap<>();
    private final Map<String, Integer> masks = new HashMap<>();
    private final List<String> slots = new ArrayList<>();
    private int layers = 1;
    private StructureLayout selected = DustSilo.layout(1);

    private record Dust(String material, int form) {}
    private static Dust dust(ItemStack stack) {
        if (stack.isEmpty() || !stack.getComponentsPatch().isEmpty()) return null;
        var data = AddonItems.composition(stack);
        int form = FORMS.indexOf(data.prefix());
        if (form < 0 || data.units().size() != 1) return null;
        String name = data.units().getFirst().material();
        var canonical = AddonItems.stack(FORMS.get(form), name, 1);
        return canonical != null && ItemStack.isSameItemSameComponents(canonical, stack) ? new Dust(name, form) : null;
    }

    @Override public StructureLayout selectedLayout() { return selected; }
    @Override public void tick(MachineBehaviorContext ctx) {
        ctx.panel().working(ctx.structure().formed() && !balances.isEmpty());
        ctx.panel().setProgress(Math.min(1F, balances.size() / (16F * layers)));
    }

    @Override public boolean onTool(MachineBehaviorContext ctx, AddonTool tool, Player player, InteractionHand hand,
                                    MachineFace face) {
        if (tool != AddonTool.SCREWDRIVER) return false;
        layers = Math.clamp(layers + (player.isShiftKeyDown() ? -1 : 1), 1, 32);
        selected = DustSilo.layout(layers);
        ((MachineEntity) ctx).setChanged();
        report(player);
        return true;
    }

    private void report(Player player) {
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.dust.status", layers, balances.size(), layers * 16), true);
    }

    @Override public boolean onUse(MachineBehaviorContext ctx, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Dust dust = dust(stack);
        if (dust != null && dust.form != 1) {
            int bit = 1 << dust.form;
            int next = masks.getOrDefault(dust.material, 0) ^ bit;
            masks.put(dust.material, next);
            ((MachineEntity) ctx).setChanged();
            player.displayClientMessage(Component.translatable("gt6ktfruaddon.dust.output", stack.getHoverName(),
                    Component.translatable((next & bit) != 0 ? "options.on" : "options.off")), true);
        } else if (dust != null && ctx.structure().formed()) {
            var rest = automation((MachineEntity) ctx).insertItem(0, stack, false);
            if (!player.isCreative()) player.setItemInHand(hand, rest);
            report(player);
        } else report(player);
        return true;
    }

    private int insert(Dust dust, int count, boolean simulate) {
        long stored = balances.getOrDefault(dust.material, 0L);
        if (stored == 0 && balances.size() >= layers * 16) return 0;
        int units = UNITS[dust.form];
        int taken = (int) Math.min(count, (Long.MAX_VALUE - stored) / units);
        if (taken > 0 && !simulate) {
            if (stored == 0) {
                int index = slots.indexOf(null);
                if (index < 0) slots.add(dust.material);
                else slots.set(index, dust.material);
            }
            balances.put(dust.material, stored + (long) taken * units);
        }
        return taken;
    }

    private ItemStack output(int slot, int limit, boolean execute) {
        if (slot <= 0 || limit <= 0) return ItemStack.EMPTY;
        int index = (slot - 1) / FORMS.size(), form = (slot - 1) % FORMS.size();
        String key = index < slots.size() ? slots.get(index) : null;
        if (key == null || (form != 1 && (masks.getOrDefault(key, 0) & (1 << form)) == 0)) return ItemStack.EMPTY;
        long have = balances.getOrDefault(key, 0L);
        int count = (int) Math.min(limit, have / UNITS[form]);
        if (count < 1) return ItemStack.EMPTY;
        var item = AddonItems.stack(FORMS.get(form), key, 1);
        if (item == null || item.isEmpty()) return ItemStack.EMPTY;
        count = Math.min(count, item.getMaxStackSize());
        if (execute) {
            long remaining = have - (long) count * UNITS[form];
            if (remaining == 0) {
                balances.remove(key);
                slots.set(index, null);
            } else balances.put(key, remaining);
        }
        return item.copyWithCount(count);
    }

    @Override public IItemHandler automation(MachineEntity owner) {
        return new IItemHandler() {
            private boolean live() { return !owner.isRemoved() && owner.structure().formed()
                    && owner.structure().cells().size() == (layers + 2) * 15 - 1; }
            @Override public int getSlots() { return 1 + MAX * FORMS.size(); }
            @Override public int getSlotLimit(int slot) { return 64; }
            @Override public ItemStack getStackInSlot(int slot) {
                return live() ? output(slot, 64, false) : ItemStack.EMPTY;
            }
            @Override public boolean isItemValid(int slot, ItemStack stack) { return slot == 0 && dust(stack) != null; }
            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                if (!live() || slot != 0) return stack;
                Dust dust = dust(stack);
                if (dust == null) return stack;
                int taken = insert(dust, stack.getCount(), simulate);
                if (!simulate && taken > 0) owner.setChanged();
                return stack.copyWithCount(stack.getCount() - taken);
            }
            @Override public ItemStack extractItem(int slot, int count, boolean simulate) {
                if (!live()) return ItemStack.EMPTY;
                ItemStack stack = output(slot, count, !simulate);
                if (!simulate && !stack.isEmpty()) owner.setChanged();
                return stack;
            }
        };
    }

    @Override public CompoundTag saveStorage() {
        var tag = new CompoundTag();
        tag.putInt("layers", layers);
        var list = new ListTag();
        for (int index = 0; index < slots.size(); index++) {
            String name = slots.get(index);
            if (name == null) continue;
            var row = new CompoundTag();
            row.putInt("slot", index);
            row.putString("id", name);
            row.putLong("amount", balances.get(name));
            list.add(row);
        }
        tag.put("balances", list);
        var flags = new CompoundTag();
        masks.forEach(flags::putInt);
        tag.put("forms", flags);
        return tag;
    }

    @Override public void loadStorage(CompoundTag tag) {
        layers = Math.clamp(tag.getInt("layers"), 1, 32);
        selected = DustSilo.layout(layers);
        slots.clear();
        balances.clear();
        masks.clear();
        for (Tag value : tag.getList("balances", Tag.TAG_COMPOUND)) {
            var row = (CompoundTag) value;
            String id = row.getString("id");
            long amount = row.getLong("amount");
            int index = row.contains("slot") ? row.getInt("slot") : slots.size();
            if (id.isBlank() || amount < 1 || balances.containsKey(id) || index < 0 || index >= MAX) continue;
            while (slots.size() <= index) slots.add(null);
            if (slots.get(index) != null) continue;
            slots.set(index, id);
            balances.put(id, amount);
        }
        var flags = tag.getCompound("forms");
        for (String id : flags.getAllKeys()) masks.put(id, flags.getInt(id));
    }
}
