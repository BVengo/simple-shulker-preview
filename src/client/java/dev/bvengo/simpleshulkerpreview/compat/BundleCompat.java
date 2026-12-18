//? if >=1.20.5 {
package dev.bvengo.simpleshulkerpreview.compat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;

/** Native bundle component APIs selected at compilation rather than through reflection. */
public final class BundleCompat {
    private BundleCompat() {
    }

    /** Creates the bundle preview without changing the supplied item stacks. */
    public static BundleContents createBundleContents(List<ItemStack> items) {
        // Native insertion prepends entries. Reverse insertion preserves the supplied order.
        List<ItemStack> insertionOrder = new ArrayList<>(items);
        Collections.reverse(insertionOrder);

        //? if >=26.3 {
        return BundleContents.EMPTY.copyWithContents(insertionOrder.stream().map(ItemStack::copy));
        //?} else {
        /*BundleContents.Mutable contents = new BundleContents.Mutable(BundleContents.EMPTY);
        for (ItemStack item : insertionOrder) {
            contents.tryInsert(item.copy());
        }
        return contents.toImmutable();
        *///?}
    }

    /** Supplies stack copies so selection and preview rendering cannot mutate the bundle. */
    public static Stream<ItemStack> getBundleItemCopies(BundleContents bundle) {
        if (bundle == null) {
            return Stream.empty();
        }
        //? if >=26.3 {
        return bundle.itemCopies();
        //?} else {
        /*return bundle.itemCopyStream();
        *///?}
    }
}
//?}
