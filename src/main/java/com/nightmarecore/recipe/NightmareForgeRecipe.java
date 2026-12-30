package com.nightmarecore.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.nightmarecore.block.NightmareForgeBlockEntity;
import com.nightmarecore.registry.ModBlocks;
import com.nightmarecore.registry.ModRecipes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class NightmareForgeRecipe implements Recipe<Container> {

    /** Ticks required when a recipe does not specify forge_time (the pre-1.0.1 fixed duration). */
    public static final int DEFAULT_FORGE_TIME = 100;
    public static final int MIN_FORGE_TIME = 1;
    public static final int MAX_FORGE_TIME = 72000;
    public static final int DEFAULT_INGREDIENT_COUNT = 1;
    public static final int MAX_INGREDIENT_COUNT = 64;

    private final ResourceLocation id;
    private final List<Ingredient> ingredients;
    private final List<Integer> ingredientCounts;
    private final int fragmentCost;
    private final int forgeTime;
    private final ItemStack result;

    public NightmareForgeRecipe(ResourceLocation id, List<Ingredient> ingredients,
                                int fragmentCost, ItemStack result) {
        this(id, ingredients, fragmentCost, DEFAULT_FORGE_TIME, result);
    }

    public NightmareForgeRecipe(ResourceLocation id, List<Ingredient> ingredients,
                                int fragmentCost, int forgeTime, ItemStack result) {
        this(id, ingredients, fragmentCost, forgeTime, defaultCounts(ingredients.size()), result);
    }

    /**
     * Creates a forging recipe with one required stack count per ingredient. The counts list is
     * aligned with {@code ingredients}; missing values default to 1 and all values are clamped to
     * 1..64.
     */
    public NightmareForgeRecipe(ResourceLocation id, List<Ingredient> ingredients,
                                int fragmentCost, int forgeTime, List<Integer> ingredientCounts,
                                ItemStack result) {
        this.id = id;
        this.ingredients = List.copyOf(ingredients);
        this.ingredientCounts = normalizeCounts(this.ingredients.size(), ingredientCounts);
        this.fragmentCost = Math.max(1, fragmentCost);
        this.forgeTime = Math.max(MIN_FORGE_TIME, Math.min(MAX_FORGE_TIME, forgeTime));
        this.result = result.copy();
    }

    private static List<Integer> defaultCounts(int size) {
        List<Integer> counts = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            counts.add(DEFAULT_INGREDIENT_COUNT);
        }
        return counts;
    }

    private static List<Integer> normalizeCounts(int size, List<Integer> counts) {
        List<Integer> normalized = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            Integer supplied = counts != null && i < counts.size() ? counts.get(i) : null;
            int count = supplied == null ? DEFAULT_INGREDIENT_COUNT : supplied;
            normalized.add(Math.max(1, Math.min(MAX_INGREDIENT_COUNT, count)));
        }
        return List.copyOf(normalized);
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.addAll(this.ingredients);
        return list;
    }

    public int getFragmentCost() {
        return this.fragmentCost;
    }

    /** Required stack count for each entry returned by {@link #getIngredients()}. */
    public List<Integer> getIngredientCounts() {
        return this.ingredientCounts;
    }

    public int getIngredientCount(int index) {
        return this.ingredientCounts.get(index);
    }

    /** Forging duration in game ticks (20 ticks = 1 second). */
    public int getForgeTime() {
        return this.forgeTime;
    }

    public ItemStack getResult() {
        return this.result;
    }

    @Override
    public boolean matches(Container container, Level level) {
        return this.matchInputCounts(container) != null;
    }

    /**
     * Returns the required consumption count for every forge input slot, or {@code null} if this
     * recipe does not match. Matching is a bipartite assignment between recipe ingredients and the
     * non-empty input slots, considering both the ingredient and each slot's stack count. Extra
     * occupied slots are allowed and are left untouched: a recipe matches whenever the grid
     * contains enough items to satisfy its own ingredient list, even when it also contains items
     * intended for another recipe.
     */
    public int[] matchInputCounts(Container container) {
        int inputCount = 0;
        for (int i = 0; i < NightmareForgeBlockEntity.INPUT_COUNT; i++) {
            if (!container.getItem(NightmareForgeBlockEntity.INPUT_START + i).isEmpty()) {
                inputCount++;
            }
        }
        if (this.ingredients.isEmpty() || inputCount < this.ingredients.size()) {
            return null;
        }
        int[] slotToIngredient = new int[NightmareForgeBlockEntity.INPUT_COUNT];
        Arrays.fill(slotToIngredient, -1);
        for (int ingredientIndex = 0; ingredientIndex < this.ingredients.size(); ingredientIndex++) {
            boolean[] visited = new boolean[NightmareForgeBlockEntity.INPUT_COUNT];
            if (!this.augmentIngredient(ingredientIndex, container, visited, slotToIngredient)) {
                return null;
            }
        }
        int[] matchedCounts = new int[NightmareForgeBlockEntity.INPUT_COUNT];
        for (int slot = 0; slot < NightmareForgeBlockEntity.INPUT_COUNT; slot++) {
            int ingredientIndex = slotToIngredient[slot];
            if (ingredientIndex >= 0) {
                matchedCounts[slot] = this.ingredientCounts.get(ingredientIndex);
            }
        }
        return matchedCounts;
    }

    private boolean augmentIngredient(int ingredientIndex, Container container, boolean[] visited,
                                      int[] slotToIngredient) {
        Ingredient ingredient = this.ingredients.get(ingredientIndex);
        int required = this.ingredientCounts.get(ingredientIndex);
        for (int slot = 0; slot < NightmareForgeBlockEntity.INPUT_COUNT; slot++) {
            if (visited[slot]) {
                continue;
            }
            ItemStack stack = container.getItem(NightmareForgeBlockEntity.INPUT_START + slot);
            if (stack.isEmpty() || stack.getCount() < required || !ingredient.test(stack)) {
                continue;
            }
            visited[slot] = true;
            int previousIngredient = slotToIngredient[slot];
            if (previousIngredient == -1
                    || this.augmentIngredient(previousIngredient, container, visited, slotToIngredient)) {
                slotToIngredient[slot] = ingredientIndex;
                return true;
            }
        }
        return false;
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        return this.result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return this.result.copy();
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModBlocks.NIGHTMARE_FORGE_ITEM.get());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.FORGING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.FORGING_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<NightmareForgeRecipe> {

        @Override
        public NightmareForgeRecipe fromJson(ResourceLocation id, JsonObject json) {
            JsonArray array = GsonHelper.getAsJsonArray(json, "ingredients");
            List<Ingredient> ingredients = new ArrayList<>();
            List<Integer> ingredientCounts = new ArrayList<>();
            for (JsonElement element : array) {
                JsonElement ingredientJson = element;
                int count = DEFAULT_INGREDIENT_COUNT;
                if (element.isJsonObject()) {
                    JsonObject entry = element.getAsJsonObject();
                    if (entry.has("ingredient")) {
                        // KubeJS InputItem format for counts > 1:
                        // {"count": 3, "ingredient": {"item": "minecraft:iron_ingot"}}
                        ingredientJson = entry.get("ingredient");
                        count = GsonHelper.getAsInt(entry, "count", DEFAULT_INGREDIENT_COUNT);
                    } else if (entry.has("count")) {
                        // Also accept the count directly on an item/tag ingredient object.
                        count = GsonHelper.getAsInt(entry, "count", DEFAULT_INGREDIENT_COUNT);
                    }
                }
                ingredients.add(Ingredient.fromJson(ingredientJson));
                ingredientCounts.add(count);
            }
            int cost = GsonHelper.getAsInt(json, "fragment_cost", 4);
            int forgeTime = GsonHelper.getAsInt(json, "forge_time", DEFAULT_FORGE_TIME);
            JsonObject resultJson = GsonHelper.getAsJsonObject(json, "result");
            ItemStack result = new ItemStack(
                    net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(
                            new ResourceLocation(GsonHelper.getAsString(resultJson, "item"))),
                    GsonHelper.getAsInt(resultJson, "count", 1));
            return new NightmareForgeRecipe(id, ingredients, cost, forgeTime, ingredientCounts, result);
        }

        @Override
        public NightmareForgeRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            int size = buf.readVarInt();
            List<Ingredient> ingredients = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                ingredients.add(Ingredient.fromNetwork(buf));
            }
            List<Integer> ingredientCounts = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                ingredientCounts.add(buf.readVarInt());
            }
            int cost = buf.readVarInt();
            int forgeTime = buf.readVarInt();
            ItemStack result = buf.readItem();
            return new NightmareForgeRecipe(id, ingredients, cost, forgeTime, ingredientCounts, result);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, NightmareForgeRecipe recipe) {
            buf.writeVarInt(recipe.ingredients.size());
            for (Ingredient ingredient : recipe.ingredients) {
                ingredient.toNetwork(buf);
            }
            for (int count : recipe.ingredientCounts) {
                buf.writeVarInt(count);
            }
            buf.writeVarInt(recipe.fragmentCost);
            buf.writeVarInt(recipe.forgeTime);
            buf.writeItem(recipe.result);
        }
    }
}
