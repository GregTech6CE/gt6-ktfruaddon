package com.lombinaxmasson.gt6ktfruaddon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.zip.ZipFile;

import org.junit.jupiter.api.Test;

import gregtech.api.addon.machine.AddonMachine;
import com.lombinaxmasson.gt6ktfruaddon.core.machine.MachineSpec;
import gregtech.api.multiblock.CellMatch;
import gregtech.api.addon.machine.CompressedGasTankDeclaration;
import gregtech.api.addon.machine.FuelGenerator;
import gregtech.api.multiblock.LayoutCell;
import gregtech.api.addon.machine.LayoutPart;
import gregtech.api.addon.machine.MultiblockMachine;
import gregtech.api.addon.recipe.RecipeMachine;
import gregtech.api.addon.recipe.RecipeTable;
import gregtech.api.multiblock.StructureLayout;
import gregtech.api.addon.platform.MachineBehavior;
import com.lombinaxmasson.gt6ktfruaddon.core.behavior.BehaviorBase;
import com.lombinaxmasson.gt6ktfruaddon.registry.Features;

/**
 * What GT6CE checks only at game start, checked here on the plain JVM: the SDK builders validate
 * in {@code build()}, and these tests cover the rules that span several declarations.
 */
class MachineContractTest {
    @Test
    void declarationsBuild() {
        assertFalse(Declarations.machines().isEmpty(), "no machines declared");
        assertFalse(Declarations.recipeTables().isEmpty(), "no recipe tables declared");
        assertFalse(Declarations.layouts().isEmpty(), "no structure layouts declared");
        assertFalse(Declarations.parts().isEmpty(), "no layout parts declared");
    }

    @Test
    void blockIdsAreUnique() {
        Map<String, String> owner = new HashMap<>();
        List<String> clashes = new ArrayList<>();
        for (AddonMachine machine : Declarations.machines()) {
            claim(owner, clashes, machine.casing().id(), "a machine");
        }
        for (LayoutPart part : Declarations.parts()) {
            claim(owner, clashes, part.name(), "a layout part");
        }
        for (CompressedGasTankDeclaration tank : Declarations.gasTanks()) {
            claim(owner, clashes, tank.id(), "a gas drum");
        }
        for (String id : Features.get().derivedBlockIds()) {
            claim(owner, clashes, id, "a pipe");
        }
        assertEquals(List.of(), clashes);
    }

    /** GT6CE rejects a machine type whose blocks disagree; its signature includes the main energy type. */
    @Test
    void machinesOfOneTypeAgreeOnTheMainEnergyType() {
        Map<String, Set<String>> energyByType = new TreeMap<>();
        for (AddonMachine machine : Declarations.machines()) {
            String energy = mainEnergyType(machine);
            if (energy != null) {
                energyByType.computeIfAbsent(typeOf(machine), type -> new TreeSet<>()).add(energy);
            }
        }
        List<String> mixed = energyByType.entrySet().stream()
                .filter(entry -> entry.getValue().size() > 1)
                .map(entry -> entry.getKey() + " mixes " + entry.getValue())
                .toList();
        assertEquals(List.of(), mixed);
    }

    @Test
    void localDefinitionsAndTheFactoryAgree() {
        Set<String> used = Declarations.machines().stream()
                .filter(machine -> machine instanceof MachineSpec)
                .map(MachineContractTest::typeOf)
                .collect(Collectors.toCollection(TreeSet::new));
        Set<String> listed = new TreeSet<>(Features.get().machineTypes());
        assertEquals(Set.of(), difference(used, listed), "behavior machine types the factory does not list");
        assertEquals(Set.of(), difference(listed, used), "factory types that no behavior machine uses");
    }

    @Test
    void hostAndLocalRegistriesPartitionEveryMachineExactlyOnce() {
        var features = Features.get();
        var ids = new TreeSet<String>();
        for (var declaration : Declarations.boundMachines()) {
            var controller = declaration instanceof MultiblockMachine multi ? multi.controller() : declaration;
            assertTrue(controller instanceof RecipeMachine || controller instanceof FuelGenerator);
            ids.add(controller.casing().id());
        }
        for (var entry : features.localMachines().entrySet()) {
            var spec = entry.getKey();
            ids.add(spec.casing().id());
            assertEquals("be_" + spec.casing().id().replace('/', '_'), spec.blockEntityPath());
            if (entry.getValue() != null) assertEquals(spec.casing().machineType(), entry.getValue().name());
        }
        assertEquals(Declarations.machines().size(), ids.size());
        assertEquals(ids.size(), features.localMachines().size() + Declarations.boundMachines().size());
    }

