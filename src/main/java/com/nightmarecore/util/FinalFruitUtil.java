package com.nightmarecore.util;

import com.nightmarecore.CurseType;
import com.nightmarecore.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/**
 * Stores the per-stack curse selection of the developer-only Fruit of the End.
 * A missing tag means "suppress all seven curses", so fresh items and items
 * created by older commands behave identically.
 */
public final class FinalFruitUtil {

    public static final String SUPPRESSED_TAG = "SuppressedCurses";
    private static final int ALL_MASK = (1 << CurseType.values().length) - 1;

    public static int allMask() {
        return ALL_MASK;
    }

    public static int normalizeMask(int mask) {
        return mask & allMask();
    }

    public static int getMask(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(SUPPRESSED_TAG, Tag.TAG_INT)) {
            return allMask();
        }
        return normalizeMask(tag.getInt(SUPPRESSED_TAG));
    }

    public static void setMask(ItemStack stack, int mask) {
        stack.getOrCreateTag().putInt(SUPPRESSED_TAG, normalizeMask(mask));
    }

    public static boolean isSuppressing(ItemStack stack, CurseType curse) {
        return isFruit(stack) && (getMask(stack) & bit(curse)) != 0;
    }

    public static boolean isFruit(ItemStack stack) {
        return stack.is(ModItems.FINAL_FRUIT.get());
    }

    public static int bit(CurseType curse) {
        return 1 << curse.ordinal();
    }

    public static int countSuppressed(int mask) {
        return Integer.bitCount(normalizeMask(mask));
    }

    private FinalFruitUtil() {
    }
}
