package dev.bvengo.simpleshulkerpreview.client.render;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

/** Shared item-atlas drawing without consumer-specific rendering mixins. */
public final class ItemIconRenderer {
    private ItemIconRenderer() {
    }

    /** Draws a normal inventory-sized item without count or durability decorations. */
    public static void draw(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        graphics.fakeItem(stack, x, y);
    }

    /** Draws an item at a pixel size and offset, restoring the caller's pose on failure. */
    public static void draw(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y,
            float size, float offsetX, float offsetY) {
        if (size == 0) {
            return;
        }

        ItemIconPlacement placement = ItemIconPlacement.at(x, y, size, offsetX, offsetY);
        withScale(graphics.pose(), placement.scale(),
                () -> graphics.fakeItem(stack, placement.x(), placement.y()));
    }

    static void withScale(Matrix3x2fStack pose, float scale, Runnable draw) {
        pose.pushMatrix();
        try {
            pose.scale(scale, scale);
            draw.run();
        } finally {
            pose.popMatrix();
        }
    }
}
