package de.thedon.oresandtools.screen.custom;

import de.thedon.oresandtools.advancement.Milestone;
import de.thedon.oresandtools.Config;
import de.thedon.oresandtools.block.ModBlocks;
import de.thedon.oresandtools.block.custom.AdvancedEnchantingTableBlock;
import de.thedon.oresandtools.enchanting.AdvancedEnchanting;
import de.thedon.oresandtools.enchanting.DiscoveredEnchantments;
import de.thedon.oresandtools.item.ModItems;
import de.thedon.oresandtools.screen.ModMenuTypes;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.common.CommonHooks;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.StreamSupport;

/**
 * The menu of the Advanced Enchanting Table: a slot for the item and one for the material, which is lapis or Enderite
 * Dust to enchant and Amethyst Shards to remove an enchantment.
 */
public class AdvancedEnchantingMenu extends AbstractContainerMenu {
    public static final int ITEM_SLOT = 0;
    public static final int MATERIAL_SLOT = 1;
    private static final int INVENTORY_START = 2;
    private static final int INVENTORY_END = INVENTORY_START + 36;
    /*
     * A button stands for an enchantment and a level: the enchantment's id in this unit plus the level. Removing has
     * buttons of its own, or a second click meant to enchant could take the enchantment off again
     */
    private static final int UNIT = 512;
    private static final int REMOVE = 256;

