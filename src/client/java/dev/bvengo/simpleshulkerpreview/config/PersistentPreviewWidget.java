package dev.bvengo.simpleshulkerpreview.config;

import dev.bvengo.modcore.client.compat.ResourceIds;
import dev.bvengo.modcore.client.compat.TextComponents;
import dev.bvengo.modcore.client.compat.WidgetGeometry;
import dev.bvengo.simpleshulkerpreview.container.ContainerManager;
import dev.bvengo.simpleshulkerpreview.positioners.CapacityBarRenderer;
import dev.bvengo.simpleshulkerpreview.positioners.IconRenderer;
import dev.bvengo.simpleshulkerpreview.client.render.ContainerOverlayRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import dev.bvengo.modcore.client.render.GuiSprites;
import dev.bvengo.modcore.client.render.ItemIconRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import dev.bvengo.simpleshulkerpreview.compat.ContainerData;
import dev.bvengo.simpleshulkerpreview.compat.ItemData;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * A preview widget that renders a scaled inventory slot showing exactly how the
 * mod's shulker-box overlay looks with the current config values.
 * <p>
 * For the <b>icon overlay</b>, the widget delegates to the mod's own
 * {@link IconRenderer}, so the preview
 * is pixel-perfect relative to real gameplay.
 * <p>
 * For the <b>capacity bar</b>, the widget delegates to the mod's own
 * {@link CapacityBarRenderer} which handles all four fill directions.
 * <p>
 * The owning screen selects a bundle preview when a bundle setting is active.
 */
public class PersistentPreviewWidget extends AbstractWidget {
    private final ConfigOptions config;
    private final int renderScale;
    private BooleanSupplier bundlePreview = () -> false;

    private static final int ITEM_SIZE    = 16;
    private static final int SLOT_PADDING =  1;
    private static final int SLOT_SIZE    = ITEM_SIZE + SLOT_PADDING * 2; // 18

    private static final Identifier SLOT_SPRITE = ResourceIds.parse("container/slot");
    private static final int TEXT_DIMMED        = 0x80AAAAAA;

    private static final CapacityBarOptions DEFAULT_CAPACITY_BAR_OPTIONS = new CapacityBarOptions();

    public PersistentPreviewWidget(int x, int y, int width, int height,
                                   ConfigOptions config, int renderScale) {
        super(x, y, width, height, TextComponents.empty());
        this.config      = config;
        this.renderScale = renderScale;
    }

    /** Supplies bundle selection from the owning screen's hovered or focused setting. */
    public void setBundlePreview(BooleanSupplier bundlePreview) {
        this.bundlePreview = bundlePreview;
    }

    @Override
    //? if >=26.4 {
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
    //?} else if >=1.20 {
    /*public void extractWidgetRenderState(GuiGraphicsExtractor graphics,
                                         int mouseX, int mouseY, float delta) {
    *///?} else {
    /*public void extractWidgetRenderState(com.mojang.blaze3d.vertex.PoseStack pose, int mouseX, int mouseY, float delta) {
        dev.bvengo.modcore.client.render.LegacyGuiGraphics graphics = new dev.bvengo.modcore.client.render.LegacyGuiGraphics(pose);
    *///?}
        int x0 = WidgetGeometry.x(this);
        int y0 = WidgetGeometry.y(this);
        int w = getWidth();
        int h = getHeight();

        boolean showBundle = bundlePreview.getAsBoolean();

        int slotPx = SLOT_SIZE * renderScale;
        int slotX  = x0 + (w - slotPx) / 2;
        int slotY  = y0 + (h - slotPx) / 2;

        GuiSprites.draw(graphics, SLOT_SPRITE, slotX, slotY, slotPx, slotPx);

        if (Minecraft.getInstance().level == null) {
            Font font = Minecraft.getInstance().font;
            Component label = TextComponents.translatable("config.simpleshulkerpreview.ingameOnly");
            int labelWidth = font.width(label);
            int labelX = x0 + (w - labelWidth) / 2;
            int labelY = slotY + slotPx + 4;
            graphics.text(font, label, labelX, labelY, TEXT_DIMMED, false);
            return; // slot background and label are visible as an out-of-world placeholder
        }

        int itemScreenX = slotX + SLOT_PADDING * renderScale;
        int itemScreenY = slotY + SLOT_PADDING * renderScale;

