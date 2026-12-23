package de.thedon.oresandtools.item.custom;

import de.thedon.oresandtools.util.ModTags;
import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.function.Consumer;

public class ModItem extends Item {
    private final boolean withTooltip;

    public ModItem(Properties properties, boolean withTooltip) {
        super(properties);
        this.withTooltip = withTooltip;
    }

    @Override
    @ParametersAreNonnullByDefault
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
        if (withTooltip) {
            appendModTooltip(this, stack, tooltipAdder);
        }
        super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
    }

    static void appendModTooltip(Item item, ItemStack stack, Consumer<Component> tooltipAdder) {
        if (!Minecraft.getInstance().hasShiftDown()) {
            tooltipAdder.accept(Component.translatable("tooltip." + OresAndToolsMod.MOD_ID + ".hold_shift"));
            return;
        }

        tooltipAdder.accept(Component.translatable("tooltip." + item.getDescriptionId().substring(5)));
        if (stack.is(ModTags.Items.SMELTING_TOOLS)) {
            tooltipAdder.accept(Component.translatable("tooltip." + OresAndToolsMod.MOD_ID + ".auto_smelt"));
            tooltipAdder.accept(Component.translatable("tooltip." + OresAndToolsMod.MOD_ID + ".auto_smelt_off"));
        }
    }
}
