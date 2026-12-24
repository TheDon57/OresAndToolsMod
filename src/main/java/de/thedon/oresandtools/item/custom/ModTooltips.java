package de.thedon.oresandtools.item.custom;

import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.util.ModTags;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public final class ModTooltips {
    private ModTooltips() {
    }

    public static void append(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Player player,
                              TooltipFlag flag, Consumer<Component> tooltipAdder) {
        if (!(stack.getItem() instanceof TooltipItem item) || !item.hasModTooltip()) {
            return;
        }

        if (!Minecraft.getInstance().hasShiftDown()) {
            tooltipAdder.accept(Component.translatable("tooltip." + OresAndToolsMod.MOD_ID + ".hold_shift"));
            return;
        }

        tooltipAdder.accept(Component.translatable("tooltip." + stack.getItem().getDescriptionId().substring(5)));
        if (stack.is(ModTags.Items.SMELTING_TOOLS)) {
            tooltipAdder.accept(Component.translatable("tooltip." + OresAndToolsMod.MOD_ID + ".auto_smelt"));
            tooltipAdder.accept(Component.translatable("tooltip." + OresAndToolsMod.MOD_ID + ".auto_smelt_off"));
        }
    }
}
