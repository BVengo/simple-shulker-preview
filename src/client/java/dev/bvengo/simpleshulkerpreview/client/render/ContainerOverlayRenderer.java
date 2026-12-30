package dev.bvengo.simpleshulkerpreview.client.render;

import dev.bvengo.simpleshulkerpreview.SimpleShulkerPreviewMod;
import dev.bvengo.simpleshulkerpreview.container.ContainerManager;
import dev.bvengo.simpleshulkerpreview.container.ContainerType;
import dev.bvengo.simpleshulkerpreview.positioners.CapacityBarRenderer;
import dev.bvengo.simpleshulkerpreview.positioners.IconRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

/** The shared overlay policy for inventory slots and the live config preview. */
public final class ContainerOverlayRenderer {
    private ContainerOverlayRenderer() {
    }

    /** Draws enabled container overlays before vanilla count and capacity decorations. */
    public static void draw(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        if (SimpleShulkerPreviewMod.CONFIGS.disableMod) {
            return;
        }

        ContainerManager container = new ContainerManager(stack);
        ItemStack display = container.getDisplayStack();
        if (display == null && (!container.isSupported() || SimpleShulkerPreviewMod.CONFIGS.hideWhenNoIcon)) {
            return;
        }

        if (display != null) {
            new IconRenderer(container, display, x, y).renderOptional(graphics);
        }
        if (SimpleShulkerPreviewMod.CONFIGS.showCapacity && container.getContainerType() != ContainerType.BUNDLE) {
            new CapacityBarRenderer(container, stack, x, y).renderOptional(graphics);
        }
    }
}
