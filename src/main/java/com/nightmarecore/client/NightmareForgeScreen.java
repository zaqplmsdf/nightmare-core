package com.nightmarecore.client;

import com.nightmarecore.NightmareCore;
import com.nightmarecore.menu.NightmareForgeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class NightmareForgeScreen extends AbstractContainerScreen<NightmareForgeMenu> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(NightmareCore.MOD_ID, "textures/gui/nightmare_forge.png");

    // Progress arrow fill: source sprite at (176, 0, 22, 16) in the GUI sheet.
    private static final int PROGRESS_X = 86;
    private static final int PROGRESS_Y = 35;
    private static final int PROGRESS_WIDTH = 22;

    // Empty fuel tank frame sits at (10, 18, 13, 33). The fillable inside is
    // (11, 19, 11, 31); the matching gradient sprite is (179, 35, 11, 31).
    private static final int TANK_X = 11;
    private static final int TANK_Y = 19;
    private static final int TANK_WIDTH = 11;
    private static final int TANK_HEIGHT = 31;
    private static final int TANK_FILL_U = 179;
    private static final int TANK_FILL_V = 35;

    // Fuel readout in the free top-right area of the panel.
    private static final int VALUE_CENTER_X = 154;

    public NightmareForgeScreen(NightmareForgeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = 72;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);

        int progress = this.menu.getProgress();
        int max = Math.max(1, this.menu.getMaxProgress());
        int width = Math.max(0, Math.min(PROGRESS_WIDTH, progress * PROGRESS_WIDTH / max));
        if (width > 0) {
            graphics.blit(TEXTURE, this.leftPos + PROGRESS_X, this.topPos + PROGRESS_Y,
                    176, 0, width, 16);
        }

        int stored = this.menu.getStoredFuel();
        int maxStored = Math.max(1, this.menu.getMaxStoredFuel());
        if (stored > 0) {
            int fill = Math.min(TANK_HEIGHT, (int) Math.ceil((double) stored * TANK_HEIGHT / maxStored));
            int offset = TANK_HEIGHT - fill;
            graphics.blit(TEXTURE, this.leftPos + TANK_X, this.topPos + TANK_Y + offset,
                    TANK_FILL_U, TANK_FILL_V + offset, TANK_WIDTH, fill);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        graphics.drawCenteredString(this.font,
                Component.translatable("gui.nightmare_core.nightmare_value"),
                VALUE_CENTER_X, 24, 0xCFC5DD);
        graphics.drawCenteredString(this.font,
                this.menu.getStoredFuel() + "/" + this.menu.getMaxStoredFuel(),
                VALUE_CENTER_X, 36, 0xFFD966);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
        if (this.hoveredSlot == null
                && this.isHovering(TANK_X - 1, TANK_Y - 1, TANK_WIDTH + 2, TANK_HEIGHT + 2, mouseX, mouseY)) {
            graphics.renderTooltip(this.font,
                    Component.translatable("gui.nightmare_core.nightmare_value.tooltip",
                            this.menu.getStoredFuel(), this.menu.getMaxStoredFuel()),
                    mouseX, mouseY);
        }
    }
}
