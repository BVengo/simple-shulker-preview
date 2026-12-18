package dev.bvengo.simpleshulkerpreview;

import dev.bvengo.modcore.client.compat.ResourceIds;
import dev.bvengo.modcore.client.compat.TextComponents;
import com.google.gson.JsonParseException;
import dev.bvengo.simpleshulkerpreview.config.ConfigOptions;
import dev.bvengo.simpleshulkerpreview.config.ConfigMigration;
import dev.bvengo.simpleshulkerpreview.config.PreviewConfigScreen;
import dev.bvengo.modcore.client.config.ConfigScreenRegistry;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Shared client state and configuration initialisation. */
public final class SimpleShulkerPreviewMod {
    public static final String MOD_ID = "simpleshulkerpreview";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static ConfigOptions CONFIGS;

    private static Path configDirectory;
    private static ConfigMigration configuration;

    private SimpleShulkerPreviewMod() {
    }

    /** Loads configuration using the directory supplied by the active loader. */
    public static void bootstrap(Path directory) {
        configDirectory = Objects.requireNonNull(directory, "directory");

        LOGGER.info("{} loading...", LOGGER.getName());
        configuration = new ConfigMigration(configPath());
        try {
            CONFIGS = configuration.load();
        } catch (IOException | JsonParseException exception) {
            throw new IllegalStateException("Cannot load " + configPath() + ". The existing file has been preserved.", exception);
        }
        ConfigScreenRegistry.register(ResourceIds.of(MOD_ID, "config"),
                TextComponents.translatable("config.simpleshulkerpreview.title"), PreviewConfigScreen::new);
        LOGGER.info("{} loaded.", LOGGER.getName());
    }

    /** Saves the current live settings, reporting persistence failures to the editor. */
    public static void saveConfig() throws IOException {
        configuration.save(CONFIGS);
    }

    /** Returns the configuration file after the loader has supplied its directory. */
    public static Path configPath() {
        return Objects.requireNonNull(configDirectory, "Mod has not been initialised")
                .resolve(MOD_ID + ".json");
    }
}
