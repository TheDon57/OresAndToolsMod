package de.thedon.oresandtools.screen.custom;

import de.thedon.oresandtools.block.ModBlocks;
import de.thedon.oresandtools.block.custom.AdvancedEnchantingTableBlock;
import de.thedon.oresandtools.enchanting.AdvancedEnchanting;
import de.thedon.oresandtools.item.ModItems;
import de.thedon.oresandtools.screen.ModMenuTypes;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.neoforge.common.CommonHooks;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** The menu of the Advanced Enchanting Table: a slot for the item and one for lapis or Enderite Dust. */
public class AdvancedEnchantingMenu extends AbstractContainerMenu {
    public static final int ITEM_SLOT = 0;
    public static final int MATERIAL_SLOT = 1;
    private static final int INVENTORY_START = 2;
    private static final int INVENTORY_END = INVENTORY_START + 36;
    /* A button stands for an enchantment and a level: the enchantment's id in this unit plus the level */
    private static final int LEVELS = 256;

    private final Container container = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            AdvancedEnchantingMenu.this.slotsChanged(this);
        }
    };
    private final ContainerLevelAccess access;
    private final DataSlot shelves = DataSlot.standalone();

    public AdvancedEnchantingMenu(int containerId, Inventory inventory, FriendlyByteBuf extraData) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public AdvancedEnchantingMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenuTypes.ADVANCED_ENCHANTING_MENU.get(), containerId);
        this.access = access;
        addSlot(new Slot(container, ITEM_SLOT, 14, 31) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        addSlot(new Slot(container, MATERIAL_SLOT, 14, 57) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return isMaterial(stack);
            }

            @Override
            public Identifier getNoItemIcon() {
                return Identifier.withDefaultNamespace("container/slot/lapis_lazuli");
            }
        });
        addStandardInventorySlots(inventory, 44, 140);
        addDataSlot(shelves);
        countShelves();
    }

    private static boolean isMaterial(ItemStack stack) {
        return stack.is(Items.LAPIS_LAZULI) || stack.is(ModItems.ENDERITE_DUST.get());
    }

    private void countShelves() {
        access.execute((level, pos) -> shelves.set(AdvancedEnchantingTableBlock.countShelves(level, pos)));
    }

    // Shelves may be added or broken while the menu is open
    @Override
    public void broadcastChanges() {
        countShelves();
        super.broadcastChanges();
    }

    public int shelves() {
        return shelves.get();
    }

    public ItemStack item() {
        return container.getItem(ITEM_SLOT);
    }

    public ItemStack material() {
        return container.getItem(MATERIAL_SLOT);
    }

    public static int buttonId(IdMap<Holder<Enchantment>> enchantments, Holder<Enchantment> enchantment, int level) {
        return enchantments.getId(enchantment) * LEVELS + level;
    }

    /** Whether the player has the levels and the material for it, which in creative nobody needs. */
    public boolean canPay(Player player, AdvancedEnchanting.Price price) {
        return player.hasInfiniteMaterials() || player.experienceLevel >= price.levels()
                && material().is(price.material()) && material().getCount() >= price.amount();
    }

    @Override
    public boolean clickMenuButton(@NotNull Player player, int buttonId) {
        if (buttonId < 0) {
            return false;
        }
        int level = buttonId % LEVELS;
        Holder<Enchantment> enchantment = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .asHolderIdMap().byId(buttonId / LEVELS);
        if (enchantment == null || !AdvancedEnchanting.isOffered(item(), enchantment, level, shelves())) {
            return false;
        }
        AdvancedEnchanting.Price price = AdvancedEnchanting.price(enchantment, level);
        if (!canPay(player, price)) {
            return false;
        }

        access.execute((world, pos) -> {
            ItemStack item = item();
            ItemStack result = item.is(Items.BOOK) ? item.transmuteCopy(Items.ENCHANTED_BOOK) : item.copy();
            result.enchant(enchantment, level);
            // Takes the levels, like vanilla's table does in creative as well
            player.onEnchantmentPerformed(result, price.levels());
            material().consume(price.amount(), player);
            if (material().isEmpty()) {
                container.setItem(MATERIAL_SLOT, ItemStack.EMPTY);
            }
            container.setItem(ITEM_SLOT, result);
            CommonHooks.onPlayerEnchantItem(player, result, List.of(new EnchantmentInstance(enchantment, level)));

            player.awardStat(Stats.ENCHANT_ITEM);
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.ENCHANTED_ITEM.trigger(serverPlayer, result, price.levels());
            }
            world.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F,
                    world.getRandom().nextFloat() * 0.1F + 0.9F);
            broadcastChanges();
        });
        return true;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return stillValid(access, player, ModBlocks.ADVANCED_ENCHANTING_TABLE.get());
    }

    @Override
    public void removed(@NotNull Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, container));
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < INVENTORY_START) {
            if (!moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (isMaterial(stack)) {
            if (!moveItemStackTo(stack, MATERIAL_SLOT, MATERIAL_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (slots.get(ITEM_SLOT).hasItem() || !slots.get(ITEM_SLOT).mayPlace(stack)) {
            return ItemStack.EMPTY;
        } else {
            // One at a time, as the slot holds no more
            slots.get(ITEM_SLOT).setByPlayer(stack.split(1));
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }
}
