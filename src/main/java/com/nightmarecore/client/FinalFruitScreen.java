package com.nightmarecore.client;

import com.nightmarecore.CurseType;
import com.nightmarecore.menu.FinalFruitMenu;
import com.nightmarecore.registry.ModItems;
import com.nightmarecore.util.FinalFruitUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Inventory;

/**
 * Vanilla-styled selector for the Fruit of the End. Every curse button sends
 * the vanilla container-button packet and waits for the server's mask update.
 */
public class FinalFruitScreen extends AbstractContainerScreen<FinalFruitMenu> {

    private static final int PANEL_WIDTH = 286;
    private static final int PANEL_HEIGHT = 236;
    private static final int ROW_WIDTH = 250;
    private static final int ROW_HEIGHT = 20;
    private static final int ROW_GAP = 1;
    private static final int ROW_START_Y = 52;
    private static final int FOOTER_Y = 208;
    private static final int FOOTER_WIDTH = 78;
    private static final int FOOTER_GAP = 8;

    private final List<Button> curseButtons = new ArrayList<>();

    public FinalFruitScreen(FinalFruitMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = PANEL_WIDTH;
        this.imageHeight = PANEL_HEIGHT;
    }

    @Override
    protected void init() {
        super.init();
        this.curseButtons.clear();
        CurseType[] curses = CurseType.values();

        for (int i = 0; i < curses.length; i++) {
            CurseType curse = curses[i];
            int buttonId = i;
            Button button = Button.builder(Component.empty(), ignored -> clickButton(buttonId))
                    .bounds(this.leftPos + 18, this.topPos + ROW_START_Y
                                    + i * (ROW_HEIGHT + ROW_GAP),
                            ROW_WIDTH, ROW_HEIGHT)
                    .build();
            this.curseButtons.add(button);
            this.addRenderableWidget(button);
        }

        int footerX = this.leftPos + 18;
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.nightmare_core.final_fruit.suppress_all"),
                        ignored -> clickButton(FinalFruitMenu.SUPPRESS_ALL_BUTTON))
                .bounds(footerX, this.topPos + FOOTER_Y, FOOTER_WIDTH, ROW_HEIGHT)
                .build());
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.nightmare_core.final_fruit.clear_all"),
                        ignored -> clickButton(FinalFruitMenu.CLEAR_ALL_BUTTON))
                .bounds(footerX + FOOTER_WIDTH + FOOTER_GAP, this.topPos + FOOTER_Y,
                        FOOTER_WIDTH, ROW_HEIGHT)
                .build());
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.nightmare_core.final_fruit.done"),
                        ignored -> this.onClose())
                .bounds(footerX + (FOOTER_WIDTH + FOOTER_GAP) * 2, this.topPos + FOOTER_Y,
                        FOOTER_WIDTH, ROW_HEIGHT)
                .build());
        this.updateCurseLabels();
    }

    private void clickButton(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.updateCurseLabels();
    }

    private void updateCurseLabels() {
        CurseType[] curses = CurseType.values();
        int mask = this.menu.getMask();
        for (int i = 0; i < this.curseButtons.size() && i < curses.length; i++) {
            this.curseButtons.get(i).setMessage(curseLabel(curses[i], (mask & FinalFruitUtil.bit(curses[i])) != 0));
        }
    }

    private static Component curseLabel(CurseType curse, boolean suppressed) {
        ChatFormatting color = suppressed ? ChatFormatting.GREEN : ChatFormatting.RED;
        MutableComponent status = Component.empty()
                .append(Component.literal("[").withStyle(color))
                .append(Component.translatable(suppressed
                                ? "gui.nightmare_core.final_fruit.status.suppressed"
                                : "gui.nightmare_core.final_fruit.status.active")
                        .withStyle(color))
                .append(Component.literal("] ").withStyle(color));
        return status.append(Component.translatable(curse.translationKey()).withStyle(ChatFormatting.WHITE));
    }

    @Override
    public void renderBackground(GuiGraphics graphics) {
        graphics.fill(0, 0, this.width, this.height, 0xB8000000);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = this.leftPos;
        int top = this.topPos;
        int right = left + this.imageWidth;
        int bottom = top + this.imageHeight;
        int border = 0xFF7A55B5;
        int separator = 0xFF3B2A55;

        graphics.fill(left + 4, top + 4, right + 4, bottom + 4, 0x55000000);
        graphics.fill(left, top, right, bottom, 0xF0120B1E);
        graphics.fill(left, top, right, top + 1, border);
        graphics.fill(left, bottom - 1, right, bottom, border);
        graphics.fill(left, top, left + 1, bottom, border);
        graphics.fill(right - 1, top, right, bottom, border);
        graphics.fill(left + 1, top + 1, right - 1, top + 5, 0xFF2E1B4A);
        graphics.fill(left + 16, top + 203, right - 16, top + 204, separator);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int right = this.imageWidth;
        int suppressedCount = FinalFruitUtil.countSuppressed(this.menu.getMask());

        graphics.renderItem(new ItemStack(ModItems.FINAL_FRUIT.get()), 12, 7);
        graphics.drawCenteredString(this.font,
                Component.translatable("gui.nightmare_core.final_fruit.title"),
                this.imageWidth / 2, 9, 0xFFF1E6FF);
        graphics.drawCenteredString(this.font,
                Component.translatable("gui.nightmare_core.final_fruit.flavor"),
                this.imageWidth / 2, 25, 0xFFBF9BEA);
        graphics.drawString(this.font,
                Component.translatable("gui.nightmare_core.final_fruit.curses_header"),
                18, 40, 0xFFD9C8F0, false);
        Component count = Component.translatable("gui.nightmare_core.final_fruit.count",
                suppressedCount, CurseType.values().length);
        graphics.drawString(this.font, count, right - 18 - this.font.width(count),
                40, 0xFFCFC5DD, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);

        CurseType[] curses = CurseType.values();
        for (int i = 0; i < this.curseButtons.size() && i < curses.length; i++) {
            if (this.curseButtons.get(i).isHovered()) {
                graphics.renderTooltip(this.font,
                        Component.translatable(curses[i].detailKey()), mouseX, mouseY);
                break;
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
