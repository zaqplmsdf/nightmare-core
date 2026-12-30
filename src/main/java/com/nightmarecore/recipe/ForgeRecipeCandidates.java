package com.nightmarecore.recipe;

import com.nightmarecore.registry.ModRecipes;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;

/**
 * Finds every forging recipe that matches the current 3x3 inputs. JEI and the
 * client screen need the same deterministic order as the server so a product
 * index means the same thing everywhere; sorting by recipe id provides that.
 */
public final class ForgeRecipeCandidates {

    public static List<NightmareForgeRecipe> find(Level level, Container inputs) {
        if (level == null) {
            return List.of();
        }
        return level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.FORGING_TYPE.get())
                .stream()
                .filter(recipe -> recipe.matches(inputs, level))
                .sorted(Comparator.comparing(recipe -> recipe.getId().toString()))
                .toList();
    }

    public static int indexOf(List<NightmareForgeRecipe> candidates, String recipeId) {
        if (recipeId == null || recipeId.isEmpty()) {
            return -1;
        }
        for (int i = 0; i < candidates.size(); i++) {
            if (candidates.get(i).getId().toString().equals(recipeId)) {
                return i;
            }
        }
        return -1;
    }

    private ForgeRecipeCandidates() {
    }
}