        var matrix = graphics.pose();
        //? if >=1.21.6 {
        matrix.pushMatrix();
        //?} else {
        /*matrix.pushPose();
        *///?}
        try {
            //? if >=1.21.6 {
            matrix.translate(itemScreenX, itemScreenY);
            matrix.scale(renderScale, renderScale);
            //?} else {
            /*matrix.translate(itemScreenX, itemScreenY, 0);
            matrix.scale(renderScale, renderScale, 1);
            *///?}

            // Choose container type based on whether bundle settings are active
            ItemStack containerStack = showBundle ? getPreviewBundle() : getPreviewShulker();
            ItemIconRenderer.draw(graphics, containerStack, 0, 0);

            ContainerOverlayRenderer.draw(graphics, containerStack, 0, 0);
            if (showBundle && !config.disableMod) {
                ContainerManager container = new ContainerManager(containerStack);
                new CapacityBarRenderer(container, containerStack, 0, 0, DEFAULT_CAPACITY_BAR_OPTIONS).renderDirect(graphics);
            }
        } finally {
            //? if >=1.21.6 {
            matrix.popMatrix();
            //?} else {
            /*matrix.popPose();
            *///?}
        }
    }

    /**
     * Creates a shulker box with realistic mixed contents for the preview.
     * <p>
     * The contents exercise different icon selection modes:
     * <ul>
     *   <li><b>FIRST</b>: selects diamond (first item type in list)</li>
     *   <li><b>LAST</b>: selects oak_planks (last item type in list)</li>
     *   <li><b>MOST</b>: selects grass_block (highest total count: 640)</li>
     *   <li><b>LEAST</b>: selects emerald (lowest count: 16)</li>
     *   <li><b>UNIQUE</b>: returns null (multiple distinct item types)</li>
     * </ul>
     * <p>
     * Populated with 1168 items total across 19 slots (out of 1728 max capacity)
     * to render the capacity bar as ~67.6% full.
     */
    // Cache preview contents to avoid allocations on each frame.
    private ItemStack cachedShulker;
    private ItemStack cachedBundle;

    private ItemStack getPreviewShulker() {
        if (cachedShulker == null) {
            cachedShulker = createPreviewShulker();
        }
        return cachedShulker;
    }

    private ItemStack getPreviewBundle() {
        if (cachedBundle == null) {
            cachedBundle = createPreviewBundle();
        }
        return cachedBundle;
    }

    private ItemStack createPreviewShulker() {
        Item whiteShulker = ItemData.item(ResourceIds.parse("white_shulker_box"));
        Item shulkerItem = (whiteShulker != null && !whiteShulker.equals(Items.AIR)) ? whiteShulker : Items.SHULKER_BOX;
        ItemStack shulker = new ItemStack(shulkerItem);

        List<ItemStack> items = new ArrayList<>();
        addStacks(items, Items.DIAMOND,     64, 3);  // 192 Diamonds (3 full stacks) -> FIRST
        addStacks(items, Items.GRASS_BLOCK, 64, 10); // 640 Grass Blocks (10 full stacks) -> MOST
        addStacks(items, Items.EMERALD,     16, 1);  // 16 Emeralds (1 partial stack) -> LEAST
        addStacks(items, Items.OAK_PLANKS,  64, 5);  // 320 Oak Planks (5 full stacks) -> LAST

        ContainerData.fillShulker(shulker, items);
        return shulker;
    }

    private static void addStacks(List<ItemStack> list, Item item, int countPerStack, int stackAmount) {
        for (int i = 0; i < stackAmount; i++) {
            list.add(new ItemStack(item, countPerStack));
        }
    }

    /**
     * Creates a bundle with the same mixed contents as the shulker preview,
     * scaled to 32 items total (50% of the 64-item bundle capacity) so the
     * capacity bar displays half full.
     */
    private ItemStack createPreviewBundle() {
        ItemStack bundle = new ItemStack(Items.BUNDLE);
        List<ItemStack> items = List.of(
                new ItemStack(Items.DIAMOND,      6),
                new ItemStack(Items.GRASS_BLOCK, 14),
                new ItemStack(Items.EMERALD,      2),
                new ItemStack(Items.OAK_PLANKS,  10)
        );
        ContainerData.fillBundle(bundle, items);
        return bundle;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
        // The setting controls provide narration for this visual preview.
    }
}
