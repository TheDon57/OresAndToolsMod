package de.thedon.oresandtools.screen.custom;

import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.item.custom.EnderTomeItem;
import de.thedon.oresandtools.item.custom.TomeItem;
import de.thedon.oresandtools.util.ExperiencePoints;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/** An open tome: the player's experience bar on the left page, the tome's on the right one. */
public class TomeScreen extends AbstractContainerScreen<TomeMenu> {
    private static final Identifier TOME = texture("tome");
    private static final Identifier ENDER_TOME = texture("ender_tome");
    private static final Identifier BAR_BACKGROUND = Identifier.withDefaultNamespace("hud/experience_bar_background");
    private static final Identifier BAR_PROGRESS = Identifier.withDefaultNamespace("hud/experience_bar_progress");
    private static final String KEY = "container." + OresAndToolsMod.MOD_ID + ".tome.";

    private static final int BOOK_WIDTH = 280;
    private static final int BOOK_HEIGHT = 180;
    private static final int LEFT_PAGE = 70;
    private static final int RIGHT_PAGE = BOOK_WIDTH - LEFT_PAGE;
    private static final int BAR_WIDTH = 100;
    private static final int BAR_Y = 57;
    private static final int INK = 0xFF3F2A14;

    private AbstractButton store;
    private AbstractButton take;
    private AbstractButton storeAll;
    private AbstractButton takeAll;

    public TomeScreen(TomeMenu menu, Inventory inventory, Component title) {
        // Below the book there is room for the buttons of vanilla's lectern
        super(menu, inventory, title, BOOK_WIDTH, BOOK_HEIGHT + 24);
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "textures/gui/" + name + ".png");
    }

    @Override
    protected void init() {
        super.init();
        store = inkButton("store", TomeMenu.BUTTON_STORE, LEFT_PAGE, 88);
        storeAll = inkButton("store_all", TomeMenu.BUTTON_STORE_ALL, LEFT_PAGE, 112);
        take = inkButton("take", TomeMenu.BUTTON_TAKE, RIGHT_PAGE, 88);
        takeAll = inkButton("take_all", TomeMenu.BUTTON_TAKE_ALL, RIGHT_PAGE, 112);

        int below = topPos + BOOK_HEIGHT + 4;
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(width / 2 - 100, below, 98, 20).build());
        addRenderableWidget(Button.builder(Component.translatable(KEY + "take_book"),
                        button -> click(TomeMenu.BUTTON_TAKE_BOOK))
                .bounds(width / 2 + 2, below, 98, 20).build());
        updateButtons();
    }

    private void click(int button) {
        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
    }

    private AbstractButton inkButton(String name, int id, int page, int y) {
        boolean steps = id == TomeMenu.BUTTON_STORE || id == TomeMenu.BUTTON_TAKE;
        return addRenderableWidget(new InkButton(leftPos + page - 40, topPos + y,
                Component.translatable(KEY + name), input -> click(steps ? TomeMenu.withLevels(id, levels(input)) : id)));
    }

    // Ctrl is Command on a Mac
    private static int levels(InputWithModifiers input) {
        return input.hasControlDownWithQuirk() ? 10 : input.hasShiftDown() ? 5 : 0;
    }

    private long stored() {
        return menu.getBook().getItem() instanceof TomeItem tome ? tome.getStored(minecraft.player, menu.getBook()) : 0;
    }

    private void updateButtons() {
        boolean canStore = ExperiencePoints.of(minecraft.player) > 0;
        store.active = canStore;
        storeAll.active = canStore;
        boolean canTake = stored() > 0;
        take.active = canTake;
        takeAll.active = canTake;
    }

    @Override
    protected void containerTick() {
        updateButtons();
    }

    @Override
    public void extractBackground(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        Identifier book = menu.getBook().getItem() instanceof EnderTomeItem ? ENDER_TOME : TOME;
        graphics.blit(RenderPipelines.GUI_TEXTURED, book, leftPos, topPos, 0.0F, 0.0F, BOOK_WIDTH, BOOK_HEIGHT, 512, 256);
        bar(graphics, LEFT_PAGE, minecraft.player.experienceProgress);
        bar(graphics, RIGHT_PAGE, ExperiencePoints.progressOf(stored()));
    }

    // The experience bar of the HUD, shortened by leaving out its middle so that both ends stay
    private void bar(GuiGraphicsExtractor graphics, int page, float progress) {
        int left = leftPos + page - BAR_WIDTH / 2;
        int top = topPos + BAR_Y;
        barPart(graphics, BAR_BACKGROUND, left, top, BAR_WIDTH);
        barPart(graphics, BAR_PROGRESS, left, top, Math.min((int) (progress * (BAR_WIDTH + 1)), BAR_WIDTH));
    }

    private void barPart(GuiGraphicsExtractor graphics, Identifier sprite, int left, int top, int filled) {
        int half = BAR_WIDTH / 2;
        if (filled > 0) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, 182, 5, 0, 0, left, top, Math.min(filled, half), 5);
        }
        if (filled > half) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, 182, 5, 182 - half, 0, left + half, top, filled - half, 5);
        }
    }

    // Replaces the labels of the title and the inventory, which this screen doesn't have
    @Override
    protected void extractLabels(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        heading(graphics, Component.translatable(KEY + "yours"), LEFT_PAGE);
        heading(graphics, title, RIGHT_PAGE);
        level(graphics, LEFT_PAGE, minecraft.player.experienceLevel);
        level(graphics, RIGHT_PAGE, ExperiencePoints.levelOf(stored()));
    }

    private void heading(GuiGraphicsExtractor graphics, Component text, int page) {
        int x = page - font.width(text) / 2;
        graphics.text(font, text, x, 22, INK, false);
        graphics.fill(page - 40, 33, page + 40, 34, 0x803F2A14);
    }

    // The level number as the HUD draws it, green with a black outline
    private void level(GuiGraphicsExtractor graphics, int page, int level) {
        String text = String.valueOf(level);
        int x = page - font.width(text) / 2;
        int y = BAR_Y - 10;
        graphics.text(font, text, x + 1, y, -16777216, false);
        graphics.text(font, text, x - 1, y, -16777216, false);
        graphics.text(font, text, x, y + 1, -16777216, false);
        graphics.text(font, text, x, y - 1, -16777216, false);
        graphics.text(font, text, x, y, -8323296, false);
    }

    /** A button written onto the page: a stone button would look out of place on parchment. */
    private class InkButton extends AbstractButton {
        private final Consumer<InputWithModifiers> action;

        private InkButton(int x, int y, Component message, Consumer<InputWithModifiers> action) {
            super(x, y, 80, 18, message);
            this.action = action;
        }

        @Override
        public void onPress(@NotNull InputWithModifiers input) {
            action.accept(input);
        }

        @Override
        protected void extractContents(@NotNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            int ink = active ? INK : 0x553F2A14;
            if (active && isHoveredOrFocused()) {
                graphics.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), 0x40A0703C);
            }
            graphics.outline(getX(), getY(), getWidth(), getHeight(), ink);
            graphics.text(font, getMessage(), getX() + (getWidth() - font.width(getMessage())) / 2, getY() + 5, ink, false);
        }

        @Override
        protected void updateWidgetNarration(@NotNull NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
