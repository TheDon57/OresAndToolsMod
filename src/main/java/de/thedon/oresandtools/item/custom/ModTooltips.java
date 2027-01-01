package de.thedon.oresandtools.item.custom;

import de.thedon.oresandtools.util.ExperiencePoints;
import net.minecraft.ChatFormatting;
import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.block.ModBlocks;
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
        // The content of a tome is always shown, without having to hold shift
        if (stack.getItem() instanceof TomeItem tome && player != null) {
            long stored = tome.getStored(player, stack);
            int level = ExperiencePoints.levelOf(stored);
            // "Level 0" would read like an empty tome
            String amount = level == 0 && stored > 0 ? ".stored_below_one" : ".stored_experience";
            tooltipAdder.accept(Component.translatable("tooltip." + OresAndToolsMod.MOD_ID + amount, level)
                    .withStyle(ChatFormatting.GREEN));
        }

        String key = tooltipName(stack);
        if (key == null) {
            return;
        }

        if (!Minecraft.getInstance().hasShiftDown()) {
            tooltipAdder.accept(Component.translatable("tooltip." + OresAndToolsMod.MOD_ID + ".hold_shift"));
            return;
        }

        tooltipAdder.accept(Component.translatable("tooltip." + key));
        if (stack.is(ModTags.Items.SMELTING_TOOLS)) {
            tooltipAdder.accept(Component.translatable("tooltip." + OresAndToolsMod.MOD_ID + ".auto_smelt"));
            tooltipAdder.accept(Component.translatable("tooltip." + OresAndToolsMod.MOD_ID + ".auto_smelt_off"));
        }
    }

    /** What the item's tooltip is called in the language file, or null if it has none. */
    private static String tooltipName(ItemStack stack) {
        // The netherite ingot gets a hint too, because throwing it into lava makes a molten ingot
        if (stack.is(Items.NETHERITE_INGOT)) {
            return OresAndToolsMod.MOD_ID + ".netherite_ingot";
        }
        // A block item, so not a ModItem
        if (stack.is(ModBlocks.URANIUM_BLOCK.asItem())) {
            return OresAndToolsMod.MOD_ID + ".uranium_block";
        }
        if (stack.is(ModBlocks.MOLTEN_BLOCK.asItem())) {
            return OresAndToolsMod.MOD_ID + ".molten_block";
        }
        if (stack.is(ModBlocks.ENDER_BOOKSHELF.asItem())) {
            return OresAndToolsMod.MOD_ID + ".ender_bookshelf";
        }
        if (stack.is(ModBlocks.ENDERITE_ANVIL.asItem())) {
            return OresAndToolsMod.MOD_ID + ".enderite_anvil";
        }
        // What sneaking does with an Ender Bucket can't be guessed
        if (stack.getItem() instanceof ModItem item && item.hasModTooltip() || stack.getItem() instanceof ModArrowItem
                || stack.getItem() instanceof EnderBucketItem) {
            return stack.getItem().getDescriptionId().substring("item.".length());
        }
        return null;
    }
}
