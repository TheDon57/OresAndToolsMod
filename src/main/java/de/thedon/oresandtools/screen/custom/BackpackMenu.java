package de.thedon.oresandtools.screen.custom;

import de.thedon.oresandtools.item.custom.BackpackItem;
import net.minecraft.world.inventory.ContainerInput;
import de.thedon.oresandtools.item.ModItems;
import de.thedon.oresandtools.item.inventory.BackpackContainer;
import de.thedon.oresandtools.screen.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.NotNull;

public class BackpackMenu extends AbstractContainerMenu {
    private static final int ROWS = 6;
    private final BackpackContainer inventory;

    public BackpackMenu(int pContainerId, Inventory pPlayerInventory, FriendlyByteBuf pExtraData) {
        this(pContainerId, pPlayerInventory, new BackpackContainer(new ItemStack(ModItems.SHULKER_BACKPACK.get())));
    }

    public BackpackMenu(int containerId, Inventory playerInventory, BackpackContainer inventory) {
        super(ModMenuTypes.BACKPACK_MENU.get(), containerId);
        this.inventory = inventory;
        int i = (ROWS - 4) * 18;

        checkContainerSize(this.inventory, ROWS * 9);

        for(int j = 0; j < ROWS; ++j) {
            for(int k = 0; k < 9; ++k) {
                this.addSlot(new BackpackSlot(this.inventory, k + j * 9, 8 + k * 18, 18 + j * 18));
            }
        }

        //this.addStandardInventorySlots(playerInventory, 8, 103 + i);
        for(int l = 0; l < 3; ++l) {
            for(int j1 = 0; j1 < 9; ++j1) {
                this.addSlot(new PlayerSlot(playerInventory, j1 + l * 9 + 9, 8 + j1 * 18, 103 + l * 18 + i));
            }
        }

        for(int i1 = 0; i1 < 9; ++i1) {
            this.addSlot(new PlayerSlot(playerInventory, i1, 8 + i1 * 18, 161 + i));
        }
    }

    protected static void checkContainerSize(Container container, int minSize) {
        int i = container.getContainerSize();
        if (i < minSize) {
            throw new IllegalArgumentException("Container size " + i + " is smaller than expected " + minSize);
        }
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();
            if (index < ROWS * 9) {
                if (!this.moveItemStackTo(itemstack1, ROWS * 9, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(itemstack1, 0, ROWS * 9, false)) {
                return ItemStack.EMPTY;
            }

            if (itemstack1.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return itemstack;
    }

    @Override
    public void clicked(int slotIndex, int buttonNum, @NotNull ContainerInput containerInput, @NotNull Player player) {
        // Hotbar and offhand swap keys would move a backpack without touching its slot
        boolean isSwapKey = buttonNum >= 0 && buttonNum < Inventory.getSelectionSize() || buttonNum == Inventory.SLOT_OFFHAND;
        if (containerInput == ContainerInput.SWAP && isSwapKey && isBackpack(player.getInventory().getItem(buttonNum))) {
            return;
        }
        super.clicked(slotIndex, buttonNum, containerInput, player);
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        // The client only holds a placeholder stack, so only the server can check this
        if (player.level().isClientSide()) {
            return true;
        }

        Inventory playerInventory = player.getInventory();
        for (int i = 0; i < playerInventory.getContainerSize(); i++) {
            if (playerInventory.getItem(i) == this.inventory.getStack()) {
                return true;
            }
        }
        return false;
    }

    private static boolean isBackpack(ItemStack stack) {
        return stack.getItem() instanceof BackpackItem;
    }

    /** Slot inside the backpack: like a shulker box, it takes no shulker boxes or other backpacks. */
    private static class BackpackSlot extends Slot {
        private BackpackSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(@NotNull ItemStack stack) {
            return stack.canFitInsideContainerItems();
        }
    }

    /** Slot of the player inventory: moving the open backpack would allow item duplication. */
    private static class PlayerSlot extends Slot {
        private PlayerSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPickup(@NotNull Player player) {
            return !isBackpack(this.getItem());
        }
    }

    public int getRowCount() {
        return ROWS;
    }

}
