package dev.bvengo.simpleshulkerpreview.config;

import dev.bvengo.modcore.client.compat.TextComponents;
import dev.bvengo.modcore.client.config.ConfigCategory;
import dev.bvengo.modcore.client.config.ConfigEditorScreen;
import dev.bvengo.modcore.client.config.ConfigGroup;
import dev.bvengo.modcore.client.config.ConfigOption;
import dev.bvengo.simpleshulkerpreview.SimpleShulkerPreviewMod;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** SSP's setting schema and live preview, rendered by ModCore's native editor. */
public final class PreviewConfigScreen extends ConfigEditorScreen {
    private static final String PREFIX = "config.simpleshulkerpreview.";

    /** Opens the live settings supplied by the active loader. */
    public PreviewConfigScreen(Screen parent) {
        super(parent, text("title"), categories(SimpleShulkerPreviewMod.CONFIGS), SimpleShulkerPreviewMod::saveConfig);
    }

    @Override
    protected void init() {
        super.init();

        int previewWidth = width / 3;
        int previewHeight = Math.max(36, height - 116);
        int scale = Math.max(1, Math.min(4, Math.min((previewWidth - 16) / 18, (previewHeight - 24) / 18)));
        PersistentPreviewWidget preview = new PersistentPreviewWidget(width - previewWidth, 62,
                previewWidth, previewHeight, SimpleShulkerPreviewMod.CONFIGS, scale);
        preview.setBundlePreview(() -> {
            String key = activeOptionKey();
            return key.contains("Bundle") || key.endsWith("supportBundles");
        });
        addRenderableWidget(preview);
    }

    static List<ConfigCategory> categories(ConfigOptions config) {
        ConfigOptions defaults = new ConfigOptions();
        ConfigCategory general = new ConfigCategory(PREFIX + "category.general", List.of(
                group("category.general", false, List.of(
                        toggle("disableMod", () -> !config.disableMod, value -> config.disableMod = !value, !defaults.disableMod),
                        toggle("showPreviewIcon", () -> config.showPreviewIcon, value -> config.showPreviewIcon = value, defaults.showPreviewIcon),
                        toggle("showCapacity", () -> config.showCapacity, value -> config.showCapacity = value, defaults.showCapacity),
                        toggle("supportBundles", () -> config.supportBundles, value -> config.supportBundles = value, defaults.supportBundles),
                        toggle("supportOtherContainers", () -> config.supportOtherContainers, value -> config.supportOtherContainers = value, defaults.supportOtherContainers),
                        enumeration("displayIcon", "displayIcon", () -> config.displayIcon, value -> config.displayIcon = value, defaults.displayIcon),
                        enumeration("customName", "customName", () -> config.customName, value -> config.customName = value, defaults.customName)))));

        ConfigCategory visuals = new ConfigCategory(PREFIX + "category.visuals", List.of(
                positions("iconPositionOptionsGeneral", config.iconPositionOptionsGeneral, defaults.iconPositionOptionsGeneral, () -> true, false),
                group("group.capacityBarOptions", false, List.of(
                        enumeration("direction", "capacityDirection", () -> config.capacityBarOptions.direction,
                                value -> config.capacityBarOptions.direction = value, defaults.capacityBarOptions.direction),
                        toggle("displayShadow", () -> config.capacityBarOptions.displayShadow,
                                value -> config.capacityBarOptions.displayShadow = value, defaults.capacityBarOptions.displayShadow),
                        integer("length", () -> config.capacityBarOptions.length, value -> config.capacityBarOptions.length = value, defaults.capacityBarOptions.length, 1, 16),
                        integer("width", () -> config.capacityBarOptions.width, value -> config.capacityBarOptions.width = value, defaults.capacityBarOptions.width, 1, 16),
                        integer("capacityBarX", () -> config.capacityBarOptions.translateX, value -> config.capacityBarOptions.translateX = value, defaults.capacityBarOptions.translateX, 0, 16),
                        integer("capacityBarY", () -> config.capacityBarOptions.translateY, value -> config.capacityBarOptions.translateY = value, defaults.capacityBarOptions.translateY, 0, 16),
                        toggle("hideWhenEmpty", () -> config.capacityBarOptions.hideWhenEmpty, value -> config.capacityBarOptions.hideWhenEmpty = value, defaults.capacityBarOptions.hideWhenEmpty),
                        toggle("hideWhenFull", () -> config.capacityBarOptions.hideWhenFull, value -> config.capacityBarOptions.hideWhenFull = value, defaults.capacityBarOptions.hideWhenFull),
                        toggle("hideWhenNoIcon", () -> config.hideWhenNoIcon, value -> config.hideWhenNoIcon = value, defaults.hideWhenNoIcon)))));

        ConfigCategory advanced = new ConfigCategory(PREFIX + "category.advanced", List.of(
                group("category.advanced", false, List.of(
                        toggle("groupEnchantment", () -> config.groupEnchantment, value -> config.groupEnchantment = value, defaults.groupEnchantment))),
                overridePositions("overrideBundle", "overrideBundleIconPosition", config.iconPositionOptionsBundle,
                        defaults.iconPositionOptionsBundle, () -> config.overrideBundleIconPosition,
                        value -> config.overrideBundleIconPosition = value, defaults.overrideBundleIconPosition),
                overridePositions("overrideStacked", "overrideStackedIconPosition", config.iconPositionOptionsStacked,
                        defaults.iconPositionOptionsStacked, () -> config.overrideStackedIconPosition,
                        value -> config.overrideStackedIconPosition = value, defaults.overrideStackedIconPosition),
                group("group.stackSizeOptions", false, List.of(
                        integer("minStackSize", () -> config.stackSizeOptions.minStackSize, value -> config.stackSizeOptions.minStackSize = value, defaults.stackSizeOptions.minStackSize, 1, 64),
                        integer("minStackCount", () -> config.stackSizeOptions.minStackCount, value -> config.stackSizeOptions.minStackCount = value, defaults.stackSizeOptions.minStackCount, 1, 27))),
                group("group.shulkerInventoryOptions", false, List.of(
                        integer("shulkerInventoryRows", () -> config.shulkerInventoryOptions.shulkerInventoryRows, value -> config.shulkerInventoryOptions.shulkerInventoryRows = value, defaults.shulkerInventoryOptions.shulkerInventoryRows, 1, 64),
                        integer("shulkerInventoryCols", () -> config.shulkerInventoryOptions.shulkerInventoryCols, value -> config.shulkerInventoryOptions.shulkerInventoryCols = value, defaults.shulkerInventoryOptions.shulkerInventoryCols, 1, 64)))));

        return List.of(general, visuals, advanced);
    }