    @Test
    void factoryBuildsABehaviorForEveryListedType() {
        List<String> failures = new ArrayList<>();
        for (String type : new TreeSet<>(Features.get().machineTypes())) {
            try {
                assertNotNull(Features.get().createBehavior(type), "null behavior");
            } catch (Throwable problem) {
                failures.add(type + ": " + problem);
            }
        }
        assertEquals(List.of(), failures);
    }

    /** The base answers the two checks that most behaviors leave out, so a behavior without it is a slip. */
    @Test
    void everyBehaviorExtendsTheAddonBase() {
        List<String> others = new ArrayList<>();
        for (String type : new TreeSet<>(Features.get().machineTypes())) {
            MachineBehavior behavior = Features.get().createBehavior(type);
            if (!(behavior instanceof BehaviorBase)) others.add(type + ": " + behavior.getClass().getName());
        }
        assertEquals(List.of(), others);
    }

    @Test
    void factoryRejectsUnknownTypes() {
        assertThrows(IllegalArgumentException.class,
                () -> Features.get().createBehavior("no_such_machine"));
    }

    @Test
    void recipeTableNamesAreUnique() {
        Set<String> seen = new TreeSet<>();
        List<String> duplicates = new ArrayList<>();
        for (RecipeTable table : Declarations.recipeTables()) {
            if (!seen.add(table.name())) duplicates.add(table.name());
        }
        assertEquals(List.of(), duplicates);
    }

    @Test
    void machinesUseDeclaredOrBuiltInRecipeMaps() {
        Set<String> declared = Declarations.recipeTables().stream()
                .map(RecipeTable::name)
                .collect(Collectors.toCollection(TreeSet::new));
        List<String> unknown = new ArrayList<>();
        for (AddonMachine machine : Declarations.machines()) {
            String id = machine.casing().id();
            switch (machine) {
                case RecipeMachine recipe -> checkMap(unknown, declared, id, recipe.recipeMap());
                case FuelGenerator fuel -> checkMap(unknown, declared, id, fuel.fuelMap());
                case MachineSpec behavior ->
                        behavior.recipeMaps().forEach(map -> checkMap(unknown, declared, id, map));
                default -> {}
            }
        }
        assertEquals(List.of(), unknown);
    }

    @Test
    void largeRecipeMachinesHaveALayoutNamedAfterTheirType() {
        Set<String> layoutNames = layoutNames();
        List<String> missing = Declarations.machines().stream()
                .filter(machine -> machine instanceof RecipeMachine recipe && recipe.largeRecipe())
                .map(MachineContractTest::typeOf)
                .filter(type -> !layoutNames.contains(type))
                .distinct()
                .sorted()
                .toList();
        assertEquals(List.of(), missing);
    }

    /** The contributor must bind every declared layout and every multiblock controller, not just list them. */
    @Test
    void boundDeclarationsCoverEveryLayoutAndMultiblockController() {
        Set<String> bound = Declarations.boundMachines().stream()
                .filter(declaration -> declaration instanceof MultiblockMachine)
                .map(declaration -> ((MultiblockMachine) declaration).structure().name())
                .collect(Collectors.toCollection(TreeSet::new));
        Features.get().localMachines().values().stream().filter(java.util.Objects::nonNull)
                .map(StructureLayout::name).forEach(bound::add);
        Set<String> declared = Declarations.layouts().stream()
                .map(StructureLayout::name)
                .collect(Collectors.toCollection(TreeSet::new));
        assertEquals(Set.of(), difference(declared, bound), "layouts bound to no controller");

        List<String> unbound = Declarations.boundMachines().stream()
                .filter(declaration -> !(declaration instanceof MultiblockMachine))
                .filter(declaration -> declaration instanceof RecipeMachine recipe && recipe.largeRecipe()
                        || declaration instanceof FuelGenerator fuel && fuel.multi())
                .map(declaration -> declaration.casing().machineType())
                .distinct()
                .sorted()
                .toList();
        assertEquals(List.of(), unbound, "multiblock controllers without a structure");
    }

