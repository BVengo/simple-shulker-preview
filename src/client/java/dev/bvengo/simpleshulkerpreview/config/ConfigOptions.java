package dev.bvengo.simpleshulkerpreview.config;

public class ConfigOptions {
    public boolean disableMod = false;

    /**
     * Custom head datapacks and mods, all use the same method. Tested with:
     * - MicroCutting
     * - HeadIndex
     * - JustMobHeads
     * - MoreMobHeads
     * - Player Head Drops
     * - All Mob Heads
     */
    public boolean supportBundles = false;

    /**
     * Support any other item with the 'container' component.
     */
    public boolean supportOtherContainers = false;

    public IconDisplayOption displayIcon = IconDisplayOption.FIRST;

    public CustomNameOption customName = CustomNameOption.PREFER;

    public boolean showPreviewIcon = true;

    public boolean showCapacity = true;

    public boolean hideWhenNoIcon = false;

    public CapacityBarOptions capacityBarOptions = new CapacityBarOptions();

    public boolean overrideBundleIconPosition = false;

    public boolean overrideStackedIconPosition = false;

    public IconPositionOptions iconPositionOptionsGeneral = new IconPositionOptions(12, 4, 10);

    /**
     * x, y, z offsets and scale - default location overlaps with bundles count
     * indicator
     */
    public IconPositionOptions iconPositionOptionsBundle = new IconPositionOptions(12, 4, 10);

    /**
     * Stacked shulkers - tested with Carpet Essential Addons
     * Requested in https://github.com/BVengo/simple-shulker-preview/issues/5
     *
     * x, y, z offsets and scale - different position to avoid overlap with stack
     * size indicator
     */
    public IconPositionOptions iconPositionOptionsStacked = new IconPositionOptions(12, 4, 10);

    public StackSizeOptions stackSizeOptions = new StackSizeOptions();

    public boolean groupEnchantment = false;

    /**
     * Support mods that change the default size of shulkers.
     * Requested in https://github.com/BVengo/simple-shulker-preview/issues/33
     */
    public ShulkerInventoryOptions shulkerInventoryOptions = new ShulkerInventoryOptions();
}