    private static ConfigGroup overridePositions(String group, String key, IconPositionOptions config,
            IconPositionOptions defaults, Supplier<Boolean> enabled, Consumer<Boolean> setter, boolean defaultEnabled) {
        List<ConfigOption<?>> options = new ArrayList<>();
        options.add(toggle(key, enabled, setter, defaultEnabled));
        options.addAll(positionOptions(group, config, defaults, enabled::get));
        return group("group." + group, true, options);
    }

    private static ConfigGroup positions(String group, IconPositionOptions config, IconPositionOptions defaults,
            BooleanSupplier enabled, boolean collapsed) {
        return group("group." + group, collapsed, positionOptions("", config, defaults, enabled));
    }

    private static List<ConfigOption<?>> positionOptions(String context, IconPositionOptions config,
            IconPositionOptions defaults, BooleanSupplier enabled) {
        // Context keys distinguish repeated position controls for preview selection and narration.
        String suffix = context.isEmpty() ? "" : "." + context;
        return List.of(
                ConfigOption.integer(PREFIX + "translateX" + suffix, () -> config.translateX,
                        value -> config.translateX = value, defaults.translateX, 0, 16, enabled),
                ConfigOption.integer(PREFIX + "translateY" + suffix, () -> config.translateY,
                        value -> config.translateY = value, defaults.translateY, 0, 16, enabled),
                ConfigOption.integer(PREFIX + "scale" + suffix, () -> config.scale,
                        value -> config.scale = value, defaults.scale, 0, 16, enabled));
    }

    private static ConfigGroup group(String key, boolean collapsed, List<ConfigOption<?>> options) {
        return new ConfigGroup(PREFIX + key, collapsed, options);
    }

    private static ConfigOption<Boolean> toggle(String key, Supplier<Boolean> getter, Consumer<Boolean> setter, boolean defaultValue) {
        return ConfigOption.toggle(PREFIX + key, getter, setter, defaultValue);
    }

    private static ConfigOption<Integer> integer(String key, Supplier<Integer> getter, Consumer<Integer> setter,
            int defaultValue, int minimum, int maximum) {
        return ConfigOption.integer(PREFIX + key, getter, setter, defaultValue, minimum, maximum, () -> true);
    }

    private static <E extends Enum<E>> ConfigOption<E> enumeration(String key, String labels, Supplier<E> getter,
            Consumer<E> setter, E defaultValue) {
        return ConfigOption.enumeration(PREFIX + key, getter, setter, defaultValue,
                value -> text(labels + "." + value.name().toLowerCase(Locale.ROOT)));
    }

    private static Component text(String key) {
        return TextComponents.translatable(PREFIX + key);
    }
}
