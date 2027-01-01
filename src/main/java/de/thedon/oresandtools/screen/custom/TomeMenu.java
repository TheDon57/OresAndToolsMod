package de.thedon.oresandtools.screen.custom;

import de.thedon.oresandtools.advancement.Milestone;
import de.thedon.oresandtools.item.custom.EnderTomeItem;
import de.thedon.oresandtools.item.custom.TomeItem;
import de.thedon.oresandtools.screen.ModMenuTypes;
import de.thedon.oresandtools.util.ExperiencePoints;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** The menu of a tome lying on a lectern. */
public class TomeMenu extends AbstractContainerMenu {
    public static final int BUTTON_STORE = 0;
    public static final int BUTTON_TAKE = 1;
    public static final int BUTTON_STORE_ALL = 2;
    public static final int BUTTON_TAKE_ALL = 3;
    public static final int BUTTON_TAKE_BOOK = 4;
    /* Store and Take can move several levels at once, which is added to the button id in this unit */
    private static final int LEVELS = 10;

    /* Only there to send the book to the client, it is never shown */
    private final Container book = new SimpleContainer(1);
    /* Null on the client */
    private final @Nullable LecternBlockEntity lectern;

    public TomeMenu(int containerId, Inventory inventory, FriendlyByteBuf extraData) {
        this(containerId, (LecternBlockEntity) null);
    }

    public TomeMenu(int containerId, @Nullable LecternBlockEntity lectern) {
        super(ModMenuTypes.TOME_MENU.get(), containerId);
        this.lectern = lectern;
        if (lectern != null) {
            book.setItem(0, lectern.getBook());
        }
        addSlot(new Slot(book, 0, -10000, -10000) {
            @Override
            public boolean mayPickup(@NotNull Player player) {
                return false;
            }

            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
            }
        });
    }

    /** The id of Store or Take for moving the given number of levels instead of a single one. */
    public static int withLevels(int button, int levels) {
        return button + levels * LEVELS;
    }

    public ItemStack getBook() {
        return book.getItem(0);
    }

    @Override
    public void broadcastChanges() {
        if (lectern != null) {
            book.setItem(0, lectern.getBook());
        }
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(@NotNull Player player, int buttonId) {
        if (lectern == null || !(player instanceof ServerPlayer serverPlayer)
                || !(lectern.getBook().getItem() instanceof TomeItem tome)) {
            return false;
        }
        int button = buttonId % LEVELS;
        int levels = buttonId / LEVELS;
        if (button == BUTTON_TAKE_BOOK) {
            return takeBook(serverPlayer);
        }

        ItemStack stack = lectern.getBook();
        long owned = ExperiencePoints.of(player);
        long stored = tome.getStored(player, stack);
        int level = player.experienceLevel;
        long aboveLevel = owned - ExperiencePoints.forLevel(level);
        // Positive moves points into the tome, negative out of it
        long moved = switch (button) {
            // With several levels the level number drops by that many and the bar is emptied. A single step only
            // empties the bar, or takes a whole level if it already is
            case BUTTON_STORE -> levels > 1 ? owned - ExperiencePoints.forLevel(Math.max(0, level - levels))
                    : aboveLevel > 0 ? aboveLevel
                    : level > 0 ? owned - ExperiencePoints.forLevel(level - 1) : 0;
            // Up to the start of a higher level, or whatever is left
            case BUTTON_TAKE -> -Math.min(stored, ExperiencePoints.forLevel(level + Math.max(1, levels)) - owned);
            case BUTTON_STORE_ALL -> owned;
            case BUTTON_TAKE_ALL -> -stored;
            default -> 0;
        };
        if (moved == 0) {
            return false;
        }

        ExperiencePoints.set(serverPlayer, owned - moved);
        tome.setStored(serverPlayer, stack, stored + moved);
        if (moved > 0) {
            (tome instanceof EnderTomeItem ? Milestone.ENDER_TOME_STORED : Milestone.TOME_STORED).reachedBy(player);
        }
        lectern.setChanged();
        player.level().playSound(null, lectern.getBlockPos(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS,
                0.3F, moved > 0 ? 0.7F : 1.1F);
        broadcastChanges();
        return true;
    }

    // Like vanilla's lectern
    private boolean takeBook(ServerPlayer player) {
        if (!player.mayBuild()) {
            return false;
        }
        ItemStack taken = lectern.getBook();
        lectern.setBook(ItemStack.EMPTY);
        LecternBlock.resetBookState(player, player.level(), lectern.getBlockPos(), lectern.getBlockState(), false);
        if (!player.getInventory().add(taken)) {
            player.drop(taken, false, Prediction.PREDICTED);
        }
        player.closeContainer();
        return true;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return lectern == null || !lectern.isRemoved() && lectern.getBook().getItem() instanceof TomeItem
                && Container.stillValidBlockEntity(lectern, player);
    }
}
