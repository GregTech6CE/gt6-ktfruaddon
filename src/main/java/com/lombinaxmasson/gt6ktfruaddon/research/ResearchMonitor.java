package com.lombinaxmasson.gt6ktfruaddon.research;

import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.InteractivePanel;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.PacketReceiver;
import gregtech.api.addon.platform.AddonFluids;
import gregtech.api.addon.platform.AddonTools;
import gregtech.api.addon.platform.MachineBehaviorContext;
import gregtech.api.energy.EnergyType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.fluids.FluidStack;

/** Each placement owns its project selection, prerequisites and per-task progress. */
public final class ResearchMonitor extends BehaviorBase implements InteractivePanel, PacketReceiver {
    @Override
    public void tick(MachineBehaviorContext ctx) {
        FluidStack fluid = ctx.fluids().snapshot(0);
        if (!fluid.isEmpty()) {
            var work = fluidTask(ctx, fluid);
            if (work != null) {
                int amount = (int) Math.min(work.remaining(), fluid.getAmount());
                work.accept(ctx.fluids().drain(0, amount, false).getAmount());
            }
        }
        var project = ResearchProjects.active(ctx.state());
        boolean running = project != null && !project.complete(ctx.state());
        ctx.panel().working(running);
        if (running) {
            double percent = 0;
            for (int i = 0; i < project.tasks().size(); i++)
                percent += (double) ctx.state().getLong(project.field(i)) / project.tasks().get(i).required();
            ctx.panel().setProgress((float) (percent / project.tasks().size()));
        } else ctx.panel().setProgress(project != null && project.id() != 0 ? 1 : 0);
    }

    // EnergyTask and FluidConsumeTaskSimple have no dedicated source station. The controller
    // exposes their exact typed requirements through NeoForge transfer endpoints.
    @Override
    public long receive(MachineBehaviorContext ctx, EnergyType type, long voltage, long packets, boolean execute) {
        long size = Math.abs(voltage);
        if (size <= 0 || packets <= 0) return 0;
        var work = ResearchProjects.find(ctx.state(), "EnergyTask",
                t -> type.equals(EnergyType.of(t.subject())) && size >= t.minimum());
        if (work == null) return 0;
        long accepted = Math.min(packets, Math.ceilDiv(work.remaining(), size));
        if (execute) work.accept(accepted > work.remaining() / size ? work.remaining() : size * accepted);
        return accepted;
    }

    private static ResearchProjects.Work fluidTask(MachineBehaviorContext ctx, FluidStack fluid) {
        return ResearchProjects.find(ctx.state(), "FluidConsumeTaskSimple", t -> {
            var required = AddonFluids.still(t.subject(), 1);
            return required != null && !required.isEmpty() && FluidStack.isSameFluidSameComponents(fluid, required);
        });
    }

    @Override public boolean canFill(MachineBehaviorContext ctx, int tank, FluidStack fluid) {
        return tank == 0 && fluid != null && !fluid.isEmpty() && fluidTask(ctx, fluid) != null;
    }

    @Override public boolean press(MachineBehaviorContext ctx, int id) {
        return ResearchProjects.select(ctx.state(), id);
    }

    @Override public String view(MachineBehaviorContext ctx) {
        var state = ctx.state();
        // Both endpoints have the same catalog. Only send status and counters in declaration order.
        var data = new StringBuilder().append(state.getInt("current_project"));
        for (var project : ResearchProjects.ALL) {
            boolean complete = project.complete(state);
            data.append('|').append(complete ? 2 : project.available(state) ? 1 : 0);
            if (complete) continue;
            for (int i = 0; i < project.tasks().size(); i++) {
                long count = state.getLong(project.field(i));
                if (count > 0) data.append(',').append(i).append('=').append(count);
            }
        }
        return data.toString();
    }

    @Override public String displayView(String snapshot) {
        String[] rows = snapshot.split("\\|");
        var catalog = ResearchProjects.ALL;
        if (rows.length != catalog.size() + 1) return "";
        var done = new java.util.HashSet<Integer>();
        for (int i = 0; i < catalog.size(); i++)
            if (rows[i + 1].equals("2")) done.add(catalog.get(i).id());
        var text = new StringBuilder("projects|").append(rows[0]);
        for (int row = 0; row < catalog.size(); row++) {
            var project = catalog.get(row);
            String[] fields = rows[row + 1].split(",");
            text.append('|').append(project.id()).append(',').append(project.name()).append(',').append(fields[0]);
            for (int id : project.prerequisites())
                if (!done.contains(id)) text.append(',').append(ResearchProjects.byId(id).name());
            long[] counts = new long[project.tasks().size()];
            for (int i = 1; i < fields.length; i++) {
                String[] field = fields[i].split("=");
                counts[Integer.parseInt(field[0])] = Long.parseLong(field[1]);
            }
            for (int i = 0; i < counts.length; i++) {
                var task = project.tasks().get(i);
                long count = done.contains(project.id()) ? task.required() : counts[i];
                text.append(';').append(task.kind()).append(':').append(task.subject())
                        .append(':').append(count).append('/').append(task.required());
                if (task.minimum() > 0) text.append(" ≥").append(task.minimum());
            }
            for (String item : project.unlocks()) text.append(";unlocks:").append(item);
        }
        return text.toString();
    }

    @Override public boolean onUse(MachineBehaviorContext ctx, Player player, InteractionHand hand) {
        if (!AddonTools.isMagnifyingGlass(player.getItemInHand(hand))) return false;
        ResearchNetwork.remember(player.getUUID(), ctx);
        var project = ResearchProjects.active(ctx.state());
        player.displayClientMessage(Component.translatable("gt6ktfruaddon.research.tree",
                project == null ? "" : project.name()), false);
        return true;
    }
}
