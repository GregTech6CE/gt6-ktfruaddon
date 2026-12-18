package com.lombinaxmasson.gt6ktfruaddon.research;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import com.google.gson.Gson;
import com.lombinaxmasson.gt6ktfruaddon.Ktfru;
import gregtech.api.addon.platform.AddonItems;
import gregtech.api.addon.platform.BehaviorState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** The printed metadata number identifies a project independently of declaration order. */
final class ResearchProjects {
    record Catalog(List<Project> projects) {}
    record Task(String kind, String subject, long required, long minimum) {
        boolean matches(ItemStack stack) {
            return !stack.isEmpty() && !subject.startsWith("?") && itemId(subject).equals(id(stack));
        }
    }
    record Project(int id, String key, String name, List<Integer> prerequisites,
                   List<Task> tasks, List<String> unlocks) {
        boolean complete(BehaviorState state) {
            return id == 0 || state.getBoolean("completed." + id);
        }

        boolean available(BehaviorState state) {
            for (int before : prerequisites) if (!byId(before).complete(state)) return false;
            return true;
        }

        boolean grants(String item) {
            return unlocks.stream().anyMatch(s -> !s.startsWith("?") && itemId(s).equals(item));
        }

        String field(int index) { return "task." + id + "." + index; }
    }

    record Work(BehaviorState state, Project project, int index) {
        Task task() { return project.tasks.get(index); }
        long progress() { return state.getLong(project.field(index)); }
        long remaining() { return task().required - progress(); }
        long accept(long amount) {
            if (amount <= 0 || active(state) != project || project.complete(state)) return 0;
            long used = Math.min(remaining(), amount);
            if (used <= 0) return 0;
            state.setLong(project.field(index), progress() + used);
            for (int i = 0; i < project.tasks.size(); i++)
                if (state.getLong(project.field(i)) < project.tasks.get(i).required) return used;
            state.setBoolean("completed." + project.id, true);
            return used;
        }
    }

    static final List<Project> ALL = load();
    private static List<Project> load() {
        var in = ResearchProjects.class.getResourceAsStream("/data/" + Ktfru.MODID + "/research/projects.json");
        try (var reader = new InputStreamReader(Objects.requireNonNull(in), StandardCharsets.UTF_8)) {
            return List.copyOf(new Gson().fromJson(reader, Catalog.class).projects);
        } catch (IOException e) {
            throw new IllegalStateException("Reading research tree", e);
        }
    }

    static Project byId(int id) {
        for (var project : ALL) if (project.id == id) return project;
        return null;
    }

    static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    static String itemId(String descriptor) {
        int split = descriptor.indexOf('/');
        if (split < 0) return descriptor;
        var item = AddonItems.stack(descriptor.substring(0, split), descriptor.substring(split + 1));
        return item.isEmpty() ? "" : id(item);
    }

    static Project active(BehaviorState state) {
        var project = byId(state.getInt("current_project"));
        return project != null && project.available(state) ? project : null;
    }

    static boolean select(BehaviorState state, int id) {
        var project = byId(id);
        if (project == null || project.complete(state) || !project.available(state)) return false;
        state.setInt("current_project", id);
        return true;
    }

    static Work find(BehaviorState state, String kind, java.util.function.Predicate<Task> matches) {
        if (state == null) return null;
        var project = active(state);
        if (project == null || project.complete(state)) return null;
        for (int i = 0; i < project.tasks.size(); i++) {
            var task = project.tasks.get(i);
            if (!task.kind.equals(kind) || !matches.test(task)) continue;
            Work work = new Work(state, project, i);
            if (work.remaining() > 0) return work;
        }
        return null;
    }

    static boolean onlineGrants(BehaviorState state, String id) {
        if (state == null || id.isEmpty()) return false;
        // ResearchDatabaseOnline tests isUnlocked (prerequisites met), not isCompleted.
        if (Arrays.asList(state.getString("tree").split(",")).contains(id)) return true;
        for (var project : ALL) if (project.available(state) && project.grants(id)) return true;
        return false;
    }

    static Project print(ItemStack stack) {
        if (stack.isEmpty()) return null;
        String path = id(stack);
        String prefix = Ktfru.MODID + ":tech_research_data";
        if (!path.startsWith(prefix) || !path.substring(prefix.length()).matches("[0-9]{1,2}")) return null;
        return byId(Integer.parseInt(path.substring(prefix.length())));
    }

    static ItemStack printed(Project project) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(Ktfru.MODID,
                "tech_research_data" + project.id)).getDefaultInstance();
    }

    private ResearchProjects() {}
}