    private final Container container = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            AdvancedEnchantingMenu.this.slotsChanged(this);
        }
    };
    private final ContainerLevelAccess access;
    private final Player player;
    private final DataSlot shelves = DataSlot.standalone();
    // 1 if the config lets everything be picked without being discovered first
    private final DataSlot unrestricted = DataSlot.standalone();
    // The prices of the server's config, which the screen has to show
    private final DataSlot treasureLevels = DataSlot.standalone();
    private final DataSlot rarestTreasureLevels = DataSlot.standalone();
    private final DataSlot curseRemovalLevels = DataSlot.standalone();
    // What the world has discovered, a bit for each enchantment in the order of their ids
    private final DataSlot[] discovered;
    private final IdMap<Holder<Enchantment>> enchantments;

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

            // What a player puts in is discovered, not what the table makes of it
            @Override
            public void setByPlayer(@NotNull ItemStack stack, @NotNull ItemStack previous) {
                super.setByPlayer(stack, previous);
                access.execute((level, pos) -> {
                    if (DiscoveredEnchantments.get(level.getServer()).discover(stack)) {
                        Milestone.ENCHANTMENT_DISCOVERED.reachedBy(inventory.player);
                    }
                });
                readDiscovered();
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
        addDataSlot(unrestricted);
        addDataSlot(treasureLevels);
        addDataSlot(rarestTreasureLevels);
        addDataSlot(curseRemovalLevels);
        enchantments = inventory.player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).asHolderIdMap();
        discovered = new DataSlot[(enchantments.size() + 15) / 16];
        for (int i = 0; i < discovered.length; i++) {
            discovered[i] = addDataSlot(DataSlot.standalone());
        }
        countShelves();
        readDiscovered();
        readPrices();
        this.player = inventory.player;
    }

    private void readPrices() {
        access.execute((level, pos) -> {
            treasureLevels.set(Config.advancedEnchantingTreasureLevels);
            rarestTreasureLevels.set(Config.advancedEnchantingRarestTreasureLevels);
            curseRemovalLevels.set(Config.advancedEnchantingCurseRemovalLevels);
        });
    }

    public AdvancedEnchanting.Price price(Holder<Enchantment> enchantment, int level) {
        return AdvancedEnchanting.price(enchantment, level, treasureLevels.get(), rarestTreasureLevels.get());
    }

    public AdvancedEnchanting.Price removalPrice(Holder<Enchantment> enchantment, int level) {
        return AdvancedEnchanting.removalPrice(enchantment, level, curseRemovalLevels.get());
    }

    private void readDiscovered() {
        access.execute((level, pos) -> {
            unrestricted.set(Config.advancedEnchantingDiscovery ? 0 : 1);
            DiscoveredEnchantments data = DiscoveredEnchantments.get(level.getServer());
            int[] bits = new int[discovered.length];
            for (Holder<Enchantment> enchantment : enchantments) {
                if (data.contains(enchantment)) {
                    int id = enchantments.getId(enchantment);
                    bits[id / 16] |= 1 << id % 16;
                }
            }
            for (int i = 0; i < bits.length; i++) {
                // Data slots are sent as shorts
                discovered[i].set((short) bits[i]);
            }
        });
    }

    /** Whether the table only offers what has been discovered. */
    public boolean needsDiscovery() {
        return unrestricted.get() == 0;
    }

    public boolean isDiscovered(Holder<Enchantment> enchantment) {
        int id = enchantments.getId(enchantment);
        return (discovered[id / 16].get() & 1 << id % 16) != 0;
    }

    public int discoveredCount() {
        return (int) StreamSupport.stream(enchantments.spliterator(), false).filter(this::isDiscovered).count();
    }

    public int enchantmentCount() {
        return enchantments.size();
    }

    /** Whether the player may pick it. Creative players need no discoveries, as they need nothing else. */
    public boolean canPick(Player player, Holder<Enchantment> enchantment) {
        return !needsDiscovery() || player.hasInfiniteMaterials() || isDiscovered(enchantment);
    }

    private static boolean isMaterial(ItemStack stack) {
        return stack.is(Items.LAPIS_LAZULI) || stack.is(ModItems.ENDERITE_DUST.get()) || stack.is(Items.AMETHYST_SHARD);
    }

    private void countShelves() {
        access.execute((level, pos) -> shelves.set(AdvancedEnchantingTableBlock.countShelves(level, pos)));
    }

    // Shelves may be added or broken while the menu is open, and other players may discover something
    @Override
    public void broadcastChanges() {
        countShelves();
        readDiscovered();
        readPrices();
        super.broadcastChanges();
        // Others may have completed the collection, which counts for whoever uses it
        if (discoveredCount() == enchantmentCount()) {
            Milestone.ALL_ENCHANTMENTS_DISCOVERED.reachedBy(player);
        }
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

    public static int buttonId(IdMap<Holder<Enchantment>> enchantments, Holder<Enchantment> enchantment, int level,
                               boolean remove) {
        return enchantments.getId(enchantment) * UNIT + level + (remove ? REMOVE : 0);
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
        int level = buttonId % REMOVE;
        boolean remove = buttonId % UNIT >= REMOVE;
        Holder<Enchantment> enchantment = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .asHolderIdMap().byId(buttonId / UNIT);
        if (enchantment == null) {
            return false;
        }
        if (remove) {
            return remove(player, enchantment, level);
        }
        if (!canPick(player, enchantment) || !AdvancedEnchanting.isOffered(item(), enchantment, level, shelves())) {
            return false;
        }
        AdvancedEnchanting.Price price = price(enchantment, level);
        if (!canPay(player, price)) {
            return false;
        }

        access.execute((world, pos) -> {
            ItemStack item = item();
            ItemStack result = item.is(Items.BOOK) ? item.transmuteCopy(Items.ENCHANTED_BOOK) : item.copy();
            result.enchant(enchantment, level);
            pay(player, result, price);
            container.setItem(ITEM_SLOT, result);
            CommonHooks.onPlayerEnchantItem(player, result, List.of(new EnchantmentInstance(enchantment, level)));

            player.awardStat(Stats.ENCHANT_ITEM);
            reachShelfMilestone(player);
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.ENCHANTED_ITEM.trigger(serverPlayer, result, price.levels());
            }
            world.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F,
                    world.getRandom().nextFloat() * 0.1F + 0.9F);
            broadcastChanges();
        });
        return true;
    }

    private boolean remove(Player player, Holder<Enchantment> enchantment, int level) {
        if (!AdvancedEnchanting.isRemovable(item(), enchantment, level, shelves())) {
            return false;
        }
        AdvancedEnchanting.Price price = removalPrice(enchantment, level);
        if (!canPay(player, price)) {
            return false;
        }

        access.execute((world, pos) -> {
            ItemStack result = item().copy();
            ItemEnchantments left = EnchantmentHelper.updateEnchantments(result,
                    enchantments -> enchantments.removeIf(enchantment::equals));
            // As at the grindstone, a book with nothing left is an ordinary one again
            if (result.is(Items.ENCHANTED_BOOK) && left.isEmpty()) {
                result = result.transmuteCopy(Items.BOOK);
                result.set(DataComponents.REPAIR_COST, 0);
            }
            pay(player, result, price);
            container.setItem(ITEM_SLOT, result);
            reachShelfMilestone(player);
            Milestone.ENCHANTMENT_REMOVED.reachedBy(player);
            if (enchantment.is(EnchantmentTags.CURSE)) {
                Milestone.CURSE_REMOVED.reachedBy(player);
            }
            world.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.0F,
                    world.getRandom().nextFloat() * 0.1F + 0.9F);
            broadcastChanges();
        });
        return true;
    }

    private void reachShelfMilestone(Player player) {
        if (shelves() >= AdvancedEnchanting.MAX_SHELVES) {
            Milestone.ALL_SHELVES_USED.reachedBy(player);
        }
    }

    private void pay(Player player, ItemStack result, AdvancedEnchanting.Price price) {
        // Takes the levels, like vanilla's table does in creative as well
        if (price.levels() > 0) {
            player.onEnchantmentPerformed(result, price.levels());
        }
        material().consume(price.amount(), player);
        if (material().isEmpty()) {
            container.setItem(MATERIAL_SLOT, ItemStack.EMPTY);
        }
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
