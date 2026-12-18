package dev.bvengo.simpleshulkerpreview.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyConfigMigrationTest {
    @TempDir
    Path directory;

    @Test
    void earlyAutoConfigNamesAndSeparatePositionsSurviveMigration() throws IOException {
        String original = """
                {
                  "displayItem": "LEAST",
                  "positionOptionsGeneral": {"translateX": 5, "translateY": 12, "translateZ": 7, "scale": 0},
                  "positionOptionsBundle": {"translateX": 8, "translateY": 3, "translateZ": 6, "scale": 9},
                  "positionOptionsStacked": {"translateX": 2, "translateY": 6, "translateZ": 5, "scale": 7},
                  "supportBundles": true,
                  "supportCustomHeads": true
                }
                """;
        Path file = directory.resolve("simpleshulkerpreview.json");
        Files.writeString(file, original);
        ConfigMigration migration = new ConfigMigration(file);

        ConfigOptions config = migration.load();
        assertEquals(IconDisplayOption.LEAST, config.displayIcon);
        assertEquals(12, config.iconPositionOptionsGeneral.translateY);
        assertEquals(0, config.iconPositionOptionsGeneral.scale);
        assertEquals(8, config.iconPositionOptionsBundle.translateX);
        assertEquals(7, config.iconPositionOptionsStacked.scale);
        assertTrue(config.overrideBundleIconPosition);
        assertTrue(config.overrideStackedIconPosition);
        assertTrue(config.supportBundles);
        assertEquals(original, Files.readString(directory.resolve("simpleshulkerpreview.json.yacl.bak")));

        migration.save(config);
        JsonObject saved = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        assertTrue(saved.get("supportCustomHeads").getAsBoolean());
        assertEquals(7, saved.getAsJsonObject("iconPositionOptionsGeneral").get("translateZ").getAsInt());
        assertFalse(saved.has("displayItem"));
    }

    @Test
    void preYaclConfigKeepsItsAlwaysSeparateBundleAndStackedPositions() {
        JsonObject legacy = JsonParser.parseString("""
                {
                  "displayIcon": "MOST",
                  "useCustomName": "NEVER",
                  "showCapacity": false,
                  "iconPositionOptionsGeneral": {"translateX": 6},
                  "iconPositionOptionsBundle": {"translateX": 10},
                  "iconPositionOptionsStacked": {"translateX": 3}
                }
                """).getAsJsonObject();

        JsonObject migrated = ConfigMigration.transform(legacy);
        assertEquals("NEVER", migrated.get("customName").getAsString());
        assertTrue(migrated.get("overrideBundleIconPosition").getAsBoolean());
        assertTrue(migrated.get("overrideStackedIconPosition").getAsBoolean());
        assertFalse(migrated.get("showCapacity").getAsBoolean());

        assertEquals(migrated, ConfigMigration.transform(migrated.deepCopy()));
    }

    @Test
    void ambiguousAliasesAreRejectedBeforeWriting() throws IOException {
        Path file = directory.resolve("conflict.json");
        String original = "{\"displayItem\":\"FIRST\",\"displayIcon\":\"LAST\"}";
        Files.writeString(file, original);

        assertThrows(JsonParseException.class, () -> new ConfigMigration(file).load());
        assertEquals(original, Files.readString(file));
        assertFalse(Files.exists(directory.resolve("conflict.json.yacl.bak")));
    }
}
