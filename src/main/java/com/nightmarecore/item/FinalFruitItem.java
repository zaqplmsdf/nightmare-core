package com.nightmarecore.item;

import com.nightmarecore.CurioSlots;
import com.nightmarecore.menu.FinalFruitMenu;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/**
 * Developer-only debug trinket. It can occupy either the standard Curios charm
 * slot or one of the core's blessing slots. By default it suppresses all seven
 * curses; Shift + right-click opens a small selector that is stored per stack.
 */
public class FinalFruitItem extends Item implements ICurioItem {

    public FinalFruitItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, new SimpleMenuProvider(
                            (id, inventory, ignored) -> new FinalFruitMenu(id, inventory, hand),
                            Component.translatable("gui.nightmare_core.final_fruit.title")),
                    buffer -> buffer.writeEnum(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        return (CurioSlots.CHARM.equals(slotContext.identifier())
                || CurioSlots.BLESSING.equals(slotContext.identifier()))
                && !slotContext.cosmetic()
                && slotContext.entity() != null;
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        // Curios equips on right-click before Item#use runs. Disable that path so
        // Shift + right-click is always reserved for the curse selector.
        return false;
    }

    @Override
    public ICurio.DropRule getDropRule(SlotContext slotContext, DamageSource source,
                                       int lootingLevel, boolean recentlyHit, ItemStack stack) {
        return BlessingItem.keepOnDeath(slotContext)
                ? ICurio.DropRule.ALWAYS_KEEP : ICurio.DropRule.DEFAULT;
    }

    @Override
    public ICurio.SoundInfo getEquipSound(SlotContext slotContext, ItemStack stack) {
        return new ICurio.SoundInfo(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 0.8F);
    }

    @Override
    public List<Component> getAttributesTooltip(List<Component> tooltip, ItemStack stack) {
        return List.of();
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.nightmare_core.final_fruit.debug")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        tooltip.add(Component.translatable("tooltip.nightmare_core.final_fruit.slot")
                .withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.translatable("tooltip.nightmare_core.final_fruit.effect")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.nightmare_core.final_fruit.stack_note")
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.nightmare_core.final_fruit.flavor")
                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.ITALIC));
        tooltip.add(Component.empty());

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> com.nightmarecore.client.ClientFinalFruitTooltip.append(tooltip, stack));

        tooltip.add(Component.translatable("tooltip.nightmare_core.final_fruit.gui_hint")
                .withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("tooltip.nightmare_core.final_fruit.no_recipe")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }
}
