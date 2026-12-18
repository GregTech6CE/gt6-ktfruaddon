package com.lombinaxmasson.gt6ktfruaddon.heat;

import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.VariableLayout;
import gregtech.api.addon.platform.AddonTools;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.energy.EnergyType;
import gregtech.api.machine.MachineFace;
import gregtech.api.multiblock.StructureLayout;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

/** Two steel layers, up to fourteen absorber rings, then the movable heat pipe cap. */
public final class SunHeater extends Heater implements VariableLayout {
    static final long PER_LAYER = 256;
    static final int MAX_LAYERS = 14;
    private static final ResourceLocation ABSORBER = ResourceLocation.fromNamespaceAndPath(Ktfru.MODID, "sunlight_absorber");
    private int layers;
    private StructureLayout tower;

    @Override
    public StructureLayout selectedLayout(MachineBehaviorContext context) {
        int height = 1;
        while (height < MAX_LAYERS) {
            var pos = context.pos().above(height + 1);
            if (!context.level().isLoaded(pos) || !ABSORBER.equals(
                    BuiltInRegistries.BLOCK.getKey(context.level().getBlockState(pos).getBlock()))) break;
            height++;
        }
        if (layers != height) {
            layers = height;
            tower = HeatLayouts.sunHeater(HeatMachines.SUN_HEATER, layers);
        }
        return tower;
    }

    @Override
    public void tick(MachineBehaviorContext context) {
        if (!context.structure().formed()) return;
        context.energy().setMainCapacity(capacity(layers));
        long max = layers * PER_LAYER;
        output(context, emitRate(context.energy().mainStored(), layers), max * 36, 9);
    }

    @Override
    public boolean acceptsEnergy(MachineBehaviorContext context, EnergyType type, MachineFace face, long size, long amount) {
        return context.structure().formed() && EnergyType.HU.equals(type) && face == MachineFace.BOTTOM;
    }

    @Override
    public boolean onUse(MachineBehaviorContext context, Player player, InteractionHand hand) {
        if (SunMirror.record(context, player, hand)) return true;
        if (!AddonTools.isMagnifyingGlass(player.getItemInHand(hand))) return false;
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.sun_heater.heat",
                context.energy().mainStored(), context.state().getLong("rate")), false);
        return true;
    }

    static long capacity(int layers) {
        return 5_000_000L * layers + 10_000_000;
    }

    static long emitRate(long stored, int layers) {
        long hot = capacity(layers) / 5;
        return Math.min(stored, hot) * PER_LAYER * layers / hot;
    }
}
