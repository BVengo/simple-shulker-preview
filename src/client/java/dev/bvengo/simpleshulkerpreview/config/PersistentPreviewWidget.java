package dev.bvengo.simpleshulkerpreview.config;

import dev.bvengo.simpleshulkerpreview.container.ContainerManager;
import dev.bvengo.simpleshulkerpreview.positioners.CapacityBarRenderer;
import dev.bvengo.simpleshulkerpreview.positioners.IconRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import dev.bvengo.modcore.client.render.GuiSprites;
import dev.bvengo.modcore.client.render.ItemIconRenderer;
import dev.bvengo.simpleshulkerpreview.compat.BundleCompat;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;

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

    private static final Identifier SLOT_SPRITE = Identifier.parse("container/slot");
    private static final int TEXT_DIMMED        = 0x80AAAAAA;

    private static final CapacityBarOptions DEFAULT_CAPACITY_BAR_OPTIONS = new CapacityBarOptions();

    public PersistentPreviewWidget(int x, int y, int width, int height,
                                   ConfigOptions config, int renderScale) {
        super(x, y, width, height, Component.empty());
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
    //?} else {
    /*public void extractWidgetRenderState(GuiGraphicsExtractor graphics,
                                         int mouseX, int mouseY, float delta) {
    *///?}
        int x0 = getX(), y0 = getY(), w = getWidth(), h = getHeight();

        boolean showBundle = bundlePreview.getAsBoolean();

        int slotPx = SLOT_SIZE * renderScale;
        int slotX  = x0 + (w - slotPx) / 2;
        int slotY  = y0 + (h - slotPx) / 2;

        GuiSprites.draw(graphics, SLOT_SPRITE, slotX, slotY, slotPx, slotPx);

        if (Minecraft.getInstance().level == null) {
            Font font = Minecraft.getInstance().font;
            Component label = Component.translatable("config.simpleshulkerpreview.ingameOnly");
            int labelWidth = font.width(label);
            int labelX = x0 + (w - labelWidth) / 2;
            int labelY = slotY + slotPx + 4;
            graphics.text(font, label, labelX, labelY, TEXT_DIMMED, false);
            return; // slot background and label are visible as an out-of-world placeholder
        }

        int itemScreenX = slotX + SLOT_PADDING * renderScale;
        int itemScreenY = slotY + SLOT_PADDING * renderScale;

        var matrix = graphics.pose();
        matrix.pushMatrix();
        try {
            matrix.translate(itemScreenX, itemScreenY);
            matrix.scale(renderScale, renderScale);

            // Choose container type based on whether bundle settings are active
            ItemStack containerStack = showBundle ? getPreviewBundle() : getPreviewShulker();
            ItemIconRenderer.draw(graphics, containerStack, 0, 0);

            if (!config.disableMod) {
                ContainerManager containerManager = new ContainerManager(containerStack);

                // Icon overlay (delegates to IconRenderer)
                if (config.showPreviewIcon) {
                    ItemStack displayStack = containerManager.getDisplayStack();
                    if (displayStack != null) {
                        IconRenderer iconRenderer = new IconRenderer(
                                containerManager, displayStack, 0, 0);
                        iconRenderer.renderOptional(graphics);
                    }
                }

                // Capacity bar needs two renderers:
                // For bundles, the mod can only show vanilla capacity bar.
                // For shulkers/other containers, use the customized capacity bar settings.
                if (showBundle) {
                    CapacityBarRenderer barRenderer = new CapacityBarRenderer(
                            containerManager, containerStack, 0, 0, DEFAULT_CAPACITY_BAR_OPTIONS);
                    barRenderer.renderDirect(graphics);
                } else if (config.showCapacity) {
                    CapacityBarRenderer barRenderer = new CapacityBarRenderer(
                            containerManager, containerStack, 0, 0, config.capacityBarOptions);
                    barRenderer.renderOptional(graphics);
                }
            }
        } finally {
            matrix.popMatrix();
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
        Item whiteShulker = BuiltInRegistries.ITEM.getValue(Identifier.parse("white_shulker_box"));
        Item shulkerItem = (whiteShulker != null && !whiteShulker.equals(Items.AIR)) ? whiteShulker : Items.SHULKER_BOX;
        ItemStack shulker = new ItemStack(shulkerItem);

        List<ItemStack> items = new ArrayList<>();
        addStacks(items, Items.DIAMOND,     64, 3);  // 192 Diamonds (3 full stacks) -> FIRST
        addStacks(items, Items.GRASS_BLOCK, 64, 10); // 640 Grass Blocks (10 full stacks) -> MOST
        addStacks(items, Items.EMERALD,     16, 1);  // 16 Emeralds (1 partial stack) -> LEAST
        addStacks(items, Items.OAK_PLANKS,  64, 5);  // 320 Oak Planks (5 full stacks) -> LAST

        shulker.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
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
        bundle.set(DataComponents.BUNDLE_CONTENTS, BundleCompat.createBundleContents(items));
        return bundle;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
        // The setting controls provide narration for this visual preview.
    }
}
