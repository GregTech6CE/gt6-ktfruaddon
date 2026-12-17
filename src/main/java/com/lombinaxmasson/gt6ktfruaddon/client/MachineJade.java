package com.lombinaxmasson.gt6ktfruaddon.client;

import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineBlock;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/** Optional Jade integration. The server sends only public readings, never the machine inventory or research NBT. */
@WailaPlugin
public final class MachineJade implements IWailaPlugin {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Ktfru.MODID, "meter");

    @Override public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(new Readings(), MachineEntity.class);
    }

    @Override public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(new Display(), MachineBlock.class);
    }

    private static final class Readings implements IServerDataProvider<BlockAccessor> {
        @Override public ResourceLocation getUid() { return ID; }

        @Override public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (!(accessor.getBlockEntity() instanceof MachineEntity machine)) return;
            var panel = new CompoundTag();
            panel.putString("state", machine.operatingState());
            panel.putInt("progress", Math.round(machine.panel().progress() * 100));
            var flows = new ListTag();
            machine.readings().forEach((packet, count) -> {
                var row = new CompoundTag();
                row.putBoolean("out", packet.output());
                row.putString("type", packet.type());
                row.putLong("size", packet.size());
                row.putLong("count", count);
                flows.add(row);
            });
            panel.put("flows", flows);
            data.put(Ktfru.MODID, panel);
        }
    }

    private static final class Display implements IBlockComponentProvider {
        @Override public ResourceLocation getUid() { return ID; }

        @Override public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            var panel = accessor.getServerData().getCompound(Ktfru.MODID);
            if (panel.isEmpty()) return;
            var label = Component.translatable("gt6ktfruaddon.meter." + panel.getString("state"));
            int progress = panel.getInt("progress");
            if (progress > 0) label.append(" · " + progress + "%");
            tooltip.add(label);
            var flows = panel.getList("flows", Tag.TAG_COMPOUND);
            for (int i = 0; i < flows.size(); i++) {
                var flow = flows.getCompound(i);
                tooltip.add(Component.literal((flow.getBoolean("out") ? "↑ " : "↓ ") + flow.getLong("count")
                        + " × " + flow.getLong("size") + " " + flow.getString("type") + "/t"));
            }
        }
    }
}
