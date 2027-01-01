package de.thedon.oresandtools.item.custom;

import java.util.stream.Stream;
import java.util.List;
import de.thedon.oresandtools.item.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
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

/**
 * The few tooltips there are. As in vanilla, most things are there to be discovered, and the advancements give hints.
 */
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

        List<String> lines = lines(stack);
        if (lines.isEmpty()) {
            return;
        }

        if (!Minecraft.getInstance().hasShiftDown()) {
            tooltipAdder.accept(Component.translatable("tooltip." + OresAndToolsMod.MOD_ID + ".hold_shift"));
            return;
        }

        lines.forEach(line -> tooltipAdder.accept(Component.translatable("tooltip." + OresAndToolsMod.MOD_ID + "." + line)));
    }

    /** The texts of the item's tooltip, as they are called in the language file. */
    private static List<String> lines(ItemStack stack) {
        if (stack.is(ModTags.Items.SMELTING_TOOLS)) {
            return List.of("auto_smelt", "auto_smelt_off");
        }
        // The netherite ingot gets a hint too, because throwing it into lava makes a molten ingot
        if (stack.is(Items.NETHERITE_INGOT)) {
            return List.of("netherite_ingot");
        }
        if (stack.is(ModBlocks.URANIUM_BLOCK.asItem())) {
            return List.of("uranium_block");
        }
        if (stack.is(ModBlocks.MOLTEN_BLOCK.asItem())) {
            return List.of("molten_block");
        }
        // Uranium jokes, what the wings are for, and what sneaking does with these, which can't be guessed
        boolean named = stack.getItem() instanceof EnderBucketItem
                || Stream.of(ModItems.RAW_URANIUM, ModItems.URANIUM_NUGGET, ModItems.URANIUM_INGOT,
                        ModItems.DRAGON_WINGS, ModItems.MAGNET)
                .anyMatch(item -> stack.is(item.get()));
        return named ? List.of(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath()) : List.of();
    }
}
