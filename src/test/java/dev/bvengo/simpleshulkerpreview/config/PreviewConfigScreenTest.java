package dev.bvengo.simpleshulkerpreview.config;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dev.bvengo.modcore.client.config.ConfigOption;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PreviewConfigScreenTest {
    @Test
    void everySettingCanBeResetAndUndoneWithoutLosingItsOpeningValue() {
        Gson gson = new Gson();
        JsonObject opening = ConfigMigrationTest.nonDefaultSettings();
        ConfigOptions settings = gson.fromJson(opening, ConfigOptions.class);
        List<ConfigOption<?>> options = options(settings);
        assertEquals(32, options.size());

        options.forEach(ConfigOption::reset);
        assertEquals(gson.toJsonTree(new ConfigOptions()), gson.toJsonTree(settings));

        options.forEach(ConfigOption::undo);
        assertEquals(opening, gson.toJsonTree(settings));
    }

    @Test
    void bundleAndStackedPositionsFollowTheirOverrideToggles() {
        ConfigOptions settings = new ConfigOptions();
        List<ConfigOption<?>> options = options(settings);
        List<ConfigOption<?>> positions = options.stream().filter(option ->
                option.key().endsWith(".overrideBundle") || option.key().endsWith(".overrideStacked")).toList();
        assertEquals(6, positions.size());
        positions.forEach(option -> assertFalse(option.isAvailable()));

        settings.overrideBundleIconPosition = true;
        settings.overrideStackedIconPosition = true;
        positions.forEach(option -> assertTrue(option.isAvailable()));
    }

    private static List<ConfigOption<?>> options(ConfigOptions settings) {
        return PreviewConfigScreen.categories(settings).stream().flatMap(category -> category.groups().stream())
                .flatMap(group -> group.options().stream()).toList();
    }
}
