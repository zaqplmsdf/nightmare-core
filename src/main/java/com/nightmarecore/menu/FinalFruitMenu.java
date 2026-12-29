package com.nightmarecore.menu;

import com.nightmarecore.CurseType;
import com.nightmarecore.registry.ModItems;
import com.nightmarecore.registry.ModMenuTypes;
import com.nightmarecore.util.FinalFruitUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;

/**
 * Slotless container menu used by the developer debug fruit. Curse toggles use
 * vanilla's container-button packet, so no custom network channel is needed.
 * Only the server mutates the held stack's NBT; the mask data slot keeps the
 * client screen in sync through the normal container protocol.
 */
public class FinalFruitMenu extends AbstractContainerMenu {

    public static final int TOGGLE_BASE = 0;
    public static final int SUPPRESS_ALL_BUTTON = CurseType.values().length;
    public static final int CLEAR_ALL_BUTTON = SUPPRESS_ALL_BUTTON + 1;

    private final Player owner;
    private final InteractionHand hand;
    private int mask;
    private final ContainerData maskData = new ContainerData() {
        @Override
        public int get(int index) {
            return index == 0 ? FinalFruitMenu.this.mask : 0;
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                FinalFruitMenu.this.mask = FinalFruitUtil.normalizeMask(value);
            }
        }

        @Override
        public int getCount() {
            return 1;
        }
    };

    public FinalFruitMenu(int id, Inventory inventory, InteractionHand hand) {
        super(ModMenuTypes.FINAL_FRUIT.get(), id);
        this.owner = inventory.player;
        this.hand = hand;
        this.mask = FinalFruitUtil.getMask(inventory.player.getItemInHand(hand));
        this.addDataSlots(this.maskData);
    }

    public FinalFruitMenu(int id, Inventory inventory, FriendlyByteBuf buffer) {
        this(id, inventory, buffer.readEnum(InteractionHand.class));
    }

    public int getMask() {
        return FinalFruitUtil.normalizeMask(this.mask);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (player != this.owner
                || !(player instanceof ServerPlayer)
                || id < TOGGLE_BASE
                || id > CLEAR_ALL_BUTTON
                || !this.stillValid(player)) {
            return false;
        }

        ItemStack stack = player.getItemInHand(this.hand);
        if (!stack.is(ModItems.FINAL_FRUIT.get())) {
            return false;
        }

        int next = FinalFruitUtil.getMask(stack);
        if (id == SUPPRESS_ALL_BUTTON) {
            next = FinalFruitUtil.allMask();
        } else if (id == CLEAR_ALL_BUTTON) {
            next = 0;
        } else {
            next ^= FinalFruitUtil.bit(CurseType.values()[id]);
        }

        FinalFruitUtil.setMask(stack, next);
        this.mask = FinalFruitUtil.normalizeMask(next);
        if (player instanceof ServerPlayer serverPlayer) {
            // NBT changed in place, so explicitly refresh both sync channels:
            // the open menu receives the mask data slot and the regular
            // inventory menu receives the updated held stack.
            serverPlayer.getInventory().setChanged();
            serverPlayer.inventoryMenu.broadcastChanges();
        }
        this.broadcastChanges();
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return player == this.owner
                && player.isAlive()
                && player.getItemInHand(this.hand).is(ModItems.FINAL_FRUIT.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.getInventory().setChanged();
            // The close packet is queued before this hook. Send the full
            // inventory after it so an offhand stack (whose slot packet would
            // have been ignored while this menu was active) receives the new
            // NBT immediately as well.
            serverPlayer.inventoryMenu.sendAllDataToRemote();
        }
    }
}
