package de.thedon.oresandtools.screen.custom;

import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.block.ModBlocks;
import de.thedon.oresandtools.enchanting.AdvancedEnchanting;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentNames;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * The Advanced Enchanting Table: the item and the material on the left, the enchantments it could take in a list and
 * next to it the levels of the selected one. A click on a level enchants right away, on the level the item already has
 * it removes the enchantment. Those not discovered yet are only listed in the runes of vanilla's table.
 */
public class AdvancedEnchantingScreen extends AbstractContainerScreen<AdvancedEnchantingMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "textures/gui/advanced_enchanting.png");
    private static final String KEY = "container." + OresAndToolsMod.MOD_ID + ".advanced_enchanting.";

    // These have to fit the texture, see tools/generate_textures.py
    private static final int LIST_X = 40;
    private static final int LIST_Y = 18;
    private static final int LIST_WIDTH = 118;
    private static final int ROW_HEIGHT = 11;
    private static final int ROWS = 10;
    private static final int SCROLLBAR_X = 160;
    private static final int SCROLLBAR_WIDTH = 6;
    private static final int THUMB_HEIGHT = 15;
    private static final int LEVEL_X = 170;
    private static final int LEVEL_WIDTH = 70;
    private static final int LEVEL_HEIGHT = 20;
    private static final int LEVEL_STEP = 22;
    private static final int LEVEL_BUTTONS = 5;

    private static final int TEXT = 0xFFE9DDF2;
    private static final int TEXT_DIM = 0xFF75687F;
    private static final int TEXT_CONFLICT = 0xFF9C4A5C;
    private static final int TEXT_CURSE = 0xFFE0707A;
    private static final int TEXT_ON_ITEM = 0xFF8FE0C0;
    private static final int TEXT_REMOVE = 0xFFFF8A8A;

    private @Nullable Holder<Enchantment> selected;
    private int scroll;
    private boolean scrolling;

    public AdvancedEnchantingScreen(AdvancedEnchantingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 248, 222);
        inventoryLabelX = 44;
        inventoryLabelY = 130;
    }

    /* Why the table won't put a level on the item, or empty if it will */
    private Optional<Component> problem(Holder<Enchantment> enchantment, int level) {
        ItemStack item = menu.item();
        if (level <= AdvancedEnchanting.levelOn(item, enchantment)) {
            return Optional.of(Component.translatable(
                    KEY + (level >= AdvancedEnchanting.maxLevel(enchantment) ? "maxed" : "present")));
        }
        Optional<Holder<Enchantment>> conflict = AdvancedEnchanting.conflict(item, enchantment);
        if (conflict.isPresent()) {
            return Optional.of(Component.translatable(KEY + "conflict", conflict.get().value().description()));
        }
        int needed = AdvancedEnchanting.tier(enchantment, level).shelves();
        return menu.shelves() < needed
                ? Optional.of(Component.translatable(KEY + "needs_shelves", needed))
                : Optional.empty();
    }

    /* The level an enchantment would get next, which decides where it stands in the list and how it looks */
    private int nextLevel(Holder<Enchantment> enchantment) {
        return Math.min(AdvancedEnchanting.levelOn(menu.item(), enchantment) + 1,
                AdvancedEnchanting.maxLevel(enchantment));
    }

    // What is on the item is no secret any more
    private boolean isKnown(Holder<Enchantment> enchantment) {
        return menu.canPick(minecraft.player, enchantment)
                || AdvancedEnchanting.levelOn(menu.item(), enchantment) > 0;
    }

    /* The known ones first. The order of the others must not give their names away */
    private List<Holder<Enchantment>> enchantments() {
        List<Holder<Enchantment>> list = new ArrayList<>(
                AdvancedEnchanting.enchantmentsFor(menu.item(), minecraft.level.registryAccess()));
        list.sort(Comparator.<Holder<Enchantment>, Boolean>comparing(enchantment -> !isKnown(enchantment))
                .thenComparing(enchantment -> AdvancedEnchanting.tier(enchantment, nextLevel(enchantment)))
                .thenComparing(enchantment -> isKnown(enchantment)
                        ? enchantment.value().description().getString() : "")
                .thenComparingLong(AdvancedEnchantingScreen::runeSeed));
        return list;
    }

    // Each has runes of its own, which stay the same
    private static long runeSeed(Holder<Enchantment> enchantment) {
        return enchantment.getRegisteredName().hashCode() * 0x9E3779B97F4A7C15L;
    }

    /* Whether the button of this level takes the enchantment off instead of putting it on */
    private boolean removes(Holder<Enchantment> enchantment, int level) {
        return level == AdvancedEnchanting.levelOn(menu.item(), enchantment);
    }

    private AdvancedEnchanting.Price price(Holder<Enchantment> enchantment, int level) {
        return removes(enchantment, level) ? AdvancedEnchanting.removalPrice(enchantment, level)
                : AdvancedEnchanting.price(enchantment, level);
    }

    private static int maxScroll(List<?> list) {
        return Math.max(0, list.size() - ROWS);
    }

    private boolean isOver(double mouseX, double mouseY, int x, int y, int width, int height) {
        double left = mouseX - leftPos - x;
        double top = mouseY - topPos - y;
        return left >= 0 && top >= 0 && left < width && top < height;
    }

    private Optional<Holder<Enchantment>> rowAt(List<Holder<Enchantment>> list, double mouseX, double mouseY) {
        if (!isOver(mouseX, mouseY, LIST_X, LIST_Y, LIST_WIDTH, ROWS * ROW_HEIGHT)) {
            return Optional.empty();
        }
        int row = scroll + (int) (mouseY - topPos - LIST_Y) / ROW_HEIGHT;
        return row < list.size() ? Optional.of(list.get(row)) : Optional.empty();
    }

    /* The levels on the buttons. All of them as long as there are no more than buttons */
    private int firstLevel(Holder<Enchantment> enchantment) {
        return Math.max(1, Math.min(AdvancedEnchanting.levelOn(menu.item(), enchantment),
                topLevel(enchantment) - LEVEL_BUTTONS + 1));
    }

    // Commands can put more on an item than the table offers, which has to be removable too
    private int topLevel(Holder<Enchantment> enchantment) {
        return Math.max(AdvancedEnchanting.maxLevel(enchantment),
                AdvancedEnchanting.levelOn(menu.item(), enchantment));
    }

    private int lastLevel(Holder<Enchantment> enchantment) {
        return Math.min(topLevel(enchantment), firstLevel(enchantment) + LEVEL_BUTTONS - 1);
    }

    private int levelAt(double mouseX, double mouseY) {
        if (selected != null) {
            for (int level = firstLevel(selected); level <= lastLevel(selected); level++) {
                if (isOver(mouseX, mouseY, LEVEL_X, levelY(level - firstLevel(selected)), LEVEL_WIDTH, LEVEL_HEIGHT)) {
                    return level;
                }
            }
        }
        return 0;
    }

    private static int levelY(int button) {
        return LIST_Y + button * LEVEL_STEP;
    }

    private boolean isAvailable(Holder<Enchantment> enchantment, int level) {
        boolean possible = removes(enchantment, level)
                ? AdvancedEnchanting.isRemovable(menu.item(), enchantment, level, menu.shelves())
                : problem(enchantment, level).isEmpty();
        return possible && menu.canPay(minecraft.player, price(enchantment, level));
    }

    @Override
    protected void containerTick() {
        List<Holder<Enchantment>> list = enchantments();
        if (selected != null && (!list.contains(selected) || !isKnown(selected))) {
            selected = null;
        }
        scroll = Math.min(scroll, maxScroll(list));
    }

    @Override
    public void extractBackground(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0.0F, 0.0F, imageWidth, imageHeight,
                256, 256);

        // How many shelves the table sees
        graphics.fakeItem(new ItemStack(ModBlocks.ENDER_BOOKSHELF.get()), leftPos + 14, topPos + 88);
        centered(graphics, Component.literal(menu.shelves() + "/" + AdvancedEnchanting.MAX_SHELVES), 22, 107, TEXT);
        // And how many enchantments the world has discovered
        if (menu.needsDiscovery()) {
            graphics.fakeItem(new ItemStack(Items.ENCHANTED_BOOK), leftPos + 14, topPos + 120);
            centered(graphics, Component.literal(menu.discoveredCount() + "/" + menu.enchantmentCount()), 22, 139, TEXT);
        }

        List<Holder<Enchantment>> list = enchantments();
        for (int row = 0; row < ROWS && scroll + row < list.size(); row++) {
            row(graphics, list.get(scroll + row), LIST_Y + row * ROW_HEIGHT, mouseX, mouseY);
        }

        int travel = ROWS * ROW_HEIGHT - THUMB_HEIGHT;
        int thumb = maxScroll(list) == 0 ? 0 : scroll * travel / maxScroll(list);
        graphics.fill(leftPos + SCROLLBAR_X, topPos + LIST_Y + thumb, leftPos + SCROLLBAR_X + SCROLLBAR_WIDTH,
                topPos + LIST_Y + thumb + THUMB_HEIGHT, maxScroll(list) == 0 ? 0xFF3A2C46 : 0xFFA266AC);

        if (selected == null) {
            return;
        }
        int first = firstLevel(selected);
        for (int level = first; level <= lastLevel(selected); level++) {
            levelButton(graphics, selected, level, levelY(level - first), mouseX, mouseY);
        }
    }

    private void centered(GuiGraphicsExtractor graphics, Component text, int x, int y, int color) {
        graphics.text(font, text, leftPos + x - font.width(text) / 2, topPos + y, color, false);
    }

    private void row(GuiGraphicsExtractor graphics, Holder<Enchantment> enchantment, int y, int mouseX, int mouseY) {
        if (!isKnown(enchantment)) {
            EnchantmentNames runes = EnchantmentNames.getInstance();
            runes.initSeed(runeSeed(enchantment));
            graphics.textWithWordWrap(font, runes.getRandomName(font, LIST_WIDTH - 4), leftPos + LIST_X + 2,
                    topPos + y + 2, LIST_WIDTH - 4, TEXT_DIM, false);
            return;
        }
        int level = nextLevel(enchantment);
        int color;
        if (AdvancedEnchanting.conflict(menu.item(), enchantment).isPresent()) {
            color = TEXT_CONFLICT;
        } else if (AdvancedEnchanting.levelOn(menu.item(), enchantment) > 0) {
            // What is on the item stands out, as it can be removed
            color = enchantment.is(EnchantmentTags.CURSE) ? TEXT_CURSE : TEXT_ON_ITEM;
        } else if (problem(enchantment, level).isPresent()) {
            color = TEXT_DIM;
        } else {
            color = enchantment.is(EnchantmentTags.CURSE) ? TEXT_CURSE : TEXT;
        }

        if (enchantment.equals(selected)) {
            graphics.fill(leftPos + LIST_X, topPos + y, leftPos + LIST_X + LIST_WIDTH, topPos + y + ROW_HEIGHT,
                    0xFF5A3A6C);
        } else if (isOver(mouseX, mouseY, LIST_X, y, LIST_WIDTH, ROW_HEIGHT)) {
            graphics.fill(leftPos + LIST_X, topPos + y, leftPos + LIST_X + LIST_WIDTH, topPos + y + ROW_HEIGHT,
                    0x40A266AC);
        }
        String name = enchantment.value().description().getString();
        if (font.width(name) > LIST_WIDTH - 4) {
            name = font.plainSubstrByWidth(name, LIST_WIDTH - 4 - font.width("...")) + "...";
        }
        graphics.text(font, name, leftPos + LIST_X + 2, topPos + y + 2, color, false);
    }

    private void levelButton(GuiGraphicsExtractor graphics, Holder<Enchantment> enchantment, int level, int y,
                             int mouseX, int mouseY) {
        AdvancedEnchanting.Price price = price(enchantment, level);
        boolean remove = removes(enchantment, level);
        boolean offered = remove
                ? AdvancedEnchanting.isRemovable(menu.item(), enchantment, level, menu.shelves())
                : problem(enchantment, level).isEmpty();
        boolean available = isAvailable(enchantment, level);
        int left = leftPos + LEVEL_X;
        int top = topPos + y;
        boolean hovered = available && isOver(mouseX, mouseY, LEVEL_X, y, LEVEL_WIDTH, LEVEL_HEIGHT);
        graphics.fill(left, top, left + LEVEL_WIDTH, top + LEVEL_HEIGHT,
                hovered ? 0xFF7A4C8C : available ? 0xFF4A3458 : 0xFF2A2034);
        graphics.outline(left, top, LEVEL_WIDTH, LEVEL_HEIGHT, hovered ? 0xFFE9DDF2 : available ? 0xFFA266AC : 0xFF453753);
        graphics.text(font, Component.translatable("enchantment.level." + level), left + 5, top + (remove ? 2 : 6),
                offered ? TEXT : TEXT_DIM, false);
        if (remove) {
            graphics.text(font, Component.translatable(KEY + "remove"), left + 5, top + 11,
                    offered ? TEXT_REMOVE : TEXT_DIM, false);
        }

        // The levels in the green of the experience bar, red if the player has too few
        String levels = String.valueOf(price.levels());
        int levelColor = !offered ? TEXT_DIM
                : minecraft.player.hasInfiniteMaterials() || minecraft.player.experienceLevel >= price.levels()
                ? 0xFF80FF20 : 0xFFFF6060;
        if (price.levels() > 0) {
            graphics.text(font, levels, left + 42 - font.width(levels), top + (remove ? 2 : 6), levelColor, offered);
        }

        ItemStack material = new ItemStack(price.material());
        graphics.fakeItem(material, left + 49, top + 2);
        graphics.itemDecorations(font, material, left + 49, top + 2, String.valueOf(price.amount()));
        if (!offered) {
            graphics.fill(left + 49, top + 2, left + 65, top + 18, 0xA02A2034);
        }
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        List<Component> tooltip = tooltip(mouseX, mouseY);
        if (!tooltip.isEmpty()) {
            graphics.setComponentTooltipForNextFrame(font, tooltip, mouseX, mouseY);
        }
    }

    private List<Component> tooltip(int mouseX, int mouseY) {
        List<Component> lines = new ArrayList<>();
        if (isOver(mouseX, mouseY, 12, 86, 21, 30)) {
            lines.add(Component.translatable(KEY + "shelves", menu.shelves(), AdvancedEnchanting.MAX_SHELVES));
            return lines;
        }
        if (menu.needsDiscovery() && isOver(mouseX, mouseY, 7, 118, 31, 30)) {
            lines.add(Component.translatable(KEY + "discovered", menu.discoveredCount(), menu.enchantmentCount()));
            return lines;
        }
        int level = levelAt(mouseX, mouseY);
        if (level > 0) {
            AdvancedEnchanting.Price price = price(selected, level);
            lines.add(Enchantment.getFullname(selected, level));
            Optional<Component> problem = problem(selected, level);
            if (removes(selected, level)) {
                lines.add(Component.translatable(KEY + "removes").withStyle(ChatFormatting.GRAY));
                problem = AdvancedEnchanting.isRemovable(menu.item(), selected, level, menu.shelves())
                        ? Optional.empty()
                        : Optional.of(Component.translatable(KEY + "needs_shelves", AdvancedEnchanting.MAX_SHELVES));
            }
            if (problem.isPresent()) {
                lines.add(problem.get().copy().withStyle(ChatFormatting.RED));
                return lines;
            }
            boolean creative = minecraft.player.hasInfiniteMaterials();
            if (price.levels() > 0) {
                lines.add(Component.translatable(KEY + "levels", price.levels()).withStyle(
                        creative || minecraft.player.experienceLevel >= price.levels()
                                ? ChatFormatting.GRAY : ChatFormatting.RED));
            }
            ItemStack material = menu.material();
            lines.add(Component.translatable(KEY + "material", price.amount(),
                    new ItemStack(price.material()).getHoverName()).withStyle(
                    creative || material.is(price.material()) && material.getCount() >= price.amount()
                            ? ChatFormatting.GRAY : ChatFormatting.RED));
            return lines;
        }
        // A row only needs a tooltip if it has something to add: why it is grayed out, or the rest of its name
        rowAt(enchantments(), mouseX, mouseY).ifPresent(enchantment -> {
            if (!isKnown(enchantment)) {
                lines.add(Component.translatable(KEY + "undiscovered"));
                return;
            }
            Optional<Component> problem = problem(enchantment, nextLevel(enchantment));
            Component name = enchantment.value().description();
            int present = AdvancedEnchanting.levelOn(menu.item(), enchantment);
            if (present > 0) {
                lines.add(Enchantment.getFullname(enchantment, present));
                lines.add(Component.translatable(KEY + "on_item").withStyle(ChatFormatting.GRAY));
                // Being at the highest level is nothing to warn about
                if (present < AdvancedEnchanting.maxLevel(enchantment)) {
                    problem.ifPresent(reason -> lines.add(reason.copy().withStyle(ChatFormatting.RED)));
                }
            } else if (problem.isPresent() || font.width(name) > LIST_WIDTH - 4) {
                lines.add(name);
                problem.ifPresent(reason -> lines.add(reason.copy().withStyle(ChatFormatting.RED)));
            }
        });
        return lines;
    }

    @Override
    public boolean mouseClicked(@NotNull MouseButtonEvent event, boolean doubleClick) {
        List<Holder<Enchantment>> list = enchantments();
        Optional<Holder<Enchantment>> row = rowAt(list, event.x(), event.y());
        if (row.isPresent()) {
            if (isKnown(row.get())) {
                selected = row.get();
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            }
            return true;
        }
        int level = levelAt(event.x(), event.y());
        if (level > 0) {
            boolean remove = removes(selected, level);
            // Enchanting turns a button into the one for removing, a double click must not do both
            if (isAvailable(selected, level) && !(remove && doubleClick)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, AdvancedEnchantingMenu.buttonId(
                        minecraft.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).asHolderIdMap(),
                        selected, level, remove));
            }
            return true;
        }
        if (isOver(event.x(), event.y(), SCROLLBAR_X, LIST_Y, SCROLLBAR_WIDTH, ROWS * ROW_HEIGHT)) {
            scrolling = true;
            scrollTo(event.y(), list);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void scrollTo(double mouseY, List<?> list) {
        double travel = ROWS * ROW_HEIGHT - THUMB_HEIGHT;
        double place = (mouseY - topPos - LIST_Y - THUMB_HEIGHT / 2.0) / travel;
        scroll = Mth.clamp((int) Math.round(place * maxScroll(list)), 0, maxScroll(list));
    }

    @Override
    public boolean mouseDragged(@NotNull MouseButtonEvent event, double dragX, double dragY) {
        if (scrolling) {
            scrollTo(event.y(), enchantments());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(@NotNull MouseButtonEvent event) {
        scrolling = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (isOver(mouseX, mouseY, LIST_X, LIST_Y, SCROLLBAR_X + SCROLLBAR_WIDTH - LIST_X, ROWS * ROW_HEIGHT)) {
            scroll = Mth.clamp(scroll - (int) Math.signum(scrollY), 0, maxScroll(enchantments()));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    // The panel is dark, vanilla's gray text would be lost on it
    @Override
    protected void extractLabels(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, titleLabelX, titleLabelY, TEXT, false);
        graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, TEXT, false);
    }
}
