package com.lombinaxmasson.gt6ktfruaddon;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.lombinaxmasson.gt6ktfruaddon.registry.Features;

/** Exports actual declaration ids for the offline documentation report; no game bootstrap. */
public final class DocumentationInventory {
    private DocumentationInventory() {}

    public static void main(String[] args) throws Exception {
        Path target = Path.of(args[0]);
        Files.createDirectories(target.getParent());
        Files.write(target, Features.get().blockIds().stream().sorted().toList(), StandardCharsets.UTF_8);
        var features = Features.get();
        var local = features.localMachines();
        System.out.printf("Local machines %d, controllers %d, types %d, host machines %d, drums %d%n",
                local.size(), local.values().stream().filter(java.util.Objects::nonNull).count(),
                features.machineTypes().size(), features.boundMachines().size(), features.gasTanks().size());
        Files.write(target.resolveSibling("local-block-ids.txt"), java.util.stream.Stream.concat(
                local.keySet().stream().map(spec -> spec.casing().id()),
                features.gasTanks().stream().map(drum -> drum.id())).sorted().toList(), StandardCharsets.UTF_8);
    }
}
