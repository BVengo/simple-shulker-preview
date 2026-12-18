package dev.bvengo.simpleshulkerpreview.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.List;

/** Normalises the AutoConfig JSON schemas used before SSP adopted YACL. */
final class LegacyConfigMigration {
    private LegacyConfigMigration() {
    }

    static void apply(JsonObject source) {
        if (source.has("schemaVersion")) {
            return;
        }

        boolean legacyPositions = source.has("positionOptionsGeneral");
        rename(source, "displayItem", "displayIcon");
        rename(source, "useCustomName", "customName");
        for (String suffix : List.of("General", "Bundle", "Stacked")) {
            rename(source, "positionOptions" + suffix, "iconPositionOptions" + suffix);
        }

        boolean completeAutoConfig = source.has("displayIcon") && source.has("showCapacity")
                && source.has("iconPositionOptionsGeneral") && source.has("iconPositionOptionsBundle")
                && source.has("iconPositionOptionsStacked") && !source.has("showPreviewIcon")
                && !source.has("overrideBundleIconPosition") && !source.has("overrideStackedIconPosition");
        if (legacyPositions || completeAutoConfig) {
            enableExistingPosition(source, "Bundle");
            enableExistingPosition(source, "Stacked");
        }
    }

    private static void enableExistingPosition(JsonObject source, String suffix) {
        String override = "override" + suffix + "IconPosition";
        if (source.has("iconPositionOptions" + suffix) && !source.has(override)) {
            source.addProperty(override, true);
        }
    }

    private static void rename(JsonObject source, String legacy, String current) {
        JsonElement previous = source.get(legacy);
        if (previous == null) {
            return;
        }

        JsonElement existing = source.get(current);
        if (existing != null && !existing.equals(previous)) {
            throw new JsonParseException("Conflicting config keys: " + legacy + " and " + current);
        }
        source.add(current, previous);
        source.remove(legacy);
    }
}
