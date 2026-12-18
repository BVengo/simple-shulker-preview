package dev.bvengo.simpleshulkerpreview.validation;

import dev.bvengo.simpleshulkerpreview.compat.ContainerData;
import dev.bvengo.simpleshulkerpreview.compat.ItemData;

import dev.bvengo.simpleshulkerpreview.container.ContainerType;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Storage invariants shared by vanilla unit tests and loader-backed client probes. */
public final class ContainerDataChecks {
    private ContainerDataChecks() {
    }

    /** Checks shulker contents and isolation after the native item registries are ready. */
    public static void verifyShulker() {
        ItemStack shulker = new ItemStack(Items.SHULKER_BOX);
        ItemStack dirt = new ItemStack(Items.DIRT, 32);
        ContainerData.fillShulker(shulker, List.of(dirt));
        require(ContainerData.type(shulker) == ContainerType.SHULKER_BOX, "Shulker classification");

        ItemStack extracted = ContainerData.items(shulker, ContainerType.SHULKER_BOX).findFirst().orElseThrow();
        require(ItemData.id(extracted).equals("minecraft:dirt"), "Shulker item identity");
        require(extracted.getCount() == 32, "Shulker item count");
        extracted.setCount(1);

        require(dirt.getCount() == 32, "Shulker insertion changed its input");
        require(ContainerData.items(shulker, ContainerType.SHULKER_BOX).findFirst().orElseThrow().getCount() == 32,
                "Shulker extraction exposed a stored stack");
    }

    /** Checks native bundle fullness and isolation after the item registries are ready. */
    public static void verifyBundle() {
        ItemStack bundle = new ItemStack(Items.BUNDLE);
        ItemStack dirt = new ItemStack(Items.DIRT, 32);
        ItemStack stone = new ItemStack(Items.STONE, 16);
        ContainerData.fillBundle(bundle, List.of(dirt, stone));
        require(ContainerData.type(bundle) == ContainerType.BUNDLE, "Bundle classification");
        require(ContainerData.bundleCapacity(bundle) == 0.75f, "Bundle fullness");

        List<String> order = ContainerData.items(bundle, ContainerType.BUNDLE).map(ItemData::id).toList();
        require(order.equals(List.of("minecraft:dirt", "minecraft:stone")), "Bundle content order");

        ItemStack extracted = ContainerData.items(bundle, ContainerType.BUNDLE).findFirst().orElseThrow();
        extracted.setCount(1);

        require(dirt.getCount() == 32 && stone.getCount() == 16, "Bundle insertion changed its input");
        require(ContainerData.items(bundle, ContainerType.BUNDLE).findFirst().orElseThrow().getCount() == 32,
                "Bundle extraction exposed a stored stack");
        require(ContainerData.bundleCapacity(bundle) == 0.75f, "Bundle extraction changed fullness");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
