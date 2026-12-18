package com.lombinaxmasson.gt6ktfruaddon.core.machine;

import java.util.ArrayList;
import java.util.List;

import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.layout.GuiGrid;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Shared inventory and server-authoritative panel for the addon's own machine blocks. */
public final class MachineMenu extends AbstractContainerMenu {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Ktfru.MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> TYPE =
            MENUS.register("machine", () -> IMenuTypeExtension.create(MachineMenu::openClient));

    private final MachineEntity machine;
    private final Player viewer;
    private final int machineSlots;
    private Panel panel;
    private String displayView = "";

    public static void register(IEventBus bus) {
        MENUS.register(bus);
        bus.addListener(MachineMenu::registerPanel);
    }

    private static void registerPanel(RegisterPayloadHandlersEvent event) {
        event.registrar("2").playToClient(Panel.TYPE, Panel.CODEC, (update, context) -> {
            if (context.player().containerMenu instanceof MachineMenu menu
                    && menu.containerId == update.id && menu.definition().fluids().size() == update.tanks.size()) {
                if ((menu.panel == null || !menu.panel.view.equals(update.view))
                        && menu.machine.behavior() instanceof InteractivePanel ui) {
                    menu.displayView = ui.displayView(update.view);
                }
                menu.panel = update;
                // Client-side insertion checks must see the same seals as the button display.
                for (int i = 0; i < menu.definition().toggles().size(); i++)
                    menu.machine.panel().setToggle(i, menu.toggle(i));
            }
        });
    }

    private static MachineMenu openClient(int id, Inventory inventory, RegistryFriendlyByteBuf data) {
        var pos = data.readBlockPos();
        // The world may already contain a different block when the opening packet arrives.
        // Keep a detached inventory with the exact layout the server is about to synchronize.
        var block = (MachineBlock) BuiltInRegistries.BLOCK.get(data.readResourceLocation());
        var state = block.defaultBlockState().setValue(MachineBlock.FACING, data.readEnum(Direction.class));
        return new MachineMenu(id, inventory, block.newBlockEntity(pos, state));
    }

    public MachineMenu(int id, Inventory inventory, MachineEntity machine) {
        super(TYPE.get(), id);
        this.machine = machine;
        viewer = inventory.player;
        machineSlots = definition().items().size();
        var items = machine.menuItems();
        for (int i = 0; i < machineSlots; i++) {
            var slot = definition().items().get(i);
            addSlot(new SlotItemHandler(items, i, slot.x(), slot.y()) {
                @Override
                public void setChanged() {
                    super.setChanged();
                    if (!viewer.level().isClientSide) machine.setChanged();
                }
            });
        }
        for (int i = 0; i < 36; i++) {
            int x = GuiGrid.LEFT + i % 9 * GuiGrid.SLOT_PITCH;
            int y = i < 27 ? 84 + i / 9 * GuiGrid.SLOT_PITCH : 142;
            addSlot(new Slot(inventory, (i + 9) % 36, x, y));
        }
    }

    public MachineSpec definition() { return machine.definition(); }
    public String view() { return displayView; }
    public long stored() { return panel == null ? 0 : panel.stored; }
    public long capacity() { return panel == null ? 0 : panel.capacity; }
    public float progress() { return panel == null ? 0 : panel.progress; }
    public boolean toggle(int index) { return panel != null && (panel.toggles & (1 << index)) != 0; }
    public FluidStack tank(int index) { return panel == null ? FluidStack.EMPTY : panel.tanks.get(index); }

    @Override
    public boolean stillValid(Player player) {
        return player == viewer && (player.level().isClientSide || player.level() == machine.getLevel()
                && Container.stillValidBlockEntity(machine, player));
    }

    @Override
    public boolean clickMenuButton(Player player, int index) {
        if (player.level().isClientSide || !stillValid(player) || player.isSpectator() || index < 0) return false;
        if (machine.behavior() instanceof InteractivePanel ui) return ui.press(machine, index);
        if (index >= definition().toggles().size()) return false;
        machine.flipToggle(index);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot source = slots.get(index);
        if (!source.hasItem() || !source.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = source.getItem();
        ItemStack original = stack.copy();
        if (index < machineSlots) {
            if (!moveItemStackTo(stack, machineSlots, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            // Vanilla merges stacks before checking mayPlace. Check it even for occupied output slots.
            insertIntoMachine(stack, true);
            insertIntoMachine(stack, false);
            if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        }
        source.setByPlayer(stack.isEmpty() ? ItemStack.EMPTY : stack);
        source.onTake(player, stack);
        return original;
    }

    private void insertIntoMachine(ItemStack stack, boolean merge) {
        for (int i = 0; i < machineSlots && !stack.isEmpty(); i++) {
            Slot target = slots.get(i);
            if (target.hasItem() == merge) target.safeInsert(stack);
        }
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (!(viewer instanceof ServerPlayer player) || player.containerMenu != this) return;
        int toggles = 0;
        for (int i = 0; i < definition().toggles().size(); i++)
            if (machine.panel().toggle(i)) toggles |= 1 << i;
        var tanks = new ArrayList<FluidStack>(definition().fluids().size());
        for (int i = 0; i < definition().fluids().size(); i++) tanks.add(machine.fluids().snapshot(i));
        var next = new Panel(containerId, machine.energy().mainStored(), machine.bufferCapacity(),
                machine.panel().progress(), toggles, tanks,
                machine.behavior() instanceof InteractivePanel ui ? ui.view(machine) : "");
        if (panel == null || !panel.matches(next)) {
            panel = next;
            PacketDistributor.sendToPlayer(player, next);
        }
    }

    private record Contents(List<FluidStack> tanks, String view) {
        static final StreamCodec<RegistryFriendlyByteBuf, Contents> CODEC = StreamCodec.composite(
                FluidStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list(12)), Contents::tanks,
                ByteBufCodecs.STRING_UTF8, Contents::view, Contents::new);
    }

    /** A single snapshot keeps long energy values and fluid components intact across the network. */
    private record Panel(int id, long stored, long capacity, float progress, int toggles,
                         List<FluidStack> tanks, String view) implements CustomPacketPayload {
        static final Type<Panel> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Ktfru.MODID, "machine_panel"));
        static final StreamCodec<RegistryFriendlyByteBuf, Panel> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Panel::id,
                ByteBufCodecs.VAR_LONG, Panel::stored,
                ByteBufCodecs.VAR_LONG, Panel::capacity,
                ByteBufCodecs.FLOAT, Panel::progress,
                ByteBufCodecs.VAR_INT, Panel::toggles,
                Contents.CODEC, p -> new Contents(p.tanks, p.view),
                (id, stored, capacity, progress, toggles, contents) ->
                        new Panel(id, stored, capacity, progress, toggles, contents.tanks, contents.view));

        @Override public Type<Panel> type() { return TYPE; }

        boolean matches(Panel other) {
            if (!view.equals(other.view) || stored != other.stored || capacity != other.capacity || progress != other.progress
                    || toggles != other.toggles) return false;
            for (int i = 0; i < tanks.size(); i++)
                if (!FluidStack.matches(tanks.get(i), other.tanks.get(i))) return false;
            return true;
        }
    }
}
