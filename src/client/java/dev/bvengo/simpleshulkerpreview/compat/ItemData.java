package dev.bvengo.simpleshulkerpreview.compat;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//? if >=1.19.3 {
import net.minecraft.core.registries.BuiltInRegistries;
//?} else {
/*import net.minecraft.core.Registry;
*///?}
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ResolvableProfile;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}

/** Registry, name and grouping metadata access across historical item formats. */
public final class ItemData {
    private ItemData() {
    }

    /** Resolves an item ID, retaining vanilla's air fallback for unknown IDs. */
    public static Item item(Identifier id) {
        //? if >=1.21.2 {
        return BuiltInRegistries.ITEM.getValue(id);
        //?} else if >=1.19.3 {
        /*return BuiltInRegistries.ITEM.get(id);
        *///?} else {
        /*return Registry.ITEM.get(id);
        *///?}
    }

    /** Returns the item's registered namespace and path. */
    public static String id(ItemStack stack) {
        //? if >=1.19.3 {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        //?} else {
        /*return Registry.ITEM.getKey(stack.getItem()).toString();
        *///?}
    }

    /** Returns only an explicitly assigned custom name. */
    public static Component customName(ItemStack stack) {
        //? if >=1.20.5 {
        return stack.get(DataComponents.CUSTOM_NAME);
        //?} else {
        /*return stack.hasCustomHoverName() ? stack.getHoverName() : null;
        *///?}
    }

    /** Returns the profile name used to distinguish player heads. */
    public static String skullName(ItemStack stack) {
        //? if >=1.20.5 {
        ResolvableProfile profile = stack.get(DataComponents.PROFILE);
        return profile == null ? null : profile.name().orElse(null);
        //?} else {
        /*CompoundTag owner = stack.getTagElement("SkullOwner");
        return owner == null ? null : owner.getString("Name");
        *///?}
    }

    /** Returns a stable identity for grouping potion stacks. */
    public static String potionName(ItemStack stack) {
        //? if >=1.20.5 {
        PotionContents potion = stack.get(DataComponents.POTION_CONTENTS);
        if (potion == null) {
            return null;
        }
        //? if >=1.21.5 {
        return potion.getName("").getString();
        //?} else {
        /*return potion.potion().flatMap(holder -> holder.unwrapKey())
                .map(key -> key.location().toString()).orElse(null);
        *///?}
        //?} else {
        /*CompoundTag tag = stack.getTag();
        return tag == null ? null : tag.getString("Potion");
        *///?}
    }
}
