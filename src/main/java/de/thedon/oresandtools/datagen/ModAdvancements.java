package de.thedon.oresandtools.datagen;

import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.advancement.Milestone;
import de.thedon.oresandtools.advancement.MilestoneTrigger;
import de.thedon.oresandtools.block.ModBlocks;
import de.thedon.oresandtools.effect.ModEffects;
import de.thedon.oresandtools.effect.ModPotions;
import de.thedon.oresandtools.entity.ModEntities;
import de.thedon.oresandtools.item.ModItems;
import de.thedon.oresandtools.item.custom.HammerItem;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.predicates.DamagePredicate;
import net.minecraft.advancements.predicates.DamageSourcePredicate;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.MobEffectsPredicate;
import net.minecraft.advancements.predicates.entity.EntityEquipmentPredicate;
import net.minecraft.advancements.predicates.entity.EntityFlagsPredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.BrewedPotionTrigger;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.EffectsChangedTrigger;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.triggers.PlayerHurtEntityTrigger;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.predicates.PotionsPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Arrays;

import static net.minecraft.advancements.AdvancementType.CHALLENGE;
import static net.minecraft.advancements.AdvancementType.GOAL;
import static net.minecraft.advancements.AdvancementType.TASK;

/** The advancements of the mod's own tab. Their texts are "advancements.oresandtools.[id]" in the language file. */
public class ModAdvancements extends AdvancementSubProvider {
    /* What the hardest ones reward, like vanilla's challenges */
    private static final int CHALLENGE_EXPERIENCE = 100;

    private final HolderGetter<Item> items;
    private final HolderGetter<EntityType<?>> entityTypes;

    public ModAdvancements(BootstrapContext<Advancement> output) {
        super(output);
        items = output.lookup(Registries.ITEM);
        entityTypes = output.lookup(Registries.ENTITY_TYPE);
    }

    @Override
    public void generate() {
        // Everybody has it right away, which shows the tab. Without a popup, as nothing has been achieved yet
        AdvancementHolder root = Advancement.Builder.advancement()
                .rootDisplay(ModBlocks.ENDERITE_ORE.get().asItem(), title("root"), description("root"),
                        Identifier.withDefaultNamespace("block/tuff"), TASK, false, false, false)
                .addCriterion("joined", PlayerTrigger.TriggerInstance.tick())
                .save(output, id("root"));

        steel(root);
        uranium(root);

        add("emerald", root, ModItems.EMERALD_PICKAXE.get(), TASK, hasAny(
                ModItems.EMERALD_SHOVEL.get(), ModItems.EMERALD_PICKAXE.get(), ModItems.EMERALD_AXE.get(),
                ModItems.EMERALD_HOE.get(), ModItems.EMERALD_HAMMER.get(), ModItems.EMERALD_SWORD.get(),
                ModItems.EMERALD_SPEAR.get(), ModItems.EMERALD_HELMET.get(), ModItems.EMERALD_CHESTPLATE.get(),
                ModItems.EMERALD_LEGGINGS.get(), ModItems.EMERALD_BOOTS.get()));

        obsidian(root);

        AdvancementHolder hardenedDiamond = add("hardened_diamond", root, ModItems.HARDENED_DIAMOND.get(), TASK,
                hasAny(ModItems.HARDENED_DIAMOND.get()));
        add("hardened_diamond_armor", hardenedDiamond, ModItems.HARDENED_DIAMOND_CHESTPLATE.get(), GOAL,
                wears(ModItems.HARDENED_DIAMOND_HELMET.get(), ModItems.HARDENED_DIAMOND_LEGGINGS.get(),
                        ModItems.HARDENED_DIAMOND_BOOTS.get(), ModItems.HARDENED_DIAMOND_CHESTPLATE.get()));

        molten(root);
        enderite(root);

        AdvancementHolder tome = add("tome", root, ModItems.TOME.get(), TASK, reached(Milestone.TOME_STORED));
        add("ender_tome", tome, ModItems.ENDER_TOME.get(), TASK, reached(Milestone.ENDER_TOME_STORED));
    }

    private void steel(AdvancementHolder root) {
        AdvancementHolder steel = add("steel_ingot", root, ModItems.STEEL_INGOT.get(), TASK,
                hasAny(ModItems.STEEL_INGOT.get()));
        add("magnet", steel, ModItems.MAGNET.get(), TASK, hasAny(ModItems.MAGNET.get()));
        add("hammer", steel, ModItems.STEEL_HAMMER.get(), TASK, hasAny(ModItems.ITEMS.getEntries().stream()
                .map(DeferredHolder::get)
                .filter(item -> item instanceof HammerItem)
                .toArray(ItemLike[]::new)));
    }

