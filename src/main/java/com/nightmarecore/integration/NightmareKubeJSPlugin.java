package com.nightmarecore.integration;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.nightmarecore.NightmareCore;
import com.nightmarecore.recipe.NightmareForgeRecipe;
import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.item.InputItem;
import dev.latvian.mods.kubejs.item.OutputItem;
import dev.latvian.mods.kubejs.recipe.RecipeJS;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentWithParent;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.NumberComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RegisterRecipeSchemasEvent;
import net.minecraft.resources.ResourceLocation;

/**
 * KubeJS schema for nightmare_core:forging.
 *
 * Script example:
 * ServerEvents.recipes(event => {
 *   event.recipes.nightmare_core.forging(
 *     ['minecraft:diamond', 'minecraft:nether_star'],
 *     16,
 *     'minecraft:diamond_sword',
 *     200
 *   )
 * })
 *
 * The fourth argument, forge_time, is optional and defaults to 100 ticks. Existing three-argument
 * scripts therefore keep working and use the 5-second pre-1.0.1 duration.
 */
public class NightmareKubeJSPlugin extends KubeJSPlugin {

    /**
     * KubeJS's stock INPUT_ARRAY writes only the ingredient and discards InputItem.count. This
     * component keeps the normal item/tag reading while writing counted inputs in the same wrapper
     * shape as InputItem.toJsonJS(false): {"count":N,"ingredient":{...}} for counts above one.
     */
    private static final RecipeComponent<InputItem[]> COUNTED_INPUT_ARRAY =
            new RecipeComponentWithParent<InputItem[]>() {
                @Override
                public RecipeComponent<InputItem[]> parentComponent() {
                    return ItemComponents.INPUT_ARRAY;
                }

                @Override
                public JsonElement write(RecipeJS recipe, InputItem[] value) {
                    JsonArray array = new JsonArray();
                    for (InputItem item : value) {
                        if (item.count <= 1) {
                            array.add(item.ingredient.toJson());
                        } else {
                            JsonObject wrapped = new JsonObject();
                            wrapped.addProperty("count", item.count);
                            wrapped.add("ingredient", item.ingredient.toJson());
                            array.add(wrapped);
                        }
                    }
                    return array;
                }
            };

    private static final RecipeKey<InputItem[]> INGREDIENTS =
            COUNTED_INPUT_ARRAY.key("ingredients");
    private static final RecipeKey<Integer> FRAGMENT_COST =
            NumberComponent.INT.key("fragment_cost");
    private static final RecipeKey<OutputItem> RESULT =
            ItemComponents.OUTPUT.key("result");
    private static final RecipeKey<Integer> FORGE_TIME =
            NumberComponent.INT.key("forge_time").optional(NightmareForgeRecipe.DEFAULT_FORGE_TIME);

    @Override
    public void registerRecipeSchemas(RegisterRecipeSchemasEvent event) {
        event.register(new ResourceLocation(NightmareCore.MOD_ID, "forging"),
                new RecipeSchema(INGREDIENTS, FRAGMENT_COST, RESULT, FORGE_TIME));
    }
}
