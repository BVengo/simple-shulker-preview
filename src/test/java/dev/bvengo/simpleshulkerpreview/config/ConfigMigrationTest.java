package dev.bvengo.simpleshulkerpreview.config;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConfigMigrationTest {
    @TempDir
    Path directory;

    @Test
    void preservesEveryNonDefaultSettingFromBothLegacyNamingPolicies() throws IOException {
        JsonObject expected = nonDefaultSettings();

        for (boolean snakeCase : List.of(false, true)) {
            Path file = directory.resolve(snakeCase ? "snake.json" : "camel.json");
            JsonObject legacy = expected.deepCopy();
            if (snakeCase) {
                for (JsonElement value : legacy.entrySet().stream().map(Map.Entry::getValue).toList()) {
                    if (value.isJsonObject()) {
                        renameNestedKeys(value.getAsJsonObject());
                    }
                }
            }
            String original = legacy.toString();
            Files.writeString(file, original);
            ConfigMigration migration = new ConfigMigration(file);

            ConfigOptions loaded = migration.load();
            assertEquals(expected, new Gson().toJsonTree(loaded));
            assertEquals(original, Files.readString(file.resolveSibling(file.getFileName() + ".yacl.bak")));

            migration.save(loaded);
            assertEquals(expected, new Gson().toJsonTree(new ConfigMigration(file).load()));
        }
    }

    @Test
    void partialConfigUsesDefaultsAndPreservesUnknownFieldsAcrossEdits() throws IOException {
        Path file = directory.resolve("partial.json");
        Files.writeString(file, "{\"showCapacity\":false,\"future\":42,\"capacityBarOptions\":{\"futureNested\":true}}");
        ConfigMigration migration = new ConfigMigration(file);
        ConfigOptions loaded = migration.load();
        assertFalse(loaded.showCapacity);
        assertEquals(13, loaded.capacityBarOptions.length);

        loaded.capacityBarOptions.length = 7;
        migration.save(loaded);
        JsonObject saved = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        assertEquals(42, saved.get("future").getAsInt());
        assertEquals(true, saved.getAsJsonObject("capacityBarOptions").get("futureNested").getAsBoolean());
        assertEquals(7, new ConfigMigration(file).load().capacityBarOptions.length);
    }

    @Test
    void malformedAndInvalidSettingsRemainUntouched() throws IOException {
        Path file = directory.resolve("invalid.json");
        List<String> invalid = List.of("{", "null", "[]", "", "{\"displayIcon\":\"UNKNOWN\"}",
                "{\"capacityBarOptions\":null}", "{\"disableMod\":\"true\"}", "{\"schemaVersion\":2}",
                "{\"iconPositionOptionsGeneral\":{\"scale\":17}}", "{\"stackSizeOptions\":{\"minStackSize\":1.5}}",
                "{\"supportBundles\":true,\"support_bundles\":false}");

        for (String original : invalid) {
            Files.writeString(file, original);

            Class<? extends Exception> expected = original.equals("{") ? IOException.class : JsonParseException.class;
            assertThrows(expected, () -> new ConfigMigration(file).load(), original);
            assertEquals(original, Files.readString(file));
            assertFalse(Files.exists(directory.resolve("invalid.json.yacl.bak")));
        }
    }

    @Test
    void repeatedStartupDoesNotRewriteTheFileOrBackup() throws IOException {
        Path file = directory.resolve("config.json");
        Files.writeString(file, "{\"displayIcon\":\"LEAST\"}");
        new ConfigMigration(file).load();
        String migrated = Files.readString(file);

        new ConfigMigration(file).load();
        assertEquals(migrated, Files.readString(file));
        assertEquals("{\"displayIcon\":\"LEAST\"}", Files.readString(directory.resolve("config.json.yacl.bak")));
    }

    @Test
    void firstStartupCreatesEditableDefaultsWithoutALegacyBackup() throws IOException {
        Path file = directory.resolve("missing/config.json");
        ConfigOptions loaded = new ConfigMigration(file).load();

        assertEquals(new Gson().toJsonTree(new ConfigOptions()), new Gson().toJsonTree(loaded));
        JsonObject saved = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        assertEquals(1, saved.get("schemaVersion").getAsInt());
        assertFalse(Files.exists(file.resolveSibling("config.json.yacl.bak")));
    }

    static JsonObject nonDefaultSettings() {
        JsonObject defaults = new Gson().toJsonTree(new ConfigOptions()).getAsJsonObject();
        changeEveryValue(defaults);
        return defaults;
    }

    private static void changeEveryValue(JsonObject object) {
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            JsonElement value = entry.getValue();
            if (value.isJsonObject()) {
                changeEveryValue(value.getAsJsonObject());
            } else if (value.getAsJsonPrimitive().isBoolean()) {
                object.addProperty(entry.getKey(), !value.getAsBoolean());
            } else if (value.getAsJsonPrimitive().isNumber()) {
                object.addProperty(entry.getKey(), value.getAsInt() + 1);
            } else {
                String alternative = switch (entry.getKey()) {
                    case "displayIcon" -> "LEAST";
                    case "customName" -> "NEVER";
                    case "direction" -> "BOTTOM_TO_TOP";
                    default -> throw new AssertionError(entry.getKey());
                };
                object.addProperty(entry.getKey(), alternative);
            }
        }
    }

    private static void renameNestedKeys(JsonObject object) {
        JsonObject renamed = new JsonObject();
        object.entrySet().forEach(entry -> renamed.add(entry.getKey()
                .replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(java.util.Locale.ROOT), entry.getValue()));
        new java.util.ArrayList<>(object.keySet()).forEach(object::remove);
        renamed.entrySet().forEach(entry -> object.add(entry.getKey(), entry.getValue()));
    }
}
