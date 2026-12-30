package dev.bvengo.simpleshulkerpreview.container;

import dev.bvengo.simpleshulkerpreview.SimpleShulkerPreviewMod;
import dev.bvengo.simpleshulkerpreview.compat.ContainerData;
import dev.bvengo.simpleshulkerpreview.config.CustomNameOption;
import net.minecraft.world.item.ItemStack;

/** Consumer-owned container eligibility, icon selection and capacity rules. */
public final class ContainerManager {
    private final ItemStack containerStack;
    private final ContainerType containerType;

    public ContainerManager(ItemStack containerStack) {
        this.containerStack = containerStack;
        this.containerType = ContainerData.type(containerStack);
    }

    /** Selects an icon using the current name, grouping and threshold settings. */
    public ItemStack getDisplayStack() {
        if (!isSupported()) {
            return null;
        }

        ItemStack named = ItemStackManager.getItemFromCustomName(containerStack);
        if (named != null || SimpleShulkerPreviewMod.CONFIGS.customName == CustomNameOption.ALWAYS) {
            return named;
        }

        Iterable<ItemStack> contents = () -> ContainerData.items(containerStack, containerType).iterator();
        return ItemStackManager.getDisplayStackFromIterable(contents);
    }

    public int getStackSize() {
        return containerStack.getCount();
    }

    /** Returns fullness clamped to the range from zero to one. */
    public float getCapacity() {
        float capacity = switch (containerType) {
            case SHULKER_BOX, OTHER -> shulkerCapacity();
            case BUNDLE -> ContainerData.bundleCapacity(containerStack);
            case NONE -> 0.0f;
        };

        return Math.max(0.0f, Math.min(1.0f, capacity));
    }

    public boolean isSupported() {
        return switch (containerType) {
            case SHULKER_BOX -> true;
            case BUNDLE -> SimpleShulkerPreviewMod.CONFIGS.supportBundles;
            case OTHER -> SimpleShulkerPreviewMod.CONFIGS.supportOtherContainers;
            case NONE -> false;
        };
    }

    public ContainerType getContainerType() {
        return containerType;
    }

    private float shulkerCapacity() {
        float maximum = SimpleShulkerPreviewMod.CONFIGS.shulkerInventoryOptions.getSize() * 64.0f;
        if (maximum <= 0.0f) {
            return 0.0f;
        }

        double count = ContainerData.items(containerStack, containerType)
                .mapToDouble(ItemStackManager::getItemCountEquivalent).sum();
        return (float) (count / maximum);
    }
}
