package com.nightmarecore.client;

import com.nightmarecore.block.NightmareForgeBlockEntity;
import com.nightmarecore.NightmareCore;
import com.nightmarecore.menu.NightmareForgeMenu;
import com.nightmarecore.recipe.ForgeRecipeCandidates;
import com.nightmarecore.recipe.NightmareForgeRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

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

    private static final int PRODUCT_OUTPUT_X = 116;
    private static final int PRODUCT_OUTPUT_Y = 35;
    private static final int PRODUCT_PREVIOUS_X = 92;
    private static final int PRODUCT_NEXT_X = 140;
    private static final int PRODUCT_ROW_Y = 54;
    private static final int PRODUCT_BUTTON_SIZE = 16;
    private static final int PRODUCT_LABEL_CENTER_X = 124;

    private final List<NightmareForgeRecipe> candidateRecipes = new ArrayList<>();
    private Button previousProductButton;
    private Button nextProductButton;

    public NightmareForgeScreen(NightmareForgeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = 72;
    }

    @Override
    protected void init() {
        super.init();
        this.previousProductButton = this.addRenderableWidget(Button.builder(
                        Component.literal("<"), ignored -> this.cycleProduct(false))
                .bounds(this.leftPos + PRODUCT_PREVIOUS_X, this.topPos + PRODUCT_ROW_Y,
                        PRODUCT_BUTTON_SIZE, PRODUCT_BUTTON_SIZE)
                .tooltip(Tooltip.create(Component.translatable(
                        "gui.nightmare_core.forge.previous_product")))
                .build());
        this.nextProductButton = this.addRenderableWidget(Button.builder(
                        Component.literal(">"), ignored -> this.cycleProduct(true))
                .bounds(this.leftPos + PRODUCT_NEXT_X, this.topPos + PRODUCT_ROW_Y,
                        PRODUCT_BUTTON_SIZE, PRODUCT_BUTTON_SIZE)
                .tooltip(Tooltip.create(Component.translatable(
                        "gui.nightmare_core.forge.next_product")))
                .build());
        this.refreshCandidates();
        this.refreshProductControls();
    }

    private void cycleProduct(boolean next) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId,
                    next ? NightmareForgeMenu.NEXT_PRODUCT_BUTTON
                            : NightmareForgeMenu.PREVIOUS_PRODUCT_BUTTON);
        }
    }

    private void startProduct() {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId,
                    NightmareForgeMenu.START_PRODUCT_BUTTON);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // The output slot is empty while a preview is shown. Clicking that
        // preview is the explicit confirmation that starts forging.
        if (button == 0
                && !this.menu.isForgeArmed()
                && this.menu.getSlot(NightmareForgeBlockEntity.OUTPUT_SLOT).getItem().isEmpty()
                && this.previewRecipe() != null
                && this.getSlotUnderMouse() == this.menu.getSlot(NightmareForgeBlockEntity.OUTPUT_SLOT)) {
            this.startProduct();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.refreshCandidates();
        this.refreshProductControls();
    }

    private void refreshCandidates() {
        this.candidateRecipes.clear();
        if (this.minecraft == null || this.minecraft.level == null) {
            return;
        }
        SimpleContainer inputs = new SimpleContainer(NightmareForgeBlockEntity.SLOT_COUNT);
        for (int i = 0; i < NightmareForgeBlockEntity.INPUT_COUNT; i++) {
            inputs.setItem(NightmareForgeBlockEntity.INPUT_START + i,
                    this.menu.getSlot(NightmareForgeBlockEntity.INPUT_START + i).getItem());
        }
        this.candidateRecipes.addAll(ForgeRecipeCandidates.find(this.minecraft.level, inputs));
    }

    private void refreshProductControls() {
        boolean show = this.menu.getCandidateCount() > 1;
        if (this.previousProductButton != null) {
            this.previousProductButton.visible = show;
            this.previousProductButton.active = show;
        }
        if (this.nextProductButton != null) {
            this.nextProductButton.visible = show;
            this.nextProductButton.active = show;
        }
    }

    private NightmareForgeRecipe previewRecipe() {
        int serverCount = this.menu.getCandidateCount();
        if (serverCount <= 0 || this.candidateRecipes.size() != serverCount) {
            return null;
        }
        int selected = this.menu.getSelectedCandidateIndex();
        if (selected >= 0) {
            return selected < serverCount ? this.candidateRecipes.get(selected) : null;
        }
        return this.candidateRecipes.get(0);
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

        if (this.menu.getSlot(NightmareForgeBlockEntity.OUTPUT_SLOT).getItem().isEmpty()) {
            NightmareForgeRecipe preview = this.previewRecipe();
            if (preview != null && !preview.getResult().isEmpty()) {
                ItemStack stack = preview.getResult();
                int x = this.leftPos + PRODUCT_OUTPUT_X;
                int y = this.topPos + PRODUCT_OUTPUT_Y;
                graphics.renderItem(stack, x, y);
                if (!this.menu.isForgeArmed()) {
                    graphics.fill(x, y, x + 16, y + 16, 0x66000000);
                }
                graphics.renderItemDecorations(this.font, stack, x, y);
            }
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
        if (!this.menu.isForgeArmed()
                && this.menu.getSlot(NightmareForgeBlockEntity.OUTPUT_SLOT).getItem().isEmpty()
                && this.previewRecipe() != null) {
            graphics.drawCenteredString(this.font,
                    Component.translatable("gui.nightmare_core.forge.click_product_to_start"),
                    this.imageWidth / 2, 4, 0xFFD966);
        }
        int candidateCount = this.menu.getCandidateCount();
        if (candidateCount > 1) {
            int selected = this.menu.getSelectedCandidateIndex();
            int shown = selected >= 0 && selected < candidateCount ? selected + 1 : 1;
            Component page = Component.literal(shown + "/" + candidateCount);
            graphics.drawCenteredString(this.font, page,
                    PRODUCT_LABEL_CENTER_X, PRODUCT_ROW_Y + 4, 0xFFD966);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
        if (this.hoveredSlot != null
                && this.hoveredSlot == this.menu.getSlot(NightmareForgeBlockEntity.OUTPUT_SLOT)
                && this.hoveredSlot.getItem().isEmpty()) {
            this.renderPreviewTooltip(graphics, mouseX, mouseY);
        }
        if (this.hoveredSlot == null
                && this.isHovering(TANK_X - 1, TANK_Y - 1, TANK_WIDTH + 2, TANK_HEIGHT + 2, mouseX, mouseY)) {
            graphics.renderTooltip(this.font,
                    Component.translatable("gui.nightmare_core.nightmare_value.tooltip",
                            this.menu.getStoredFuel(), this.menu.getMaxStoredFuel()),
                    mouseX, mouseY);
        }
    }

    private void renderPreviewTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        NightmareForgeRecipe preview = this.previewRecipe();
        if (preview == null) {
            return;
        }
        boolean armed = this.menu.isForgeArmed();
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(armed
                        ? "gui.nightmare_core.forge.selected_product"
                        : "gui.nightmare_core.forge.candidate_product",
                        preview.getResult().getHoverName()).withStyle(ChatFormatting.GOLD));
        lines.add(Component.translatable("gui.nightmare_core.forge.product_stats",
                preview.getFragmentCost(), preview.getForgeTime()).withStyle(ChatFormatting.GRAY));
        if (!armed) {
            lines.add(Component.translatable("gui.nightmare_core.forge.start_hint")
                    .withStyle(ChatFormatting.YELLOW));
        } else if (this.menu.getCandidateCount() > 1) {
            lines.add(Component.translatable("gui.nightmare_core.forge.change_hint")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        graphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
    }
}
