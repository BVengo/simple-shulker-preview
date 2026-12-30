package dev.bvengo.simpleshulkerpreview.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.reflect.TypeToken;
import dev.bvengo.modcore.config.JsonConfigMigration;
import dev.bvengo.modcore.config.JsonConfigStore;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** In-place migration of YACL settings, shared by startup and the migration command. */
public final class ConfigMigration {
    private static final int SCHEMA_VERSION = 1;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, Set<String>> ENUM_VALUES = Map.of(
            "displayIcon", names(IconDisplayOption.values()),
            "customName", names(CustomNameOption.values()),
            "capacityBarOptions.direction", names(CapacityDirectionOption.values()));

    private final Path file;
    private JsonObject document;

    public ConfigMigration(Path file) {
        this.file = file;
    }

    /** Loads and validates all settings before backing up and migrating a legacy file. */
    public ConfigOptions load() throws IOException {
        Path backup = file.resolveSibling(file.getFileName() + ".yacl.bak");
        document = JsonConfigMigration.migrate(file, backup, GSON, ConfigMigration::transform);
        if (Files.notExists(file)) {
            new JsonConfigStore<>(file, GSON, TypeToken.get(JsonObject.class)).save(document);
        }

        return GSON.fromJson(document, ConfigOptions.class);
    }

    /** Saves current settings atomically while retaining unknown fields. */
    public void save(ConfigOptions options) throws IOException {
        if (document == null) {
            throw new IllegalStateException("Configuration has not been loaded");
        }

        JsonObject updated = document.deepCopy();
        merge(updated, GSON.toJsonTree(options).getAsJsonObject());
        updated = transform(updated);
        new JsonConfigStore<>(file, GSON, TypeToken.get(JsonObject.class)).save(updated);
        document = updated;
    }

    /** Converts both historical nested snake_case and current camelCase keys. */
    static JsonObject transform(JsonObject source) {
        JsonElement version = source.get("schemaVersion");
        if (version != null && (!version.isJsonPrimitive() || !version.getAsJsonPrimitive().isNumber()
                || !version.getAsString().equals(Integer.toString(SCHEMA_VERSION)))) {
            throw new JsonParseException("Unsupported config schemaVersion: " + version);
        }

        JsonObject defaults = GSON.toJsonTree(new ConfigOptions()).getAsJsonObject();
        LegacyConfigMigration.apply(source);
        normalise(source, defaults, "");
        source.addProperty("schemaVersion", SCHEMA_VERSION);
        return source;
    }

    private static void normalise(JsonObject source, JsonObject defaults, String prefix) {
        for (Map.Entry<String, JsonElement> entry : defaults.entrySet()) {
            String key = entry.getKey();
            String path = prefix + key;
            String legacyKey = key.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(java.util.Locale.ROOT);
            JsonElement value = source.get(key);
            JsonElement legacyValue = source.get(legacyKey);

            if (!key.equals(legacyKey) && legacyValue != null) {
                if (value != null && !value.equals(legacyValue)) {
                    throw new JsonParseException("Conflicting config keys: " + path + " and " + legacyKey);
                }
                value = legacyValue;
                source.remove(legacyKey);
            }

            if (value == null) {
                value = entry.getValue().deepCopy();
            }
            source.add(key, value);

            if (entry.getValue().isJsonObject()) {
                if (!value.isJsonObject()) {
                    throw new JsonParseException("Expected an object for " + path);
                }
                normalise(value.getAsJsonObject(), entry.getValue().getAsJsonObject(), path + ".");
            } else {
                validate(path, value, entry.getValue().getAsJsonPrimitive());
            }
        }
    }

    private static void validate(String path, JsonElement value, JsonPrimitive defaultValue) {
        if (!value.isJsonPrimitive()) {
            throw new JsonParseException("Invalid setting: " + path);
        }

        JsonPrimitive primitive = value.getAsJsonPrimitive();
        if (defaultValue.isBoolean() && primitive.isBoolean()) {
            return;
        }
        if (defaultValue.isString() && primitive.isString() && ENUM_VALUES.get(path).contains(primitive.getAsString())) {
            return;
        }
        if (defaultValue.isNumber() && primitive.isNumber()) {
            try {
                int number = primitive.getAsBigDecimal().intValueExact();
                int minimum = path.endsWith("translateX") || path.endsWith("translateY") || path.endsWith("scale") ? 0 : 1;
                int maximum = path.equals("stackSizeOptions.minStackCount") ? 27
                        : path.startsWith("stackSizeOptions.") || path.startsWith("shulkerInventoryOptions.") ? 64 : 16;
                if (number >= minimum && number <= maximum) {
                    return;
                }
            } catch (ArithmeticException | NumberFormatException exception) {
                throw new JsonParseException("Expected an integer for " + path, exception);
            }
        }

        throw new JsonParseException("Invalid value for " + path + ": " + value);
    }

    private static void merge(JsonObject destination, JsonObject settings) {
        for (Map.Entry<String, JsonElement> entry : settings.entrySet()) {
            JsonElement existing = destination.get(entry.getKey());
            if (entry.getValue().isJsonObject() && existing != null && existing.isJsonObject()) {
                merge(existing.getAsJsonObject(), entry.getValue().getAsJsonObject());
            } else {
                destination.add(entry.getKey(), entry.getValue());
            }
        }
    }

    private static Set<String> names(Enum<?>[] values) {
        return Arrays.stream(values).map(Enum::name).collect(Collectors.toUnmodifiableSet());
    }

    /** Migrates one explicit file without starting Minecraft. */
    public static void main(String[] arguments) throws IOException {
        if (arguments.length != 1) {
            throw new IllegalArgumentException("Usage: migrateConfig -PconfigFile=/path/to/simpleshulkerpreview.json");
        }

        Path file = Path.of(arguments[0]);
        if (!Files.isRegularFile(file)) {
            throw new IOException("Configuration file does not exist: " + file);
        }

        new ConfigMigration(file).load();
        System.out.println("Validated configuration: " + file.toAbsolutePath());
    }
}
