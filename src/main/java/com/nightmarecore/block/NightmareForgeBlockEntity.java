package com.nightmarecore.block;

import com.nightmarecore.menu.NightmareForgeMenu;
import com.nightmarecore.registry.ModBlockEntities;
import com.nightmarecore.registry.ModBlocks;
import com.nightmarecore.registry.ModRecipes;
import com.nightmarecore.recipe.NightmareForgeRecipe;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.MenuProvider;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

public class NightmareForgeBlockEntity extends BlockEntity implements Container, ContainerData, MenuProvider {

    public static final int FUEL_SLOT = 0;
    public static final int INPUT_START = 1;
    public static final int INPUT_COUNT = 9;
    public static final int OUTPUT_SLOT = 10;
    public static final int SLOT_COUNT = 11;
    /** Maximum stored Nightmare Value (fuel). */
    public static final int MAX_STORED_FUEL = 640;
    /** One Nightmare Matter is worth this much stored Nightmare Value. */
    public static final int NIGHTMARE_VALUE_PER_MATTER = 10;

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private int progress;
    private int forgeTime = NightmareForgeRecipe.DEFAULT_FORGE_TIME;
    private String activeRecipeId = "";
    private int storedFuel;
    private final LazyOptional<IItemHandler> itemHandler = LazyOptional.of(() -> new InvWrapper(this));

