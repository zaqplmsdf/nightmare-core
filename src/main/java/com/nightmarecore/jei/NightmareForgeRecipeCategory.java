package com.nightmarecore.jei;

import com.nightmarecore.NightmareCore;
import com.nightmarecore.recipe.NightmareForgeRecipe;
import com.nightmarecore.registry.ModBlocks;
import com.nightmarecore.registry.ModItems;
import java.util.List;
import java.util.Locale;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class NightmareForgeRecipeCategory implements IRecipeCategory<NightmareForgeRecipe> {

    public static final RecipeType<NightmareForgeRecipe> TYPE =
            RecipeType.create(NightmareCore.MOD_ID, "forging", NightmareForgeRecipe.class);
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(NightmareCore.MOD_ID, "textures/gui/jei/nightmare_forge.png");
    private static final int WIDTH = 110;
    private static final int HEIGHT = 78;
    // The background has an 11-pixel-tall text box at (3, 57, 104, 11).
    private static final int LABEL_Y = 58;

    private final IDrawable background;
    private final IDrawable icon;

    public NightmareForgeRecipeCategory(IGuiHelper helper) {
        // IMPORTANT: createDrawable(...) assumes a 256x256 texture unless told
        // otherwise. Our background is a standalone 110x78 image, so without
        // setTextureSize JEI samples only the top-left 110/256 x 78/256 of the
        // picture and stretches it over the whole drawable (misaligned slots).
        this.background = helper.drawableBuilder(TEXTURE, 0, 0, WIDTH, HEIGHT)
                .setTextureSize(WIDTH, HEIGHT)
                .build();
        this.icon = helper.createDrawableItemStack(new ItemStack(ModBlocks.NIGHTMARE_FORGE_ITEM.get()));
    }

    @Override
    public RecipeType<NightmareForgeRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.nightmare_core.forging");
    }

    @Override
    public IDrawable getBackground() {
        return this.background;
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, NightmareForgeRecipe recipe, IFocusGroup focuses) {
        List<Ingredient> ingredients = recipe.getIngredients();
        for (int i = 0; i < ingredients.size(); i++) {
            int col = i % 3;
            int row = i / 3;
            IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.INPUT,
                            1 + col * 18, 1 + row * 18)
                    .addIngredients(ingredients.get(i));
            int required = recipe.getIngredientCount(i);
            if (required > 1) {
                // JEI normalizes ingredient ItemStacks to count 1, so a stack
                // count would not survive. A slot overlay is drawn after the
                // ingredient and uses the same bottom-right placement as a
                // vanilla item stack count.
                slot.setOverlay(new IngredientCountOverlay(required), 0, 0);
            }
        }
        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 58, 36)
                .addItemStack(new ItemStack(ModItems.NIGHTMARE_FRAGMENT.get(), recipe.getFragmentCost()))
                .addTooltipCallback((slot, tooltip) -> tooltip.add(
                        Component.translatable("jei.nightmare_core.fuel_cost", recipe.getFragmentCost())));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 84, 18)
                .addItemStack(recipe.getResult())
                .addTooltipCallback((slot, tooltip) -> tooltip.add(Component.translatable(
                        "jei.nightmare_core.forge_time", recipe.getForgeTime(),
                        seconds(recipe.getForgeTime()))));
    }

    private static String seconds(int ticks) {
        if (ticks % 20 == 0) {
            return Integer.toString(ticks / 20);
        }
        return String.format(Locale.ROOT, "%.2f", ticks / 20.0D)
                .replaceAll("0+$", "")
                .replaceAll("\\.$", "");
    }

    @Override
    public void draw(NightmareForgeRecipe recipe, IRecipeSlotsView slotsView,
                     GuiGraphics graphics, double mouseX, double mouseY) {
        // Draw the fuel cost as a single centered line inside the text box at
        // the bottom of the background (interior x=3..106, y=57..67). The
        // English translation is kept short so it fits on one line.
        Font font = Minecraft.getInstance().font;
        Component message = Component.translatable("jei.nightmare_core.fuel_cost", recipe.getFragmentCost());
        graphics.drawCenteredString(font, message, WIDTH / 2, LABEL_Y, 0xCCCCCC);
    }

    public static void addCatalyst(mezz.jei.api.registration.IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.NIGHTMARE_FORGE_ITEM.get()), TYPE);
    }

    public static void addRecipes(mezz.jei.api.registration.IRecipeRegistration registration) {
        if (Minecraft.getInstance().level == null) {
            return;
        }
        List<NightmareForgeRecipe> recipes = Minecraft.getInstance().level.getRecipeManager()
                .getAllRecipesFor(com.nightmarecore.registry.ModRecipes.FORGING_TYPE.get());
        registration.addRecipes(TYPE, recipes);
    }

    public static void addCategory(mezz.jei.api.registration.IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new NightmareForgeRecipeCategory(
                registration.getJeiHelpers().getGuiHelper()));
    }

    private static final class IngredientCountOverlay implements IDrawable {

        private final int count;

        private IngredientCountOverlay(int count) {
            this.count = count;
        }

        @Override
        public int getWidth() {
            return 16;
        }

        @Override
        public int getHeight() {
            return 16;
        }

        @Override
        public void draw(GuiGraphics graphics, int x, int y) {
            String text = Integer.toString(this.count);
            Font font = Minecraft.getInstance().font;
            // Same coordinates and shadow as GuiGraphics#renderItemDecorations.
            graphics.drawString(font, text, x + 17 - font.width(text), y + 9, 0xFFFFFF, true);
        }
    }
}