    private void uranium(AdvancementHolder root) {
        AdvancementHolder uranium = add("raw_uranium", root, ModItems.RAW_URANIUM.get(), TASK,
                hasAny(ModItems.RAW_URANIUM.get()));

        AdvancementHolder radiation = add("radiation", uranium, ModItems.URANIUM_INGOT.get(), TASK,
                EffectsChangedTrigger.TriggerInstance.hasEffects(
                        MobEffectsPredicate.Builder.effects().and(ModEffects.RADIATION)));
        ItemStackTemplate potion = new ItemStackTemplate(Items.POTION, DataComponentPatch.builder()
                .set(DataComponents.POTION_CONTENTS, new PotionContents(ModPotions.RADIATION.getDelegate()))
                .build());
        add("radiation_potion", radiation, potion, TASK, ModPotions.all().stream()
                .map(brewed -> CriteriaTriggers.BREWED_POTION.createCriterion(new BrewedPotionTrigger.TriggerInstance(
                        java.util.Optional.empty(),
                        java.util.Optional.of(PotionsPredicate.ofPotions(HolderSet.direct(brewed.getDelegate()))))))
                .toArray(Criterion<?>[]::new));

        AdvancementHolder uraniumTool = add("uranium_tool", uranium, ModItems.URANIUM_SWORD.get(), TASK, hasAny(
                ModItems.URANIUM_SHOVEL.get(), ModItems.URANIUM_PICKAXE.get(), ModItems.URANIUM_AXE.get(),
                ModItems.URANIUM_HOE.get(), ModItems.URANIUM_HAMMER.get(), ModItems.URANIUM_SWORD.get(),
                ModItems.URANIUM_SPEAR.get()));
        add("uranium_armor", uraniumTool, ModItems.URANIUM_CHESTPLATE.get(), GOAL,
                wears(ModItems.URANIUM_HELMET.get(), ModItems.URANIUM_LEGGINGS.get(), ModItems.URANIUM_BOOTS.get(),
                        ModItems.URANIUM_CHESTPLATE.get()));

        add("nuke", uranium, ModBlocks.NUKE.get().asItem(), GOAL, reached(Milestone.NUKE_IGNITED));
    }

    private void obsidian(AdvancementHolder root) {
        AdvancementHolder shard = add("obsidian_shard", root, ModItems.OBSIDIAN_SHARD.get(), TASK,
                hasAny(ModItems.OBSIDIAN_SHARD.get()));
        add("arrows", shard, ModItems.OBSIDIAN_ARROW.get(), TASK,
                hitsWith(ModEntities.OBSIDIAN_ARROW.get()), hitsWith(ModEntities.DIAMOND_ARROW.get()),
                hitsWith(ModEntities.EMERALD_ARROW.get()));
        add("obsidian_shield", shard, ModItems.OBSIDIAN_SHIELD.get(), TASK, hasAny(ModItems.OBSIDIAN_SHIELD.get()));
    }

    private void molten(AdvancementHolder root) {
        AdvancementHolder ingot = add("molten_ingot", root, ModItems.MOLTEN_INGOT.get(), TASK,
                hasAny(ModItems.MOLTEN_INGOT.get()));
        add("molten_armor", ingot, ModItems.MOLTEN_CHESTPLATE.get(), GOAL,
                wears(ModItems.MOLTEN_HELMET.get(), ModItems.MOLTEN_LEGGINGS.get(), ModItems.MOLTEN_BOOTS.get(),
                        ModItems.MOLTEN_CHESTPLATE.get()));

        AdvancementHolder hatched = add("dragon_hatched", ingot, Items.DRAGON_EGG, TASK,
                reached(Milestone.DRAGON_HATCHED));
        AdvancementHolder grown = add("dragon_grown", hatched, ModItems.DRAGON_PET_SPAWN_EGG.get(), TASK,
                reached(Milestone.DRAGON_GROWN));
        add("dragon_breath", grown, Items.DRAGON_BREATH, TASK, reached(Milestone.DRAGON_BREATH));
        add("dragon_armor", grown, ModItems.DIAMOND_DRAGON_ARMOR.get(), TASK, reached(Milestone.DRAGON_ARMORED));
        add("dragon_egg_laid", grown, ModItems.DRAGONS_APPLE.get(), GOAL, reached(Milestone.DRAGON_LAID_EGG));
    }