    public NightmareForgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NIGHTMARE_FORGE.get(), pos, state);
    }

    public void tick() {
        Level level = this.level;
        if (level == null || level.isClientSide) {
            return;
        }

        // Fuel items inserted while the capacity was full (or loaded from an
        // older save) are converted as soon as there is room again.
        this.absorbFuelFromSlot();

        Optional<NightmareForgeRecipe> found = level.getRecipeManager()
                .getRecipeFor(ModRecipes.FORGING_TYPE.get(), this, level);
        if (found.isEmpty()) {
            this.resetProgress();
            return;
        }

        NightmareForgeRecipe recipe = found.get();
        if (!canOutput(recipe.getResult()) || !hasFuel(recipe.getFragmentCost())) {
            this.resetProgress();
            return;
        }

        String recipeId = recipe.getId().toString();
        if (!recipeId.equals(this.activeRecipeId)) {
            // Saves from 1.0.0 and earlier have progress but no ActiveRecipe tag. Preserve that
            // in-flight progress once; any later recipe switch starts from zero.
            boolean resumingLegacyProgress = this.activeRecipeId.isEmpty() && this.progress > 0;
            this.activeRecipeId = recipeId;
            if (!resumingLegacyProgress) {
                this.progress = 0;
            }
        }
        this.forgeTime = recipe.getForgeTime();

        this.progress++;
        if (this.progress >= this.forgeTime) {
            this.progress = 0;
            this.activeRecipeId = "";
            this.craft(recipe);
        }
        this.setChanged();
    }

    private void resetProgress() {
        boolean changed = false;
        if (this.progress != 0) {
            this.progress = 0;
            changed = true;
        }
        if (!this.activeRecipeId.isEmpty()) {
            this.activeRecipeId = "";
            changed = true;
        }
        if (changed) {
            this.setChanged();
        }
    }

    private boolean hasFuel(int cost) {
        return this.storedFuel >= cost;
    }

    private static int unitFuelValue(ItemStack stack) {
        if (stack.is(com.nightmarecore.registry.ModItems.NIGHTMARE_FRAGMENT.get())) {
            return 1;
        }
        if (stack.is(com.nightmarecore.registry.ModItems.NIGHTMARE_MATTER.get())) {
            return NIGHTMARE_VALUE_PER_MATTER;
        }
        return 0;
    }

    /**
     * Automatically converts fuel-slot items into stored Nightmare Value:
     * one nightmare fragment = 1, one nightmare matter = 10. Stored value is
     * capped at {@link #MAX_STORED_FUEL}; items that do not fit stay in the
     * fuel slot and are converted later when capacity becomes available.
     */
    private void absorbFuelFromSlot() {
        ItemStack fuel = this.items.get(FUEL_SLOT);
        if (fuel.isEmpty() || this.storedFuel >= MAX_STORED_FUEL) {
            return;
        }
        int unit = unitFuelValue(fuel);
        if (unit <= 0) {
            return;
        }
        int count = Math.min(fuel.getCount(), (MAX_STORED_FUEL - this.storedFuel) / unit);
        if (count <= 0) {
            return;
        }
        this.storedFuel += count * unit;
        fuel.shrink(count);
        if (fuel.isEmpty()) {
            this.items.set(FUEL_SLOT, ItemStack.EMPTY);
        }
        this.setChanged();
    }

    /** Consumes exactly {@code cost} stored Nightmare Value for one craft. */
    private boolean consumeFuel(int cost) {
        if (this.storedFuel < cost) {
            return false;
        }
        this.storedFuel -= cost;
        return true;
    }

    private boolean canOutput(ItemStack result) {
        ItemStack output = this.getItem(OUTPUT_SLOT);
        if (output.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameTags(output, result)
                && output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    private void craft(NightmareForgeRecipe recipe) {
        int[] requiredCounts = recipe.matchInputCounts(this);
        if (requiredCounts == null) {
            return;
        }
        if (!this.consumeFuel(recipe.getFragmentCost())) {
            return;
        }
        for (int offset = 0; offset < INPUT_COUNT; offset++) {
            int required = requiredCounts[offset];
            if (required <= 0) {
                continue;
            }
            int slot = INPUT_START + offset;
            ItemStack stack = this.getItem(slot);
            if (!stack.isEmpty()) {
                this.removeItem(slot, Math.min(required, stack.getCount()));
            }
        }

        ItemStack result = recipe.getResult().copy();
        ItemStack output = this.getItem(OUTPUT_SLOT);
        if (output.isEmpty()) {
            this.setItem(OUTPUT_SLOT, result);
        } else {
            output.grow(result.getCount());
        }
        this.setChanged();
    }

    public int getProgress() {
        return this.progress;
    }

    public int getMaxProgress() {
        return this.forgeTime;
    }

    @Override
    public int getCount() {
        return 3;
    }

    @Override
    public int get(int index) {
        if (index == 0) {
            return this.progress;
        }
        if (index == 1) {
            return this.forgeTime;
        }
        if (index == 2) {
            return this.storedFuel;
        }
        return 0;
    }

    @Override
    public void set(int index, int value) {
        if (index == 0) {
            this.progress = value;
        } else if (index == 1) {
            this.forgeTime = Math.max(NightmareForgeRecipe.MIN_FORGE_TIME,
                    Math.min(NightmareForgeRecipe.MAX_FORGE_TIME, value));
        } else if (index == 2) {
            this.storedFuel = Math.max(0, Math.min(MAX_STORED_FUEL, value));
        }
    }

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    @Override
    public boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = ContainerHelper.removeItem(this.items, slot, amount);
        if (!stack.isEmpty()) {
            this.setChanged();
        }
        return stack;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        if (slot == FUEL_SLOT && this.level != null && !this.level.isClientSide) {
            this.absorbFuelFromSlot();
        }
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        if (this.level == null || this.level.getBlockEntity(this.worldPosition) != this) {
            return false;
        }
        return player.distanceToSqr(this.worldPosition.getX() + 0.5D,
                this.worldPosition.getY() + 0.5D, this.worldPosition.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public void clearContent() {
        this.items.clear();
        this.storedFuel = 0;
        this.setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == OUTPUT_SLOT) {
            return false;
        }
        if (slot == FUEL_SLOT) {
            return stack.is(com.nightmarecore.registry.ModItems.NIGHTMARE_FRAGMENT.get())
                    || stack.is(com.nightmarecore.registry.ModItems.NIGHTMARE_MATTER.get());
        }
        return true;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, this.items);
        tag.putInt("Progress", this.progress);
        tag.putInt("ForgeTime", this.forgeTime);
        tag.putString("ActiveRecipe", this.activeRecipeId);
        tag.putInt("StoredFuel", this.storedFuel);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.items.clear();
        ContainerHelper.loadAllItems(tag, this.items);
        this.progress = Math.max(0, tag.getInt("Progress"));
        this.forgeTime = tag.contains("ForgeTime")
                ? Math.max(NightmareForgeRecipe.MIN_FORGE_TIME,
                        Math.min(NightmareForgeRecipe.MAX_FORGE_TIME, tag.getInt("ForgeTime")))
                : NightmareForgeRecipe.DEFAULT_FORGE_TIME;
        this.activeRecipeId = tag.getString("ActiveRecipe");
        this.storedFuel = Math.max(0, Math.min(MAX_STORED_FUEL, tag.getInt("StoredFuel")));
    }

    @Override
    public void setChanged() {
        super.setChanged();
    }

    public void dropContents() {
        if (this.level == null) {
            return;
        }
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(this.level,
                        this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), stack);
            }
        }
        this.items.clear();
        int fuel = this.storedFuel;
        this.storedFuel = 0;
        // When the altar is broken, stored Nightmare Value is returned as
        // Nightmare Matter first (10 value per matter); only the remainder
        // below 10 is dropped as individual Nightmare Fragments.
        int matterCount = fuel / NIGHTMARE_VALUE_PER_MATTER;
        int fragmentCount = fuel % NIGHTMARE_VALUE_PER_MATTER;
        while (matterCount > 0) {
            int count = Math.min(matterCount, 64);
            net.minecraft.world.Containers.dropItemStack(this.level,
                    this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(),
                    new ItemStack(com.nightmarecore.registry.ModItems.NIGHTMARE_MATTER.get(), count));
            matterCount -= count;
        }
        while (fragmentCount > 0) {
            int count = Math.min(fragmentCount, 64);
            net.minecraft.world.Containers.dropItemStack(this.level,
                    this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(),
                    new ItemStack(com.nightmarecore.registry.ModItems.NIGHTMARE_FRAGMENT.get(), count));
            fragmentCount -= count;
        }
    }

    public int getStoredFuel() {
        return this.storedFuel;
    }

    public Component getDisplayName() {
        return Component.translatable("container.nightmare_core.nightmare_forge");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new NightmareForgeMenu(id, inventory, this, this);
    }

    public LazyOptional<IItemHandler> getItemHandler() {
        return this.itemHandler;
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        this.itemHandler.invalidate();
    }

    @Override
    public <T> LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> cap,
                                             net.minecraft.core.Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return this.itemHandler.cast();
        }
        return super.getCapability(cap, side);
    }
}