    @Test
    void layoutNamesAreUniqueAndBelongToAMachineType() {
        List<String> names = Declarations.layouts().stream().map(StructureLayout::name).toList();
        List<String> duplicates = new ArrayList<>();
        Set<String> seen = new TreeSet<>();
        for (String name : names) {
            if (!seen.add(name)) duplicates.add(name);
        }
        assertEquals(List.of(), duplicates, "duplicate layout names");

        Set<String> types = Declarations.machines().stream()
                .map(MachineContractTest::typeOf)
                .collect(Collectors.toCollection(TreeSet::new));
        List<String> stale = names.stream().filter(name -> !types.contains(name)).sorted().toList();
        assertEquals(List.of(), stale, "layouts that no machine type uses");
    }

    /** GT6CE reports an unknown part only when the game registers the layout. */
    @Test
    void layoutsOnlyReferenceKnownParts() throws IOException {
        Set<String> known = builtInBlockNames();
        Declarations.parts().forEach(part -> known.add(part.name()));
        Declarations.machines().stream().filter(MachineSpec.class::isInstance)
                .forEach(machine -> known.add(machine.casing().id()));
        Set<String> referenced = new TreeSet<>();
        for (StructureLayout layout : Declarations.layouts()) {
            for (LayoutCell cell : layout.cells()) {
                collectParts(cell.match(), referenced);
            }
        }
        assertEquals(Set.of(), difference(referenced, known), "layout cells naming a part nobody declares");
    }

    static String typeOf(AddonMachine machine) {
        String type = machine.casing().machineType();
        return type != null ? type : machine.casing().id();
    }

    private static String mainEnergyType(AddonMachine machine) {
        return switch (machine) {
            case RecipeMachine recipe -> recipe.energy().type().name();
            case MachineSpec behavior -> behavior.energy() == null ? null : behavior.energy().type().name();
            case FuelGenerator fuel -> fuel.output().type().name();
            default -> null;
        };
    }

    private static void claim(Map<String, String> owner, List<String> clashes, String id, String what) {
        String previous = owner.putIfAbsent(id, what);
        if (previous != null) clashes.add(id + " is declared as " + previous + " and as " + what);
    }

    private static void checkMap(List<String> unknown, Set<String> declared, String machine, String map) {
        if (map != null && !declared.contains(map) && !map.startsWith("gt.recipe.")) {
            unknown.add(machine + " -> " + map);
        }
    }

    private static Set<String> layoutNames() {
        return Declarations.layouts().stream()
                .map(StructureLayout::name)
                .collect(Collectors.toCollection(TreeSet::new));
    }

    private static Set<String> difference(Set<String> left, Set<String> right) {
        Set<String> result = new TreeSet<>(left);
        result.removeAll(right);
        return result;
    }

    private static void collectParts(CellMatch match, Set<String> out) {
        if (match instanceof CellMatch.Part part) {
            out.add(part.name());
        } else if (match instanceof CellMatch.OneOf oneOf) {
            oneOf.members().forEach(member -> collectParts(member, out));
        }
    }

    /**
     * GT6CE's own block names, read from the block translation keys in the runtime jar that
     * tools/build-gt6ce.ps1 builds. The generated lang file lists one key per line.
     */
    private static Set<String> builtInBlockNames() throws IOException {
        String prefix = "block.gt6ce.";
        Set<String> names = new TreeSet<>();
        try (ZipFile jar = new ZipFile(Path.of("libs", "gt6ce", "gt6ce-1.21.1-neoforge.jar").toFile())) {
            var entry = jar.getEntry("assets/gt6ce/lang/en_us.json");
            if (entry == null) throw new IOException("No en_us.json in the GT6CE jar");
            try (var reader = new BufferedReader(
                    new InputStreamReader(jar.getInputStream(entry), StandardCharsets.UTF_8))) {
                for (String raw : (Iterable<String>) reader.lines()::iterator) {
                    String line = raw.trim();
                    if (!line.startsWith('"' + prefix)) continue;
                    int end = line.indexOf('"', prefix.length() + 1);
                    if (end > 0) names.add(line.substring(prefix.length() + 1, end));
                }
            }
        }
        return names;
    }
}