    private void enderite(AdvancementHolder root) {
        AdvancementHolder ingot = add("enderite_ingot", root, ModItems.ENDERITE_INGOT.get(), TASK,
                hasAny(ModItems.ENDERITE_INGOT.get()));
        // The Enderite Elytra takes the place of the chestplate
        add("enderite_armor", ingot, ModItems.ENDERITE_CHESTPLATE.get(), CHALLENGE,
                wears(ModItems.ENDERITE_HELMET.get(), ModItems.ENDERITE_LEGGINGS.get(), ModItems.ENDERITE_BOOTS.get(),
                        ModItems.ENDERITE_CHESTPLATE.get(), ModItems.ENDERITE_ELYTRA.get()));
        add("ender_bucket", ingot, ModItems.ENDER_BUCKET.get(), TASK, hasAny(ModItems.ENDER_BUCKET.get(),
                ModItems.ENDER_WATER_BUCKET.get(), ModItems.ENDER_LAVA_BUCKET.get()));

        AdvancementHolder wings = add("dragon_wings", ingot, ModItems.DRAGON_WINGS.get(), TASK,
                hasAny(ModItems.DRAGON_WINGS.get()));
        add("elytra_flight", wings, ModItems.ENDERITE_ELYTRA.get(), GOAL,
                PlayerTrigger.TriggerInstance.located(EntityPredicate.Builder.entity()
                        .equipment(EntityEquipmentPredicate.Builder.equipment()
                                .chest(item(ModItems.ENDERITE_ELYTRA.get())))
                        .flags(EntityFlagsPredicate.Builder.flags().setIsFallFlying(true))));

        AdvancementHolder table = add("advanced_enchanting_table", ingot,
                ModBlocks.ADVANCED_ENCHANTING_TABLE.get().asItem(), GOAL,
                hasAny(ModBlocks.ADVANCED_ENCHANTING_TABLE.get()));
        add("all_shelves", table, ModBlocks.ENDER_BOOKSHELF.get().asItem(), TASK,
                reached(Milestone.ALL_SHELVES_USED));
        AdvancementHolder discovery = add("discovery", table, Items.ENCHANTED_BOOK, TASK,
                reached(Milestone.ENCHANTMENT_DISCOVERED));
        add("all_discovered", discovery, Items.WRITTEN_BOOK, CHALLENGE,
                reached(Milestone.ALL_ENCHANTMENTS_DISCOVERED));
        AdvancementHolder removal = add("removal", table, Items.AMETHYST_SHARD, TASK,
                reached(Milestone.ENCHANTMENT_REMOVED));
        add("curse_removal", removal, Items.GRINDSTONE, GOAL, reached(Milestone.CURSE_REMOVED));
    }

    private AdvancementHolder add(String name, AdvancementHolder parent, Item icon, AdvancementType type,
                                  Criterion<?>... criteria) {
        return add(name, parent, new ItemStackTemplate(icon), type, criteria);
    }

    /** An advancement which any one of the criteria completes. */
    private AdvancementHolder add(String name, AdvancementHolder parent, ItemStackTemplate icon, AdvancementType type,
                                  Criterion<?>... criteria) {
        Advancement.Builder builder = Advancement.Builder.advancement()
                .parent(parent)
                .display(icon, title(name), description(name), type, true, true, false)
                .requirements(AdvancementRequirements.Strategy.OR);
        for (int i = 0; i < criteria.length; i++) {
            builder.addCriterion("criterion_" + i, criteria[i]);
        }
        if (type == CHALLENGE) {
            builder.rewards(AdvancementRewards.Builder.experience(CHALLENGE_EXPERIENCE));
        }
        return builder.save(output, id(name));
    }

    private static String id(String name) {
        return OresAndToolsMod.MOD_ID + ":" + name;
    }

    private static Component title(String name) {
        return Component.translatable("advancements." + OresAndToolsMod.MOD_ID + "." + name + ".title");
    }

    private static Component description(String name) {
        return Component.translatable("advancements." + OresAndToolsMod.MOD_ID + "." + name + ".description");
    }

    private static Criterion<?> reached(Milestone milestone) {
        return MilestoneTrigger.TriggerInstance.reached(milestone);
    }

    private ItemPredicate.Builder item(ItemLike... anyOf) {
        return ItemPredicate.Builder.item().of(items, anyOf);
    }

    private Criterion<?> hasAny(ItemLike... anyOf) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(item(anyOf));
    }

    /** Wearing the whole set. Several chestplates can be given, of which any one does. */
    private Criterion<?> wears(Item head, Item legs, Item feet, Item... chest) {
        return PlayerTrigger.TriggerInstance.located(EntityPredicate.Builder.entity()
                .equipment(EntityEquipmentPredicate.Builder.equipment()
                        .head(item(head))
                        .chest(item(Arrays.copyOf(chest, chest.length, ItemLike[].class)))
                        .legs(item(legs))
                        .feet(item(feet))));
    }

    private Criterion<?> hitsWith(EntityType<?> arrow) {
        return PlayerHurtEntityTrigger.TriggerInstance.playerHurtEntityWithDamage(DamagePredicate.Builder.damageInstance()
                .type(DamageSourcePredicate.Builder.damageType()
                        .direct(EntityPredicate.Builder.entity().of(entityTypes, arrow))));
    }
}
