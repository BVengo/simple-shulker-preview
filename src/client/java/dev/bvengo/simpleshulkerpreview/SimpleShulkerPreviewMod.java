package dev.bvengo.simpleshulkerpreview;

import dev.bvengo.simpleshulkerpreview.config.ConfigOptions;
import java.nio.file.Path;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Shared client state and configuration initialisation. */
public final class SimpleShulkerPreviewMod {
    public static final String MOD_ID = "simpleshulkerpreview";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static ConfigOptions CONFIGS;

    private static Path configDirectory;

    private SimpleShulkerPreviewMod() {
    }

    /** Loads configuration using the directory supplied by the active loader. */
    public static void bootstrap(Path directory) {
        configDirectory = Objects.requireNonNull(directory, "directory");

        LOGGER.info("{} loading...", LOGGER.getName());
        ConfigOptions.HANDLER.load();
        CONFIGS = ConfigOptions.HANDLER.instance();
        LOGGER.info("{} loaded.", LOGGER.getName());
    }

    /** Returns the configuration file after the loader has supplied its directory. */
    public static Path configPath() {
        return Objects.requireNonNull(configDirectory, "Mod has not been initialised")
                .resolve(MOD_ID + ".json");
    }
}
