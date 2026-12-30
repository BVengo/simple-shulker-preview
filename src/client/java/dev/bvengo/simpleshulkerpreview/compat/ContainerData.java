package dev.bvengo.simpleshulkerpreview.compat;

import dev.bvengo.simpleshulkerpreview.container.ContainerType;
import java.util.List;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.world.item.ItemStack;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.BundleItem;
*///?}

/** Container storage access for data-component and earlier NBT game versions. */
public final class ContainerData {
    private ContainerData() {
    }

    /** Classifies vanilla and modded container contents without changing the stack. */
    public static ContainerType type(ItemStack stack) {
        String id = ItemData.id(stack);
        //? if >=1.20.5 {
        if (stack.has(DataComponents.CONTAINER)) {
            return id.matches("^minecraft:(.*_)?shulker_box$") ? ContainerType.SHULKER_BOX : ContainerType.OTHER;
        }
        if (stack.has(DataComponents.BUNDLE_CONTENTS)) {
            return ContainerType.BUNDLE;
        }
        //?} else {
        /*if (id.matches("^minecraft:(.*_)?shulker_box$")) {
            return ContainerType.SHULKER_BOX;
        }
        if (id.equals("minecraft:bundle")) {
            return ContainerType.BUNDLE;
        }
        CompoundTag blockEntity = stack.getTagElement("BlockEntityTag");
        if (blockEntity != null && blockEntity.contains("Items", Tag.TAG_LIST)) {
            return ContainerType.OTHER;
        }
        *///?}
        return ContainerType.NONE;
    }

    /** Supplies non-empty stack copies for grouping and capacity calculations. */
    public static Stream<ItemStack> items(ItemStack stack, ContainerType type) {
        //? if >=1.20.5 {
        if (type == ContainerType.BUNDLE) {
            return BundleCompat.getBundleItemCopies(stack.get(DataComponents.BUNDLE_CONTENTS));
        }
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents == null) {
            return Stream.empty();
        }
        //? if >=26.1 {
        return contents.nonEmptyItemCopyStream();
        //?} else {
        /*return StreamSupport.stream(contents.nonEmptyItems().spliterator(), false).map(ItemStack::copy);
        *///?}
        //?} else {
        /*CompoundTag contents = type == ContainerType.BUNDLE ? stack.getTag() : stack.getTagElement("BlockEntityTag");
        if (contents == null) {
            return Stream.empty();
        }
        ListTag items = contents.getList("Items", Tag.TAG_COMPOUND);
        return items.stream().map(tag -> ItemStack.of((CompoundTag) tag)).filter(item -> !item.isEmpty()).map(ItemStack::copy);
        *///?}
    }

    /** Returns vanilla bundle fullness, including each version's nesting rules. */
    public static float bundleCapacity(ItemStack stack) {
        //? if >=1.20.5 {
        BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);
        if (contents == null) {
            return 0.0f;
        }
        //? if >=26.1 {
        return contents.weight().result().map(org.apache.commons.lang3.math.Fraction::floatValue).orElse(0.0f);
        //?} else {
        /*return contents.weight().floatValue();
        *///?}
        //?} else {
        /*return BundleItem.getFullnessDisplay(stack);
        *///?}
    }

    /** Populates a preview shulker using its native storage format. */
    public static void fillShulker(ItemStack stack, List<ItemStack> items) {
        //? if >=1.20.5 {
        stack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
        //?} else {
        /*ListTag contents = new ListTag();
        for (int index = 0; index < items.size(); index++) {
            CompoundTag entry = items.get(index).save(new CompoundTag());
            entry.putByte("Slot", (byte) index);
            contents.add(entry);
        }
        stack.getOrCreateTagElement("BlockEntityTag").put("Items", contents);
        *///?}
    }

    /** Populates a preview bundle using its native storage format. */
    public static void fillBundle(ItemStack stack, List<ItemStack> items) {
        //? if >=1.20.5 {
        stack.set(DataComponents.BUNDLE_CONTENTS, BundleCompat.createBundleContents(items));
        //?} else {
        /*ListTag contents = new ListTag();
        for (ItemStack item : items) {
            contents.add(item.save(new CompoundTag()));
        }
        stack.getOrCreateTag().put("Items", contents);
        *///?}
    }
}
