package com.lombinaxmasson.gt6ktfruaddon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

class CraftingRecipeTest {
    private static final String ROOT = "data/" + Resources.NAMESPACE + "/recipe/";
    private static final Map<String, String> TOOLS = Map.of(
            "c", "crowbar", "d", "screwdriver", "f", "file", "h", "hammer",
            "s", "saw", "w", "wrench", "x", "wire_cutter");

    private static Path recipes() throws URISyntaxException {
        return Path.of(CraftingRecipeTest.class.getResource("/" + ROOT).toURI());
    }

    private static JsonObject read(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file)).getAsJsonObject();
    }

    @Test
    void generatedRecipesHaveSourceAndCompleteKeys() throws Exception {
        try (var files = Files.list(recipes())) {
            for (var file : files.filter(path -> path.toString().endsWith(".json")).toList()) {
                var recipe = read(file);
                String id = file.getFileName().toString();
                assertTrue(recipe.get("_source").getAsString().matches("kTFRUAddon [0-9a-f]+ \\w+\\.java:\\d+.*"), id);
                assertEquals("gt6ce:tool_shaped", recipe.get("type").getAsString(), id);
                assertFalse(recipe.get("allow_mirror").getAsBoolean(), id);
                assertFalse(recipe.toString().contains("minecraft:iron_block"), id);
                assertFalse(recipe.toString().contains("stainless_steel_wall"), id);
                var shape = recipe.getAsJsonArray("pattern");
                assertTrue(shape.size() > 0 && shape.size() <= 3, id);
                int width = shape.get(0).getAsString().length();
                assertTrue(width > 0 && width <= 3, id);
                Set<String> keys = new HashSet<>();
                for (var row : shape) {
                    assertEquals(width, row.getAsString().length(), id);
                    for (char c : row.getAsString().toCharArray()) {
                        if (c != ' ') keys.add(String.valueOf(c));
                    }
                }
                var ingredients = recipe.getAsJsonObject("key");
                assertEquals(keys, ingredients.keySet(), id);
                for (var key : keys) {
                    if (Character.isLowerCase(key.charAt(0))) {
                        assertTrue(TOOLS.containsKey(key), id);
                        assertEquals("forge:tools/" + TOOLS.get(key), ingredients.getAsJsonObject(key).get("tag").getAsString(), id);
                    }
                }
                var output = recipe.getAsJsonObject("result");
                assertTrue(output.get("id").getAsString().startsWith(Resources.NAMESPACE + ":"), id);
                assertTrue(output.get("count").getAsInt() > 0, id);
                boolean diesel = id.startsWith("diesel_") || id.startsWith("turbo_diesel_");
                assertEquals(diesel, recipe.has("_upstream_condition"), id);
                if (diesel) assertEquals("isGregtechTFRU", recipe.get("_upstream_condition").getAsString(), id);
            }
        }
    }

    @Test
    void sourceIdsAndGlassPlatesResolveToTheRightItems() throws Exception {
        var mirror = read(recipes().resolve("sun_heater_mirror.json"));
        assertTrue(mirror.get("_source").getAsString().endsWith("#31001"));
        assertEquals("gt6ktfruaddon:sun_heater_mirror", mirror.getAsJsonObject("result").get("id").getAsString());
        assertEquals("minecraft:glass_pane", mirror.getAsJsonObject("key").getAsJsonObject("P").get("item").getAsString());
        assertFalse(Resources.exists(ROOT + "sun_heater_mirror_large.json"));
        var detector = read(recipes().resolve("flaw_detector_iv.json"));
        assertEquals("gt6ce:wire_02_platinum", detector.getAsJsonObject("key").getAsJsonObject("W").get("item").getAsString());
    }

    @Test
    void upstreamToolsAndOutputsRemainIntact() throws Exception {
        var tank = read(recipes().resolve("artisan_tank_chrome.json"));
        assertEquals(" h ", tank.getAsJsonArray("pattern").get(0).getAsString());
        assertEquals("forge:tools/hammer", tank.getAsJsonObject("key").getAsJsonObject("h").get("tag").getAsString());
        var turbine = read(recipes().resolve("gas_turbine_steel.json"));
        assertEquals("gt6ce:rotor_steel", turbine.getAsJsonObject("key").getAsJsonObject("S").get("item").getAsString());
        var wall = read(recipes().resolve("oil_miner_drill.json"));
        assertEquals("gt6ce:tank_wall", wall.getAsJsonObject("key").getAsJsonObject("M").get("item").getAsString());
        var denseWall = read(recipes().resolve("stainless_compressed_gas_tank.json"));
        assertEquals("gt6ce:tank_wall_dense", denseWall.getAsJsonObject("key").getAsJsonObject("M").get("item").getAsString());
        var capacitor = read(recipes().resolve("capacitor_t1.json"));
        assertEquals(4, capacitor.getAsJsonObject("result").get("count").getAsInt());
        assertEquals("forge:tools/wire_cutter", capacitor.getAsJsonObject("key").getAsJsonObject("x").get("tag").getAsString());
        assertFalse(Resources.exists(ROOT + "circuit_assembler_lv.json"));
        assertFalse(Resources.exists(ROOT + "artisan_tank_ceramic.json"));
    }
}
