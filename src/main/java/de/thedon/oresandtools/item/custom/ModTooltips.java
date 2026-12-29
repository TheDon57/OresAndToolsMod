package de.thedon.oresandtools.item.custom;

import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.util.ModTags;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public final class ModTooltips {
    private ModTooltips() {
    }

    public static void append(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Player player,
                              TooltipFlag flag, Consumer<Component> tooltipAdder) {
        // The netherite ingot gets a hint too, because throwing it into lava makes a molten ingot
        boolean netheriteIngot = stack.is(Items.NETHERITE_INGOT);
        if (!netheriteIngot && !(stack.getItem() instanceof ModItem item && item.hasModTooltip())) {
            return;
        }

        if (!Minecraft.getInstance().hasShiftDown()) {
            tooltipAdder.accept(Component.translatable("tooltip." + OresAndToolsMod.MOD_ID + ".hold_shift"));
            return;
        }

        String key = netheriteIngot
                ? OresAndToolsMod.MOD_ID + ".netherite_ingot"
                : stack.getItem().getDescriptionId().substring(5);
        tooltipAdder.accept(Component.translatable("tooltip." + key));
        if (stack.is(ModTags.Items.SMELTING_TOOLS)) {
            tooltipAdder.accept(Component.translatable("tooltip." + OresAndToolsMod.MOD_ID + ".auto_smelt"));
            tooltipAdder.accept(Component.translatable("tooltip." + OresAndToolsMod.MOD_ID + ".auto_smelt_off"));
        }
    }
}
