package dev.bvengo.simpleshulkerpreview.config;

public class ShulkerInventoryOptions {
    public int shulkerInventoryRows = 3;

    public int shulkerInventoryCols = 9;

    public int getSize() {
        return shulkerInventoryRows * shulkerInventoryCols;
    }
}
