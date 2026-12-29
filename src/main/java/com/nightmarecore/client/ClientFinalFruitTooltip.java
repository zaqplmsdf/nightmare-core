package com.nightmarecore.client;

import com.nightmarecore.CurseType;
import com.nightmarecore.util.FinalFruitUtil;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

/**
 * Lists the curses suppressed by this particular fruit stack. The values come
 * from the stack's NBT, so tooltip and selector always show the same selection.
 */
public final class ClientFinalFruitTooltip {

    public static void append(List<Component> tooltip, ItemStack stack) {
        int mask = FinalFruitUtil.getMask(stack);
        boolean shift = Screen.hasShiftDown();

        tooltip.add(Component.translatable("tooltip.nightmare_core.final_fruit.curses_header")
                .withStyle(ChatFormatting.DARK_PURPLE));
        for (CurseType curse : CurseType.values()) {
            boolean suppressed = (mask & FinalFruitUtil.bit(curse)) != 0;
            MutableComponent line = Component.literal("• ")
                    .append(Component.translatable(curse.translationKey()))
                    .append(Component.translatable(suppressed
                                    ? "tooltip.nightmare_core.final_fruit.suppressed"
                                    : "tooltip.nightmare_core.final_fruit.not_suppressed")
                            .withStyle(suppressed ? ChatFormatting.GREEN : ChatFormatting.RED));
            tooltip.add(line.withStyle(suppressed ? ChatFormatting.DARK_GRAY : ChatFormatting.RED));

            if (shift) {
                tooltip.add(Component.literal("  ")
                        .append(Component.translatable(curse.detailKey()))
                        .withStyle(ChatFormatting.GRAY));
            }
        }
        if (!shift) {
            tooltip.add(Component.translatable("tooltip.nightmare_core.core.shift_hint")
                    .withStyle(ChatFormatting.YELLOW));
        }
    }

    private ClientFinalFruitTooltip() {
    }
}
