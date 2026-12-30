package com.nightmarecore.menu;

import com.nightmarecore.block.NightmareForgeBlockEntity;
import com.nightmarecore.registry.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class NightmareForgeMenu extends AbstractContainerMenu {

    public static final int PREVIOUS_PRODUCT_BUTTON = 0;
    public static final int NEXT_PRODUCT_BUTTON = 1;
    public static final int START_PRODUCT_BUTTON = 2;
    private static final int PLAYER_SLOTS = 36;
    private final Container container;
    private final ContainerData data;
    private final NightmareForgeBlockEntity forge;

    public NightmareForgeMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, resolve(inventory, buf.readBlockPos()));
    }

    private NightmareForgeMenu(int id, Inventory inventory, ClientHolder holder) {
        this(id, inventory, holder.container, holder.data, holder.forge);
    }

    public NightmareForgeMenu(int id, Inventory inventory,
                              NightmareForgeBlockEntity forge, ContainerData data) {
        this(id, inventory, (Container) forge, data, forge);
    }

    private NightmareForgeMenu(int id, Inventory inventory, Container container, ContainerData data,
                               NightmareForgeBlockEntity forge) {
        super(ModMenuTypes.NIGHTMARE_FORGE.get(), id);
        this.container = container;
        this.data = data;
        this.forge = forge;

        this.addSlot(new Slot(container, NightmareForgeBlockEntity.FUEL_SLOT, 8, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(com.nightmarecore.registry.ModItems.NIGHTMARE_FRAGMENT.get())
                        || stack.is(com.nightmarecore.registry.ModItems.NIGHTMARE_MATTER.get());
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int index = NightmareForgeBlockEntity.INPUT_START + row * 3 + col;
                this.addSlot(new Slot(container, index, 30 + col * 18, 17 + row * 18));
            }
        }

        this.addSlot(new Slot(container, NightmareForgeBlockEntity.OUTPUT_SLOT, 116, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }

        this.addDataSlots(data);
    }

    private static ClientHolder resolve(Inventory inventory, net.minecraft.core.BlockPos pos) {
        BlockEntity blockEntity = inventory.player.level().getBlockEntity(pos);
        if (blockEntity instanceof NightmareForgeBlockEntity forge) {
            return new ClientHolder(forge, forge, forge);
        }
        return new ClientHolder(new SimpleContainer(NightmareForgeBlockEntity.SLOT_COUNT),
                new SimpleContainerData(NightmareForgeBlockEntity.DATA_COUNT), null);
    }

    public int getProgress() {
        return this.data.get(0);
    }

    public int getMaxProgress() {
        return Math.max(1, this.data.get(1));
    }

    public int getStoredFuel() {
        return Math.max(0, Math.min(NightmareForgeBlockEntity.MAX_STORED_FUEL, this.data.get(2)));
    }

    public int getMaxStoredFuel() {
        return NightmareForgeBlockEntity.MAX_STORED_FUEL;
    }

    public int getCandidateCount() {
        return Math.max(0, this.data.get(3));
    }

    public int getSelectedCandidateIndex() {
        return this.data.get(4);
    }

    public boolean isForgeArmed() {
        return this.data.get(5) != 0;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (this.forge == null
                || id < PREVIOUS_PRODUCT_BUTTON
                || id > START_PRODUCT_BUTTON
                || !this.stillValid(player)) {
            return false;
        }
        boolean changed;
        if (id == START_PRODUCT_BUTTON) {
            changed = this.forge.startSelectedProduct();
        } else {
            changed = this.forge.cycleProduct(id == NEXT_PRODUCT_BUTTON);
        }
        if (changed) {
            this.broadcastChanges();
        }
        return changed;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if (index == NightmareForgeBlockEntity.OUTPUT_SLOT) {
                if (!this.moveItemStackTo(stack, 11, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (index >= NightmareForgeBlockEntity.INPUT_START
                    && index < NightmareForgeBlockEntity.INPUT_START + NightmareForgeBlockEntity.INPUT_COUNT) {
                if (!this.moveItemStackTo(stack, 11, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (index == NightmareForgeBlockEntity.FUEL_SLOT) {
                if (!this.moveItemStackTo(stack, 11, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (stack.is(com.nightmarecore.registry.ModItems.NIGHTMARE_FRAGMENT.get())
                        || stack.is(com.nightmarecore.registry.ModItems.NIGHTMARE_MATTER.get())) {
                    if (!this.moveItemStackTo(stack, NightmareForgeBlockEntity.FUEL_SLOT,
                            NightmareForgeBlockEntity.FUEL_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(stack, NightmareForgeBlockEntity.INPUT_START,
                        NightmareForgeBlockEntity.INPUT_START + NightmareForgeBlockEntity.INPUT_COUNT, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (stack.getCount() == result.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, stack);
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    private record ClientHolder(Container container, ContainerData data,
                                NightmareForgeBlockEntity forge) {
    }
}
