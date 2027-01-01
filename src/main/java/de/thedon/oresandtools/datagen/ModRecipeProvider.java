package de.thedon.oresandtools.datagen;

import de.thedon.oresandtools.recipe.EmptyTomeIngredient;
import net.minecraft.world.item.ItemStackTemplate;
import java.util.Optional;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.core.registries.MultiRegistryBootstrap;
import java.util.Set;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.crafting.CookingBookCategory;
import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.effect.ModPotions;
import net.minecraft.core.Holder;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import de.thedon.oresandtools.block.ModBlocks;
import de.thedon.oresandtools.block.ModOres;
import de.thedon.oresandtools.item.ModItems;
import de.thedon.oresandtools.util.ModTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
    }

    public static MultiRegistryBootstrap create() {
        return new MultiRegistryBootstrap() {
            @Override
            public Set<ResourceKey<? extends Registry<?>>> requestedRegistries() {
                return Set.of(Registries.RECIPE, Registries.ADVANCEMENT);
            }

            @Override
            public void run(MultiRegistryBootstrap.BootstrapGetter registries) {
                new ModRecipeProvider(registries.get(Registries.RECIPE), registries.get(Registries.ADVANCEMENT)).buildRecipes();
            }
        };
    }

    @Override
    protected void buildRecipes() {
        brewingRecipes();

        /* NORMAL ITEMS */
        shaped(RecipeCategory.FOOD, ModItems.DRAGONS_APPLE.get())
                .define('V', ModItems.ENDERITE_DUST.get())
                .define('O', ModItems.OBSIDIAN_SHARD.get())
                .define('A', Items.APPLE)
                .pattern("VOV")
                .pattern("OAO")
                .pattern("VOV")
                .unlockedBy(getHasMaterials(ModItems.DRAGONS_APPLE.get()), has(ModTags.Items.DRAGON_APPLE_MATERIALS))
                .save(output);
        shaped(RecipeCategory.MISC, ModItems.HARDENED_DIAMOND.get())
                .define('O', Blocks.OBSIDIAN)
                .define('D', Items.DIAMOND)
                .define('S', ModItems.DIAMOND_SHARD.get())
                .pattern("SOS")
                .pattern("ODO")
                .pattern("SOS")
                .unlockedBy(getHasMaterials(ModItems.HARDENED_DIAMOND.get()), has(ModTags.Items.HARDENED_DIAMOND_MATERIALS))
                .save(output, ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, getItemName(ModItems.HARDENED_DIAMOND.get()) + "_shaped")));
        shaped(RecipeCategory.DECORATIONS, ModBlocks.STEEL_ANVIL.get())
                .define('B', ModBlocks.STEEL_BLOCK.get())
                .define('I', ModItems.STEEL_INGOT.get())
                .pattern("BBB")
                .pattern(" I ")
                .pattern("III")
                .unlockedBy(getHasMaterials(ModBlocks.STEEL_ANVIL.get()), has(ModBlocks.STEEL_BLOCK.get()))
                .save(output);
        shaped(RecipeCategory.DECORATIONS, ModBlocks.ENDERITE_ANVIL.get())
                .define('E', ModItems.ENDERITE_INGOT.get())
                .define('A', ModBlocks.STEEL_ANVIL.get())
                .pattern(" E ")
                .pattern("EAE")
                .pattern(" E ")
                .unlockedBy(getHasMaterials(ModBlocks.ENDERITE_ANVIL.get()), has(ModBlocks.STEEL_ANVIL.get()))
                .save(output);
        shaped(RecipeCategory.MISC, ModItems.IMPROVISED_REACTOR.get())
                .define('C', ItemTags.COALS)
                .define('U', ModItems.URANIUM_INGOT.get())
                .define('B', Items.WATER_BUCKET)
                .pattern("C")
                .pattern("U")
                .pattern("B")
                .unlockedBy(getHasMaterials(ModItems.IMPROVISED_REACTOR.get()), has(ModTags.Items.IMPROVISED_REACTOR_MATERIALS))
                .save(output);
        shaped(RecipeCategory.COMBAT, ModItems.OBSIDIAN_SHIELD.get())
                .define('O', Blocks.OBSIDIAN)
                .define('N', Items.NETHERITE_INGOT)
                .pattern("ONO")
                .pattern("OOO")
                .pattern(" O ")
                .unlockedBy(getHasMaterials(ModItems.OBSIDIAN_SHIELD.get()), has(ModTags.Items.OBSIDIAN_SHIELD_MATERIALS))
                .save(output);
        shaped(RecipeCategory.MISC, ModItems.STEEL_CHUNK.get(), 2)
                .define('C', ItemTags.COALS)
                .define('I', Items.RAW_IRON)
                .pattern("CI")
                .pattern("IC")
                .unlockedBy(getHasMaterials(ModItems.STEEL_CHUNK.get()), has(ModTags.Items.STEEL_CHUNK_MATERIALS))
                .save(output);
        shaped(RecipeCategory.MISC, ModItems.STEEL_CHUNK.get())
                .define('C', ItemTags.COALS)
                .define('I', Items.IRON_NUGGET)
                .pattern("III")
                .pattern("ICI")
                .pattern("III")
                .unlockedBy(getHasMaterials(ModItems.STEEL_CHUNK.get()), has(ModTags.Items.STEEL_CHUNK_MATERIALS))
                .save(output, ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, getItemName(ModItems.STEEL_CHUNK.get()) + "_2")));
        shaped(RecipeCategory.COMBAT, ModItems.ENDERITE_BOW.get())
                .define('V', ModItems.ENDERITE_INGOT.get())
                .define('S', Items.STRING)
                .pattern(" VS")
                .pattern("V S")
                .pattern(" VS")
                .unlockedBy(getHasMaterials(ModItems.ENDERITE_BOW.get()), has(ModTags.Items.ENDERITE_TOOL_MATERIALS))
                .save(output);
        shaped(RecipeCategory.MISC, ModItems.ENDERITE_INGOT.get())
                .define('V', ModItems.ENDERITE_DUST.get())
                .define('S', ModItems.STEEL_INGOT.get())
                .pattern("VVV")
                .pattern("VSV")
                .pattern("VVV")
                .unlockedBy(getHasMaterials(ModItems.ENDERITE_INGOT.get()), has(ModTags.Items.ENDERITE_INGOT_MATERIALS))
                .save(output, ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, getItemName(ModItems.ENDERITE_INGOT.get()) + "_2")));
        shaped(RecipeCategory.MISC, ModItems.ENDERITE_UPGRADE_SMITHING_TEMPLATE.get(), 2)
                .define('T', ModItems.ENDERITE_UPGRADE_SMITHING_TEMPLATE.get())
                .define('E', Blocks.END_STONE)
                .define('N', Items.NETHERITE_INGOT)
                .pattern("T")
                .pattern("E")
                .pattern("N")
                .unlockedBy(getHasMaterials(ModItems.ENDERITE_UPGRADE_SMITHING_TEMPLATE.get()), has(ModTags.Items.ENDERITE_TOOL_MATERIALS))
                .save(output);
        shaped(RecipeCategory.MISC, ModItems.ENDERITE_LEATHER.get())
                .define('V', ModItems.ENDERITE_DUST.get())
                .define('L', Items.LEATHER)
                .pattern("VVV")
                .pattern("VLV")
                .pattern("VVV")
                .unlockedBy(getHasMaterials(ModItems.ENDERITE_LEATHER.get()), has(ModTags.Items.ENDERITE_LEATHER_MATERIALS))
                .save(output);
        shaped(RecipeCategory.MISC, ModItems.DRAGON_WINGS.get())
                .define('I', ModItems.ENDERITE_INGOT.get())
                .define('L', ModItems.ENDERITE_LEATHER.get())
                .define('B', Items.DRAGON_BREATH)
                .define('M', Items.PHANTOM_MEMBRANE)
                .pattern("III")
                .pattern("LBL")
                .pattern("MMM")
                .unlockedBy(getHasName(ModItems.ENDERITE_LEATHER.get()), has(ModItems.ENDERITE_LEATHER.get()))
                .save(output);
        SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(ModItems.ENDERITE_UPGRADE_SMITHING_TEMPLATE),
                        Ingredient.of(Items.ELYTRA),
                        Ingredient.of(ModItems.DRAGON_WINGS),
                        RecipeCategory.TRANSPORTATION,
                        ModItems.ENDERITE_ELYTRA.get()
                )
                .unlocks(getHasName(ModItems.DRAGON_WINGS.get()), this.has(ModItems.DRAGON_WINGS.get()))
                .save(this.output, ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID,
                        getItemName(ModItems.ENDERITE_ELYTRA.get()) + "_smithing")));
        // Like vanilla arrows, with a shard as the head
        shaped(RecipeCategory.COMBAT, ModItems.OBSIDIAN_ARROW.get(), 4)
                .define('X', ModItems.OBSIDIAN_SHARD.get())
                .define('#', Items.STICK)
                .define('Y', Items.FEATHER)
                .pattern("X")
                .pattern("#")
                .pattern("Y")
                .unlockedBy(getHasName(ModItems.OBSIDIAN_SHARD), has(ModItems.OBSIDIAN_SHARD.get()))
                .save(output);

        shaped(RecipeCategory.COMBAT, ModItems.DIAMOND_ARROW.get(), 4)
                .define('X', ModItems.DIAMOND_SHARD.get())
                .define('#', Items.STICK)
                .define('Y', Items.FEATHER)
                .pattern("X")
                .pattern("#")
                .pattern("Y")
                .unlockedBy(getHasName(ModItems.DIAMOND_SHARD), has(ModItems.DIAMOND_SHARD.get()))
                .save(output);

        shaped(RecipeCategory.COMBAT, ModItems.EMERALD_ARROW.get(), 4)
                .define('X', ModItems.EMERALD_SHARD.get())
                .define('#', Items.STICK)
                .define('Y', Items.FEATHER)
                .pattern("X")
                .pattern("#")
                .pattern("Y")
                .unlockedBy(getHasName(ModItems.EMERALD_SHARD), has(ModItems.EMERALD_SHARD.get()))
                .save(output);

        shaped(RecipeCategory.TOOLS, ModItems.TOME.get())
                .define('B', Items.BOOK)
                .define('E', Items.EMERALD)
                .define('L', Items.LAPIS_LAZULI)
                .pattern("LEL")
                .pattern("EBE")
                .pattern("LEL")
                .unlockedBy(getHasName(Items.BOOK), has(Items.EMERALD))
                .save(output);

        shaped(RecipeCategory.TOOLS, ModItems.ENDER_BUCKET.get())
                .define('I', ModItems.ENDERITE_INGOT.get())
                .define('P', Items.ENDER_PEARL)
                .pattern("IPI")
                .pattern(" I ")
                .unlockedBy(getHasMaterials(ModItems.ENDER_BUCKET.get()), has(ModItems.ENDERITE_INGOT.get()))
                .save(output);
        emptyingRecipe(ModItems.ENDER_WATER_BUCKET.get(), "water");
        emptyingRecipe(ModItems.ENDER_LAVA_BUCKET.get(), "lava");
        shaped(RecipeCategory.TOOLS, ModItems.ENDER_TOME.get())
                .define('T', EmptyTomeIngredient.INSTANCE.toVanilla())
                .define('L', ModItems.ENDERITE_LEATHER.get())
                .define('E', Items.ENDER_EYE)
                .define('S', ModItems.OBSIDIAN_SHARD.get())
                .pattern("SLS")
                .pattern("ETE")
                .pattern("SLS")
                .unlockedBy(getHasName(ModItems.TOME), has(ModItems.TOME.get()))
                .save(output);

        // The shape of a horseshoe magnet with red tips
        shaped(RecipeCategory.TOOLS, ModItems.MAGNET.get())
                .define('#', ModTags.Items.STEEL_TOOL_MATERIALS)
                .define('R', Items.REDSTONE)
                .pattern("R R")
                .pattern("# #")
                .pattern("###")
                .unlockedBy(getHasName(ModItems.STEEL_INGOT), has(ModTags.Items.STEEL_TOOL_MATERIALS))
                .save(output);

        shaped(RecipeCategory.MISC, ModItems.SHULKER_BACKPACK.get())
                .define('L', ModItems.ENDERITE_LEATHER.get())
                .define('I', ModItems.ENDERITE_INGOT.get())
                .define('S', Blocks.SHULKER_BOX)
                .define('E', Items.ENDER_EYE)
                .pattern("LSL")
                .pattern("IEI")
                .pattern("LSL")
                .unlockedBy(getHasMaterials(ModItems.SHULKER_BACKPACK.get()), has(ModTags.Items.SHULKER_BACKPACK_MATERIALS))
                .save(output);
        shaped(RecipeCategory.MISC, ModItems.ENDERITE_CHEST_UPGRADE.get())
                .define('S', ModItems.STEEL_INGOT.get())
                .define('V', ModItems.ENDERITE_INGOT.get())
                .pattern("SVS")
                .pattern("S S")
                .pattern("SSS")
                .unlockedBy(getHasMaterials(ModItems.ENDERITE_CHEST_UPGRADE.get()), has(ModTags.Items.ENDERITE_CHEST_UPGRADE_MATERIALS))
                .save(output);
        shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.CRYING_OBSIDIAN)
                .define('S', ModItems.OBSIDIAN_SHARD.get())
                .define('O', Blocks.OBSIDIAN)
                .pattern("SSS")
                .pattern("SOS")
                .pattern("SSS")
                .unlockedBy(getHasMaterials(Blocks.CRYING_OBSIDIAN), has(Blocks.OBSIDIAN))
                .save(output);

        /* NINE BLOCK STORAGE */
        nineBlockStorageRecipes(output, RecipeCategory.MISC, ModItems.HARDENED_DIAMOND.get(),
                RecipeCategory.BUILDING_BLOCKS, ModBlocks.HARDENED_DIAMOND_BLOCK.get());
        nineBlockStorageRecipes(output, RecipeCategory.MISC, ModItems.STEEL_INGOT.get(),
                RecipeCategory.BUILDING_BLOCKS, ModBlocks.STEEL_BLOCK.get());
        nineBlockStorageRecipes(output, RecipeCategory.MISC, ModItems.URANIUM_INGOT.get(),
                RecipeCategory.BUILDING_BLOCKS, ModBlocks.URANIUM_BLOCK.get());
        nineBlockStorageRecipes(output, RecipeCategory.MISC, ModItems.RAW_URANIUM.get(),
                RecipeCategory.BUILDING_BLOCKS, ModBlocks.RAW_URANIUM_BLOCK.get());
        nineBlockStorageRecipes(output, RecipeCategory.MISC, ModItems.ENDERITE_INGOT.get(),
                RecipeCategory.BUILDING_BLOCKS, ModBlocks.ENDERITE_BLOCK.get());
        nineBlockStorageRecipes(output, RecipeCategory.MISC, ModItems.MOLTEN_INGOT.get(),
                RecipeCategory.BUILDING_BLOCKS, ModBlocks.MOLTEN_BLOCK.get());

        // A core of uranium with TNT all around it
        shaped(RecipeCategory.REDSTONE, ModBlocks.NUKE.get())
                .define('T', Blocks.TNT)
                .define('U', ModBlocks.URANIUM_BLOCK.get())
                .pattern("TTT")
                .pattern("TUT")
                .pattern("TTT")
                .unlockedBy("has_uranium_block", has(ModBlocks.URANIUM_BLOCK.get()))
                .save(output);

        shaped(RecipeCategory.DECORATIONS, ModBlocks.ADVANCED_ENCHANTING_TABLE.get())
                .define('E', Items.DRAGON_EGG)
                .define('M', ModItems.MOLTEN_INGOT.get())
                .define('T', Items.ENCHANTING_TABLE)
                .define('B', ModBlocks.ENDERITE_BLOCK.get())
                .pattern(" E ")
                .pattern("MTM")
                .pattern("BBB")
                .unlockedBy(getHasName(Items.DRAGON_EGG), has(Items.DRAGON_EGG))
                .save(output);
        // The only way to get the egg back. Everything else is lost, so it can't be multiplied
        shapeless(RecipeCategory.MISC, Items.DRAGON_EGG)
                .requires(ModBlocks.ADVANCED_ENCHANTING_TABLE.get())
                .unlockedBy("has_advanced_enchanting_table", has(ModBlocks.ADVANCED_ENCHANTING_TABLE.get()))
                .save(output, OresAndToolsMod.MOD_ID + ":dragon_egg_from_advanced_enchanting_table");

        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.ENDER_BOOKSHELF.get())
                .define('#', Items.PURPUR_BLOCK)
                .define('T', EmptyTomeIngredient.INSTANCE.toVanilla())
                .pattern("###")
                .pattern("TTT")
                .pattern("###")
                .unlockedBy(getHasName(ModItems.TOME.get()), has(ModItems.TOME.get()))
                .save(output);
        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CHISELED_ENDER_BOOKSHELF.get())
                .define('#', Items.PURPUR_BLOCK)
                .define('S', Items.PURPUR_SLAB)
                .pattern("###")
                .pattern("SSS")
                .pattern("###")
                .unlockedBy(getHasName(Items.PURPUR_BLOCK), has(Items.PURPUR_BLOCK))
                .save(output);
        nineBlockStorageRecipes(output, RecipeCategory.MISC, ModItems.OBSIDIAN_SHARD.get(),
                RecipeCategory.BUILDING_BLOCKS, Blocks.OBSIDIAN);

        /* CHESTS */
        shaped(RecipeCategory.MISC, ModBlocks.ENDERITE_CHEST.get())
                .define('S', ModItems.STEEL_INGOT.get())
                .define('V', ModItems.ENDERITE_INGOT.get())
                .define('C', Blocks.CHEST)
                .pattern("SVS")
                .pattern("SCS")
                .pattern("SSS")
                .unlockedBy(getHasMaterials(ModBlocks.ENDERITE_CHEST.get()), has(ModTags.Items.ENDERITE_CHEST_MATERIALS))
                .save(output);

        /* SMELTING & BLASTING */
        oreSmelting(output, List.of(ModBlocks.OBSIDIAN_ORE.get(), ModBlocks.DEEPSLATE_OBSIDIAN_ORE.get()), RecipeCategory.BUILDING_BLOCKS,
                Blocks.OBSIDIAN, 5.0F, 500, "obsidian");
        oreBlasting(output, List.of(ModBlocks.OBSIDIAN_ORE.get(), ModBlocks.DEEPSLATE_OBSIDIAN_ORE.get()), RecipeCategory.BUILDING_BLOCKS,
                Blocks.OBSIDIAN, 3.0F, 600, "obsidian");
        oreBlasting(output, List.of(ModItems.STEEL_CHUNK.get()), RecipeCategory.BUILDING_BLOCKS,
                ModItems.STEEL_INGOT.get(), 1.5F, 300, "steel_ingot");
        oreSmelting(output, List.of(ModItems.RAW_URANIUM.get(), ModBlocks.URANIUM_ORE.get(), ModBlocks.DEEPSLATE_URANIUM_ORE.get()),
                RecipeCategory.BUILDING_BLOCKS, ModItems.URANIUM_INGOT.get(), 1.0F, 200, "uranium_ingot");
        oreBlasting(output, List.of(ModItems.RAW_URANIUM.get(), ModBlocks.URANIUM_ORE.get(), ModBlocks.DEEPSLATE_URANIUM_ORE.get()),
                RecipeCategory.BUILDING_BLOCKS, ModItems.URANIUM_INGOT.get(), 0.75F, 200, "uranium_ingot");
        oreSmelting(output, List.of(ModBlocks.ENDERITE_ORE.get(), ModBlocks.DEEPSLATE_ENDERITE_ORE.get(), ModBlocks.ENDSTONE_ENDERITE_ORE.get()),
                RecipeCategory.BUILDING_BLOCKS, ModItems.ENDERITE_DUST.get(), 3.0F, 180, "enderite_dust");
        oreBlasting(output, List.of(ModBlocks.ENDERITE_ORE.get(), ModBlocks.DEEPSLATE_ENDERITE_ORE.get(), ModBlocks.ENDSTONE_ENDERITE_ORE.get()),
                RecipeCategory.BUILDING_BLOCKS, ModItems.ENDERITE_DUST.get(), 2.0F, 180, "enderite_dust");
        oreSmelting(output, List.of(ModBlocks.XP_ORE.get(), ModBlocks.DEEPSLATE_XP_ORE.get()),
                RecipeCategory.BUILDING_BLOCKS, Blocks.STONE, 10.0F, 200, "xp");
        oreBlasting(output, List.of(ModBlocks.XP_ORE.get(), ModBlocks.DEEPSLATE_XP_ORE.get()),
                RecipeCategory.BUILDING_BLOCKS, Blocks.STONE, 5.0F, 400, "xp");
        oreSmelting(output, List.of(ModBlocks.QUARTZ_ORE.get(), ModBlocks.DEEPSLATE_QUARTZ_ORE.get()),
                RecipeCategory.BUILDING_BLOCKS, Items.QUARTZ, 0.2F, 200, "quartz");
        oreBlasting(output, List.of(ModBlocks.QUARTZ_ORE.get(), ModBlocks.DEEPSLATE_QUARTZ_ORE.get()),
                RecipeCategory.BUILDING_BLOCKS, Items.QUARTZ, 0.2F, 100, "quartz");
        ModOres.variants().forEach(this::oreVariantRecipes);

        /* NUGGETS & SHARDS */
        nineBlockStorageRecipes(output, RecipeCategory.MISC, ModItems.URANIUM_NUGGET.get(),
                RecipeCategory.MISC, ModItems.URANIUM_INGOT.get(), "uranium_ingot_from_nuggets", null, "uranium_nugget", null);
        nineBlockStorageRecipes(output, RecipeCategory.MISC, ModItems.DIAMOND_SHARD.get(),
                RecipeCategory.MISC, Items.DIAMOND, "diamond_from_shards", null, "diamond_shard", null);
        nineBlockStorageRecipes(output, RecipeCategory.MISC, ModItems.EMERALD_SHARD.get(),
                RecipeCategory.MISC, Items.EMERALD, "emerald_from_shards", null, "emerald_shard", null);

        /* TOOLS */
        hammerBuilder(ModItems.WOODEN_HAMMER.get(), ItemTags.WOODEN_TOOL_MATERIALS).save(output);
        hammerBuilder(ModItems.COPPER_HAMMER.get(), ItemTags.COPPER_TOOL_MATERIALS).save(output);
        hammerBuilder(ModItems.STONE_HAMMER.get(), ItemTags.STONE_TOOL_MATERIALS).save(output);
        hammerBuilder(ModItems.GOLDEN_HAMMER.get(), ItemTags.GOLD_TOOL_MATERIALS).save(output);
        hammerBuilder(ModItems.IRON_HAMMER.get(), ItemTags.IRON_TOOL_MATERIALS).save(output);
        hammerBuilder(ModItems.DIAMOND_HAMMER.get(), ItemTags.DIAMOND_TOOL_MATERIALS).save(output);
        
        toolSetRecipes(output, ModTags.Items.STEEL_TOOL_MATERIALS,
                ModItems.STEEL_AXE.get(),
                ModItems.STEEL_HOE.get(),
                ModItems.STEEL_PICKAXE.get(),
                ModItems.STEEL_SHOVEL.get(),
                ModItems.STEEL_HAMMER.get(),
                ModItems.STEEL_SWORD.get());
        toolSetRecipes(output, ModTags.Items.EMERALD_TOOL_MATERIALS,
                ModItems.EMERALD_AXE.get(),
                ModItems.EMERALD_HOE.get(),
                ModItems.EMERALD_PICKAXE.get(),
                ModItems.EMERALD_SHOVEL.get(),
                ModItems.EMERALD_HAMMER.get(),
                ModItems.EMERALD_SWORD.get());
        toolSetRecipes(output, ModTags.Items.H_DIAMOND_TOOL_MATERIALS,
                ModItems.HARDENED_DIAMOND_AXE.get(),
                ModItems.HARDENED_DIAMOND_HOE.get(),
                ModItems.HARDENED_DIAMOND_PICKAXE.get(),
                ModItems.HARDENED_DIAMOND_SHOVEL.get(),
                ModItems.HARDENED_DIAMOND_HAMMER.get(),
                ModItems.HARDENED_DIAMOND_SWORD.get());
        toolSetRecipes(output, ModTags.Items.OBSIDIAN_TOOL_MATERIALS,
                ModItems.OBSIDIAN_AXE.get(),
                ModItems.OBSIDIAN_HOE.get(),
                ModItems.OBSIDIAN_PICKAXE.get(),
                ModItems.OBSIDIAN_SHOVEL.get(),
                ModItems.OBSIDIAN_HAMMER.get(),
                ModItems.OBSIDIAN_SWORD.get());
        
        netheriteSmithing(ModItems.DIAMOND_HAMMER.get(), RecipeCategory.TOOLS, ModItems.NETHERITE_HAMMER.get());

        moltenSmithing(Items.DIAMOND_SHOVEL, RecipeCategory.TOOLS, ModItems.MOLTEN_SHOVEL.get());
        moltenSmithing(Items.DIAMOND_PICKAXE, RecipeCategory.TOOLS, ModItems.MOLTEN_PICKAXE.get());
        moltenSmithing(Items.DIAMOND_AXE, RecipeCategory.TOOLS, ModItems.MOLTEN_AXE.get());
        moltenSmithing(Items.DIAMOND_HOE, RecipeCategory.TOOLS, ModItems.MOLTEN_HOE.get());
        moltenSmithing(ModItems.DIAMOND_HAMMER.get(), RecipeCategory.TOOLS, ModItems.MOLTEN_HAMMER.get());
        moltenSmithing(Items.DIAMOND_SWORD, RecipeCategory.COMBAT, ModItems.MOLTEN_SWORD.get());

        enderiteSmithing(Items.NETHERITE_SHOVEL, RecipeCategory.TOOLS, ModItems.ENDERITE_SHOVEL.get());
        enderiteSmithing(Items.NETHERITE_PICKAXE, RecipeCategory.TOOLS, ModItems.ENDERITE_PICKAXE.get());
        enderiteSmithing(Items.NETHERITE_AXE, RecipeCategory.TOOLS, ModItems.ENDERITE_AXE.get());
        enderiteSmithing(Items.NETHERITE_HOE, RecipeCategory.TOOLS, ModItems.ENDERITE_HOE.get());
        enderiteSmithing(ModItems.NETHERITE_HAMMER.get(), RecipeCategory.TOOLS, ModItems.ENDERITE_HAMMER.get());
        enderiteSmithing(Items.NETHERITE_SWORD, RecipeCategory.COMBAT, ModItems.ENDERITE_SWORD.get());

        spearBuilder(ModItems.STEEL_SPEAR.get(), ModTags.Items.STEEL_TOOL_MATERIALS).save(output);
        spearBuilder(ModItems.EMERALD_SPEAR.get(), ModTags.Items.EMERALD_TOOL_MATERIALS).save(output);
        spearBuilder(ModItems.HARDENED_DIAMOND_SPEAR.get(), ModTags.Items.H_DIAMOND_TOOL_MATERIALS).save(output);
        spearBuilder(ModItems.OBSIDIAN_SPEAR.get(), ModTags.Items.OBSIDIAN_TOOL_MATERIALS).save(output);
        uraniumSmithing(ModItems.STEEL_SPEAR.get(), RecipeCategory.COMBAT, ModItems.URANIUM_SPEAR.get());
        moltenSmithing(Items.DIAMOND_SPEAR, RecipeCategory.COMBAT, ModItems.MOLTEN_SPEAR.get());
        enderiteSmithing(Items.NETHERITE_SPEAR, RecipeCategory.COMBAT, ModItems.ENDERITE_SPEAR.get());

        horseArmorBuilder(ModItems.STEEL_HORSE_ARMOR.get(), ModTags.Items.STEEL_TOOL_MATERIALS).save(output);
        nautilusArmorBuilder(ModItems.STEEL_NAUTILUS_ARMOR.get(), ModTags.Items.STEEL_TOOL_MATERIALS).save(output);
        horseArmorBuilder(ModItems.EMERALD_HORSE_ARMOR.get(), ModTags.Items.EMERALD_TOOL_MATERIALS).save(output);
        nautilusArmorBuilder(ModItems.EMERALD_NAUTILUS_ARMOR.get(), ModTags.Items.EMERALD_TOOL_MATERIALS).save(output);
        horseArmorBuilder(ModItems.HARDENED_DIAMOND_HORSE_ARMOR.get(), ModTags.Items.H_DIAMOND_TOOL_MATERIALS).save(output);
        nautilusArmorBuilder(ModItems.HARDENED_DIAMOND_NAUTILUS_ARMOR.get(), ModTags.Items.H_DIAMOND_TOOL_MATERIALS).save(output);
        horseArmorBuilder(ModItems.OBSIDIAN_HORSE_ARMOR.get(), ModTags.Items.OBSIDIAN_TOOL_MATERIALS).save(output);
        nautilusArmorBuilder(ModItems.OBSIDIAN_NAUTILUS_ARMOR.get(), ModTags.Items.OBSIDIAN_TOOL_MATERIALS).save(output);
        uraniumSmithing(ModItems.STEEL_HORSE_ARMOR.get(), RecipeCategory.COMBAT, ModItems.URANIUM_HORSE_ARMOR.get());
        moltenSmithing(Items.DIAMOND_HORSE_ARMOR, RecipeCategory.COMBAT, ModItems.MOLTEN_HORSE_ARMOR.get());
        enderiteSmithing(Items.NETHERITE_HORSE_ARMOR, RecipeCategory.COMBAT, ModItems.ENDERITE_HORSE_ARMOR.get());
        uraniumSmithing(ModItems.STEEL_NAUTILUS_ARMOR.get(), RecipeCategory.COMBAT, ModItems.URANIUM_NAUTILUS_ARMOR.get());
        moltenSmithing(Items.DIAMOND_NAUTILUS_ARMOR, RecipeCategory.COMBAT, ModItems.MOLTEN_NAUTILUS_ARMOR.get());
        enderiteSmithing(Items.NETHERITE_NAUTILUS_ARMOR, RecipeCategory.COMBAT, ModItems.ENDERITE_NAUTILUS_ARMOR.get());
        dragonArmorBuilder(ModItems.STEEL_DRAGON_ARMOR.get(), tag(ModTags.Items.STEEL_TOOL_MATERIALS))
                .unlockedBy(getHasName(ModItems.STEEL_DRAGON_ARMOR.get()), has(ModTags.Items.STEEL_TOOL_MATERIALS)).save(output);
        dragonArmorBuilder(ModItems.EMERALD_DRAGON_ARMOR.get(), tag(ModTags.Items.EMERALD_TOOL_MATERIALS))
                .unlockedBy(getHasName(ModItems.EMERALD_DRAGON_ARMOR.get()), has(ModTags.Items.EMERALD_TOOL_MATERIALS)).save(output);
        dragonArmorBuilder(ModItems.HARDENED_DIAMOND_DRAGON_ARMOR.get(), tag(ModTags.Items.H_DIAMOND_TOOL_MATERIALS))
                .unlockedBy(getHasName(ModItems.HARDENED_DIAMOND_DRAGON_ARMOR.get()), has(ModTags.Items.H_DIAMOND_TOOL_MATERIALS)).save(output);
        dragonArmorBuilder(ModItems.OBSIDIAN_DRAGON_ARMOR.get(), tag(ModTags.Items.OBSIDIAN_TOOL_MATERIALS))
                .unlockedBy(getHasName(ModItems.OBSIDIAN_DRAGON_ARMOR.get()), has(ModTags.Items.OBSIDIAN_TOOL_MATERIALS)).save(output);
        dragonArmorBuilder(ModItems.DIAMOND_DRAGON_ARMOR.get(), Ingredient.of(Items.DIAMOND))
                .unlockedBy(getHasName(Items.DIAMOND), has(Items.DIAMOND)).save(output);
        netheriteSmithing(ModItems.DIAMOND_DRAGON_ARMOR.get(), RecipeCategory.COMBAT, ModItems.NETHERITE_DRAGON_ARMOR.get());
        uraniumSmithing(ModItems.STEEL_DRAGON_ARMOR.get(), RecipeCategory.COMBAT, ModItems.URANIUM_DRAGON_ARMOR.get());
        moltenSmithing(ModItems.DIAMOND_DRAGON_ARMOR.get(), RecipeCategory.COMBAT, ModItems.MOLTEN_DRAGON_ARMOR.get());
        enderiteSmithing(ModItems.NETHERITE_DRAGON_ARMOR.get(), RecipeCategory.COMBAT, ModItems.ENDERITE_DRAGON_ARMOR.get());
        steelSmithing(Items.WOLF_ARMOR, RecipeCategory.COMBAT, ModItems.STEEL_WOLF_ARMOR.get());
        Item wolfArmor = ModItems.STEEL_WOLF_ARMOR.get();
        CustomCraftingRecipeBuilder.customCrafting(RecipeCategory.MISC, (commonInfo, bookInfo) ->
                        new DyeRecipe(commonInfo, bookInfo, Ingredient.of(wolfArmor), this.tag(ItemTags.DYES), new ItemStackTemplate(wolfArmor)))
                .unlockedBy(getHasName(wolfArmor), this.has(wolfArmor))
                .group("dyed_armor")
                .save(this.output, OresAndToolsMod.MOD_ID + ":" + getItemName(wolfArmor) + "_dyed");

        /* ARMOR */
        armorSetRecipes(output, ModTags.Items.EMERALD_TOOL_MATERIALS,
                ModItems.EMERALD_HELMET.get(),
                ModItems.EMERALD_CHESTPLATE.get(),
                ModItems.EMERALD_LEGGINGS.get(),
                ModItems.EMERALD_BOOTS.get());
        armorSetRecipes(output, ModTags.Items.H_DIAMOND_TOOL_MATERIALS,
                ModItems.HARDENED_DIAMOND_HELMET.get(),
                ModItems.HARDENED_DIAMOND_CHESTPLATE.get(),
                ModItems.HARDENED_DIAMOND_LEGGINGS.get(),
                ModItems.HARDENED_DIAMOND_BOOTS.get());
        armorSetRecipes(output, ModTags.Items.OBSIDIAN_TOOL_MATERIALS,
                ModItems.OBSIDIAN_HELMET.get(),
                ModItems.OBSIDIAN_CHESTPLATE.get(),
                ModItems.OBSIDIAN_LEGGINGS.get(),
                ModItems.OBSIDIAN_BOOTS.get());
        armorSetRecipes(output, ModTags.Items.STEEL_TOOL_MATERIALS,
                ModItems.STEEL_HELMET.get(),
                ModItems.STEEL_CHESTPLATE.get(),
                ModItems.STEEL_LEGGINGS.get(),
                ModItems.STEEL_BOOTS.get());

        moltenSmithing(Items.DIAMOND_HELMET, RecipeCategory.COMBAT, ModItems.MOLTEN_HELMET.get());
        moltenSmithing(Items.DIAMOND_CHESTPLATE, RecipeCategory.COMBAT, ModItems.MOLTEN_CHESTPLATE.get());
        moltenSmithing(Items.DIAMOND_LEGGINGS, RecipeCategory.COMBAT, ModItems.MOLTEN_LEGGINGS.get());
        moltenSmithing(Items.DIAMOND_BOOTS, RecipeCategory.COMBAT, ModItems.MOLTEN_BOOTS.get());

        enderiteSmithing(Items.NETHERITE_HELMET, RecipeCategory.COMBAT, ModItems.ENDERITE_HELMET.get());
        enderiteSmithing(Items.NETHERITE_CHESTPLATE, RecipeCategory.COMBAT, ModItems.ENDERITE_CHESTPLATE.get());
        enderiteSmithing(Items.NETHERITE_LEGGINGS, RecipeCategory.COMBAT, ModItems.ENDERITE_LEGGINGS.get());
        enderiteSmithing(Items.NETHERITE_BOOTS, RecipeCategory.COMBAT, ModItems.ENDERITE_BOOTS.get());

        /* Steel gear is upgraded with uranium, without a template */
        uraniumSmithing(ModItems.STEEL_SHOVEL.get(), RecipeCategory.TOOLS, ModItems.URANIUM_SHOVEL.get());
        uraniumSmithing(ModItems.STEEL_PICKAXE.get(), RecipeCategory.TOOLS, ModItems.URANIUM_PICKAXE.get());
        uraniumSmithing(ModItems.STEEL_AXE.get(), RecipeCategory.TOOLS, ModItems.URANIUM_AXE.get());
        uraniumSmithing(ModItems.STEEL_HOE.get(), RecipeCategory.TOOLS, ModItems.URANIUM_HOE.get());
        uraniumSmithing(ModItems.STEEL_HAMMER.get(), RecipeCategory.TOOLS, ModItems.URANIUM_HAMMER.get());
        uraniumSmithing(ModItems.STEEL_SWORD.get(), RecipeCategory.COMBAT, ModItems.URANIUM_SWORD.get());
        uraniumSmithing(ModItems.STEEL_HELMET.get(), RecipeCategory.COMBAT, ModItems.URANIUM_HELMET.get());
        uraniumSmithing(ModItems.STEEL_CHESTPLATE.get(), RecipeCategory.COMBAT, ModItems.URANIUM_CHESTPLATE.get());
        uraniumSmithing(ModItems.STEEL_LEGGINGS.get(), RecipeCategory.COMBAT, ModItems.URANIUM_LEGGINGS.get());
        uraniumSmithing(ModItems.STEEL_BOOTS.get(), RecipeCategory.COMBAT, ModItems.URANIUM_BOOTS.get());
    }
    
    /** Smelting a silk touched ore gives the same as smelting its stone counterpart. */
    private void oreVariantRecipes(ModOres.Variant ore) {
        switch (ore.mineral()) {
            case COAL -> cookOre(ore, Items.COAL, 0.1F, 200, 0.1F, 100, "coal");
            case IRON -> cookOre(ore, Items.IRON_INGOT, 0.7F, 200, 0.7F, 100, "iron_ingot");
            case COPPER -> cookOre(ore, Items.COPPER_INGOT, 0.7F, 200, 0.7F, 100, "copper_ingot");
            case GOLD -> cookOre(ore, Items.GOLD_INGOT, 1.0F, 200, 1.0F, 100, "gold_ingot");
            case REDSTONE -> cookOre(ore, Items.REDSTONE, 0.7F, 200, 0.7F, 100, "redstone");
            case LAPIS -> cookOre(ore, Items.LAPIS_LAZULI, 0.2F, 200, 0.2F, 100, "lapis_lazuli");
            case DIAMOND -> cookOre(ore, Items.DIAMOND, 1.0F, 200, 1.0F, 100, "diamond");
            case EMERALD -> cookOre(ore, Items.EMERALD, 1.0F, 200, 1.0F, 100, "emerald");
            case QUARTZ -> cookOre(ore, Items.QUARTZ, 0.2F, 200, 0.2F, 100, "quartz");
            case OBSIDIAN -> cookOre(ore, Blocks.OBSIDIAN, 5.0F, 500, 3.0F, 600, "obsidian");
            case XP -> cookOre(ore, ore.host().block(), 10.0F, 200, 5.0F, 400, "xp");
            case URANIUM -> cookOre(ore, ModItems.URANIUM_INGOT.get(), 1.0F, 200, 0.75F, 200, "uranium_ingot");
            case ENDERITE -> cookOre(ore, ModItems.ENDERITE_DUST.get(), 3.0F, 180, 2.0F, 180, "enderite_dust");
        }
    }

    private void cookOre(ModOres.Variant ore, ItemLike result, float smeltingXp, int smeltingTime,
                         float blastingXp, int blastingTime, String group) {
        oreSmelting(output, List.of(ore.get()), RecipeCategory.BUILDING_BLOCKS, result, smeltingXp, smeltingTime, group);
        oreBlasting(output, List.of(ore.get()), RecipeCategory.BUILDING_BLOCKS, result, blastingXp, blastingTime, group);
    }

    @ParametersAreNonnullByDefault
    protected void nineBlockStorageRecipes(RecipeOutput recipeOutput, RecipeCategory unpackedCategory, ItemLike unpacked, RecipeCategory packedCategory, ItemLike packed) {
        nineBlockStorageRecipes(recipeOutput, unpackedCategory, unpacked, packedCategory,
                packed, getSimpleRecipeName(packed), null, getSimpleRecipeName(unpacked), null);
    }

    protected void nineBlockStorageRecipes(RecipeOutput recipeOutput, RecipeCategory unpackedCategory, ItemLike unpacked, RecipeCategory packedCategory, ItemLike packed, String packedName, @Nullable String packedGroup, String unpackedName, @Nullable String unpackedGroup) {
        shapeless(unpackedCategory, unpacked, 9)
                .requires(packed)
                .group(unpackedGroup)
                .unlockedBy(getHasName(packed), has(packed))
                .save(recipeOutput, ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, unpackedName)));
        shaped(packedCategory, packed)
                .define('#', unpacked)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .group(packedGroup)
                .unlockedBy(getHasName(unpacked), has(unpacked))
                .save(recipeOutput, ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, packedName)));
    }

    @ParametersAreNonnullByDefault
    protected void oreSmelting(RecipeOutput recipeOutput, List<ItemLike> ingredients, RecipeCategory category, ItemLike result, float experience, int cookingTime, String group) {
        oreCooking(recipeOutput, SmeltingRecipe::new, ingredients, category,
                result, experience, cookingTime, group, "_from_smelting");
    }

    @ParametersAreNonnullByDefault
    protected void oreBlasting(RecipeOutput recipeOutput, List<ItemLike> ingredients, RecipeCategory category, ItemLike result, float experience, int cookingTime, String group) {
        oreCooking(recipeOutput, BlastingRecipe::new, ingredients, category,
                result, experience, cookingTime, group, "_from_blasting");
    }

    protected <T extends AbstractCookingRecipe> void oreCooking(RecipeOutput pRecipeOutput, AbstractCookingRecipe.Factory<T> pFactory,
                                                                @NotNull List<ItemLike> pIngredients, RecipeCategory pCategory, ItemLike pResult, float pExperience, int pCookingTime, String pGroup, String pRecipeName) {
        CookingBookCategory bookCategory = pResult.asItem() instanceof BlockItem ? CookingBookCategory.BLOCKS : CookingBookCategory.MISC;
        for(ItemLike itemlike : pIngredients) {
            SimpleCookingRecipeBuilder.generic(
                    Ingredient.of(itemlike), pCategory, bookCategory, pResult, pExperience, pCookingTime, pFactory)
                    .group(pGroup)
                    .unlockedBy(getHasName(itemlike), has(itemlike))
                    .save(pRecipeOutput, ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, getItemName(pResult) + pRecipeName + "_" + getItemName(itemlike))));
        }
    }

    protected void steelSmithing(Item ingredientItem, RecipeCategory category, Item resultItem) {
        // Like the uranium upgrade it needs no template
        ResourceKey<Recipe<?>> id = ResourceKey.create(Registries.RECIPE,
                Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, getItemName(resultItem) + "_smithing"));
        SmithingTransformRecipe recipe = new SmithingTransformRecipe(new Recipe.CommonInfo(true), Optional.empty(),
                Ingredient.of(ingredientItem), Optional.of(this.tag(ModTags.Items.STEEL_TOOL_MATERIALS)),
                new ItemStackTemplate(resultItem));
        RecipeUnlockAdvancementBuilder advancement = new RecipeUnlockAdvancementBuilder();
        advancement.unlockedBy(getHasName(ingredientItem), this.has(ingredientItem));
        this.output.accept(id, recipe, advancement.build(this.output, id, category));
    }

    protected void uraniumSmithing(Item ingredientItem, RecipeCategory category, Item resultItem) {
        // The builder of vanilla asks for a template, the recipe itself doesn't
        ResourceKey<Recipe<?>> id = ResourceKey.create(Registries.RECIPE,
                Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, getItemName(resultItem) + "_smithing"));
        SmithingTransformRecipe recipe = new SmithingTransformRecipe(new Recipe.CommonInfo(true), Optional.empty(),
                Ingredient.of(ingredientItem), Optional.of(this.tag(ModTags.Items.URANIUM_TOOL_MATERIALS)),
                new ItemStackTemplate(resultItem));
        RecipeUnlockAdvancementBuilder advancement = new RecipeUnlockAdvancementBuilder();
        advancement.unlockedBy(getHasName(ModItems.URANIUM_INGOT), this.has(ModTags.Items.URANIUM_TOOL_MATERIALS));
        this.output.accept(id, recipe, advancement.build(this.output, id, category));
    }

    protected void moltenSmithing(Item ingredientItem, RecipeCategory category, Item resultItem) {
        SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                        Ingredient.of(ingredientItem),
                        this.tag(ModTags.Items.MOLTEN_TOOL_MATERIALS),
                        category,
                        resultItem
                )
                .unlocks(getHasName(ModItems.MOLTEN_INGOT), this.has(ModTags.Items.MOLTEN_TOOL_MATERIALS))
                .save(this.output, getItemName(resultItem) + "_smithing");
    }

    protected void enderiteSmithing(Item ingredientItem, RecipeCategory category, Item resultItem) {
        SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(ModItems.ENDERITE_UPGRADE_SMITHING_TEMPLATE),
                        Ingredient.of(ingredientItem),
                        this.tag(ModTags.Items.ENDERITE_TOOL_MATERIALS),
                        category,
                        resultItem
                )
                .unlocks(getHasName(ModItems.ENDERITE_INGOT), this.has(ModTags.Items.ENDERITE_TOOL_MATERIALS))
                .save(this.output, getItemName(resultItem) + "_smithing");
    }

    protected void toolSetRecipes(RecipeOutput recipeOutput, TagKey<Item> material,
                                  ItemLike axe, ItemLike hoe, ItemLike pickaxe, ItemLike shovel, ItemLike hammer, ItemLike sword) {
        axeBuilder(axe, material).save(recipeOutput);
        hoeBuilder(hoe, material).save(recipeOutput);
        pickaxeBuilder(pickaxe, material).save(recipeOutput);
        shovelBuilder(shovel, material).save(recipeOutput);
        hammerBuilder(hammer, material).save(recipeOutput);
        swordBuilder(sword, material).save(recipeOutput);
    }

    protected void armorSetRecipes(RecipeOutput recipeOutput, TagKey<Item> material,
                                   ItemLike helmet, ItemLike chestplate, ItemLike leggings, ItemLike boots) {
        helmetBuilder(helmet, material).save(recipeOutput);
        chestplateBuilder(chestplate, material).save(recipeOutput);
        leggingsBuilder(leggings, material).save(recipeOutput);
        bootsBuilder(boots, material).save(recipeOutput);
    }

    /* Vanilla's shape for leather horse armor */
    protected RecipeBuilder horseArmorBuilder(ItemLike armor, TagKey<Item> material) {
        return shaped(RecipeCategory.COMBAT, armor)
                .define('#', material)
                .pattern("# #")
                .pattern("###")
                .pattern("# #")
                .unlockedBy(getHasName(material), has(material));
    }

    /* Around a bottle of Dragon's Breath, which the grown dragon pet gives. It still needs its criterion */
    protected RecipeBuilder dragonArmorBuilder(ItemLike armor, Ingredient material) {
        return shaped(RecipeCategory.COMBAT, armor)
                .define('#', material)
                .define('B', Items.DRAGON_BREATH)
                .pattern("# #")
                .pattern("#B#")
                .pattern(" # ");
    }

    /* Vanilla can't craft nautilus armor, so this is our own shape */
    protected RecipeBuilder nautilusArmorBuilder(ItemLike armor, TagKey<Item> material) {
        return shaped(RecipeCategory.COMBAT, armor)
                .define('#', material)
                .define('S', Items.NAUTILUS_SHELL)
                .pattern("###")
                .pattern("#S#")
                .unlockedBy(getHasName(material), has(material));
    }

    protected RecipeBuilder spearBuilder(ItemLike spear, TagKey<Item> material) {
        return shaped(RecipeCategory.COMBAT, spear)
                .define('#', material)
                .define('S', Items.STICK)
                .pattern("  #")
                .pattern(" S ")
                .pattern("S  ")
                .unlockedBy(getHasName(material), has(material));
    }

    protected RecipeBuilder axeBuilder(ItemLike axe, TagKey<Item> material) {
        return shaped(RecipeCategory.TOOLS, axe)
                .define('#', material)
                .define('S', Items.STICK)
                .pattern("##")
                .pattern("#S")
                .pattern(" S")
                .unlockedBy(getHasName(material), has(material));
    }

    protected RecipeBuilder hoeBuilder(ItemLike hoe, TagKey<Item> material) {
        return shaped(RecipeCategory.TOOLS, hoe)
                .define('#', material)
                .define('S', Items.STICK)
                .pattern("##")
                .pattern(" S")
                .pattern(" S")
                .unlockedBy(getHasName(material), has(material));
    }

    protected RecipeBuilder pickaxeBuilder(ItemLike pickaxe, TagKey<Item> material) {
        return shaped(RecipeCategory.TOOLS, pickaxe)
                .define('#', material)
                .define('S', Items.STICK)
                .pattern("###")
                .pattern(" S ")
                .pattern(" S ")
                .unlockedBy(getHasName(material), has(material));
    }

    protected RecipeBuilder shovelBuilder(ItemLike shovel, TagKey<Item> material) {
        return shaped(RecipeCategory.TOOLS, shovel)
                .define('#', material)
                .define('S', Items.STICK)
                .pattern("#")
                .pattern("S")
                .pattern("S")
                .unlockedBy(getHasName(material), has(material));
    }

    protected RecipeBuilder hammerBuilder(ItemLike hammer, TagKey<Item> material) {
        return shaped(RecipeCategory.TOOLS, hammer)
                .define('#', material)
                .define('S', Items.STICK)
                .pattern("###")
                .pattern("###")
                .pattern(" S ")
                .unlockedBy(getHasName(material), has(material));
    }

    protected RecipeBuilder swordBuilder(ItemLike sword, TagKey<Item> material) {
        return shaped(RecipeCategory.COMBAT, sword)
                .define('#', material)
                .define('S', Items.STICK)
                .pattern("#")
                .pattern("#")
                .pattern("S")
                .unlockedBy(getHasName(material), has(material));
    }

    protected RecipeBuilder helmetBuilder(ItemLike helmet, TagKey<Item> material) {
        return shaped(RecipeCategory.COMBAT, helmet)
                .define('#', material)
                .pattern("###")
                .pattern("# #")
                .unlockedBy(getHasName(material), has(material));
    }

    protected RecipeBuilder chestplateBuilder(ItemLike chestplate, TagKey<Item> material) {
        return shaped(RecipeCategory.COMBAT, chestplate)
                .define('#', material)
                .pattern("# #")
                .pattern("###")
                .pattern("###")
                .unlockedBy(getHasName(material), has(material));
    }

    protected RecipeBuilder leggingsBuilder(ItemLike leggings, TagKey<Item> material) {
        return shaped(RecipeCategory.COMBAT, leggings)
                .define('#', material)
                .pattern("###")
                .pattern("# #")
                .pattern("# #")
                .unlockedBy(getHasName(material), has(material));
    }

    protected RecipeBuilder bootsBuilder(ItemLike boots, TagKey<Item> material) {
        return shaped(RecipeCategory.COMBAT, boots)
                .define('#', material)
                .pattern("# #")
                .pattern("# #")
                .unlockedBy(getHasName(material), has(material));
    }

    protected static String getHasMaterials(ItemLike item) {
        return getHasName(item) + "_materials";
    }
    
    protected static String getHasName(TagKey<?> tagKey) {
        return "has_" + tagKey.location().getPath();
    }

    /* Crafted alone, a filled Ender Bucket is empty again without pouring anything */
    private void emptyingRecipe(Item filled, String fluid) {
        shapeless(RecipeCategory.TOOLS, ModItems.ENDER_BUCKET.get())
                .requires(filled)
                .unlockedBy(getHasMaterials(filled), has(filled))
                .save(output, ResourceKey.create(Registries.RECIPE,
                        Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "ender_bucket_from_" + fluid)));
    }

    private void brewingRecipes() {
        Item uranium = ModItems.URANIUM_INGOT.get();
        for (Item bottle : List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION)) {
            brew(bottle, Potions.AWKWARD, uranium, ModPotions.RADIATION);
            brew(bottle, ModPotions.RADIATION, Items.REDSTONE, ModPotions.LONG_RADIATION);
            brew(bottle, ModPotions.RADIATION, Items.GLOWSTONE_DUST, ModPotions.STRONG_RADIATION);
        }
        // Vanilla only has the recipes to turn its own potions into splash and lingering ones
        for (Holder<Potion> potion : ModPotions.all()) {
            save(BrewingRecipeBuilder.brewingContainerTransform(Items.POTION, potion, Items.GUNPOWDER, Items.SPLASH_POTION),
                    Items.POTION, potion, Items.GUNPOWDER);
            save(BrewingRecipeBuilder.brewingContainerTransform(Items.SPLASH_POTION, potion, Items.DRAGON_BREATH,
                    Items.LINGERING_POTION), Items.SPLASH_POTION, potion, Items.DRAGON_BREATH);
        }
    }

    private void brew(Item bottle, Holder<Potion> input, Item reagent, Holder<Potion> result) {
        save(BrewingRecipeBuilder.brewingMix(bottle, input, reagent, result), bottle, input, reagent);
    }

    /* Named like vanilla's, but in the mod's namespace and not in that of the bottle */
    private void save(BrewingRecipeBuilder recipe, Item bottle, Holder<Potion> input, Item reagent) {
        String name = "brewing/" + getItemName(bottle) + "_" + input.unwrapKey().orElseThrow().identifier().getPath()
                + "_" + getItemName(reagent);
        recipe.save(output, ResourceKey.create(Registries.RECIPE,
                Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, name)));
    }
}
