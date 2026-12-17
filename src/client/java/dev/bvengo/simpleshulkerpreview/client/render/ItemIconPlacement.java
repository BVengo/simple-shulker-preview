package dev.bvengo.simpleshulkerpreview.client.render;

/** Item-atlas coordinates preserving the vanilla eight-pixel centre when scaled. */
public record ItemIconPlacement(float scale, int x, int y) {
    public static final int ITEM_SIZE = 16;

    public ItemIconPlacement {
        if (!Float.isFinite(scale) || scale <= 0) {
            throw new IllegalArgumentException("Icon scale must be positive and finite");
        }
    }

    /** Offsets are measured from the unscaled item's top-left corner. */
    public static ItemIconPlacement at(int x, int y, float size, float offsetX, float offsetY) {
        if (!Float.isFinite(size) || size <= 0 || !Float.isFinite(offsetX) || !Float.isFinite(offsetY)) {
            throw new IllegalArgumentException("Icon size must be positive and all dimensions finite");
        }

        float scale = size / ITEM_SIZE;
        float centreShift = ITEM_SIZE / 2.0f * (1 - scale);
        int itemX = (int) ((x + offsetX + centreShift) / scale);
        int itemY = (int) ((y + offsetY + centreShift) / scale);

        return new ItemIconPlacement(scale, itemX, itemY);
    }
}
