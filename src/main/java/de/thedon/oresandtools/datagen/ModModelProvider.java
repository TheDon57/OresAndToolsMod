package de.thedon.oresandtools.datagen;

import de.thedon.oresandtools.item.ModDataComponents;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.block.ModBlocks;
import net.minecraft.client.data.models.model.TexturedModel;
import de.thedon.oresandtools.block.ModOres;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import de.thedon.oresandtools.item.ModItems;
import de.thedon.oresandtools.render.ObsidianShieldSpecialRenderer;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;
import de.thedon.oresandtools.item.equipment.ModTrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.neoforged.neoforge.client.model.item.TrimmedArmorModel;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.stream.Stream;
import net.minecraft.client.data.models.model.ModelTemplate;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.resources.model.sprite.Material;
import java.util.Optional;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class ModModelProvider extends ModelProvider {
    // Each armor set shows the trim of its own material in a darker shade
    private static final TrimmedArmorModel.PaletteTransform STEEL_TRIM = darkerTrim(ModTrimMaterials.paletteId("steel"), "steel");
    private static final TrimmedArmorModel.PaletteTransform EMERALD_TRIM = darkerTrim(TrimMaterials.Palette.EMERALD.id(), "emerald");
    private static final TrimmedArmorModel.PaletteTransform URANIUM_TRIM = darkerTrim(ModTrimMaterials.paletteId("uranium"), "uranium");
    private static final TrimmedArmorModel.PaletteTransform MOLTEN_TRIM = darkerTrim(ModTrimMaterials.paletteId("molten"), "molten");
    private static final TrimmedArmorModel.PaletteTransform HARDENED_DIAMOND_TRIM = darkerTrim(ModTrimMaterials.paletteId("hardened_diamond"), "hardened_diamond");
    private static final TrimmedArmorModel.PaletteTransform OBSIDIAN_TRIM = darkerTrim(ModTrimMaterials.paletteId("obsidian"), "obsidian");
    private static final TrimmedArmorModel.PaletteTransform ENDERITE_TRIM = darkerTrim(ModTrimMaterials.paletteId("enderite"), "enderite");

    // The shape of vanilla's enchanting table, standing on enderite
    private static void createEnchantingTable(BlockModelGenerators blockModels, Block block) {
        TextureMapping textures = new TextureMapping()
                .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(ModBlocks.ENDERITE_BLOCK.get()))
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(block, "_top"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block, "_side"));
        Identifier model = vanillaChild("enchanting_table", TextureSlot.BOTTOM, TextureSlot.TOP, TextureSlot.SIDE)
                .create(block, textures, blockModels.modelOutput);
        blockModels.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block,
                BlockModelGenerators.plainVariant(model)));
    }

    // Vanilla's Dragon Egg, with more cracks the further it is
    private static void createHatchingDragonEgg(BlockModelGenerators blockModels, Block block) {
        Function<Integer, MultiVariant> cracks = hatch -> {
            Material texture = hatch == 0 ? TextureMapping.getBlockTexture(Blocks.DRAGON_EGG)
                    : TextureMapping.getBlockTexture(block, "_" + hatch);
            TextureMapping textures = new TextureMapping().put(TextureSlot.ALL, texture).put(TextureSlot.PARTICLE, texture);
            return BlockModelGenerators.plainVariant(vanillaChild("dragon_egg", TextureSlot.ALL, TextureSlot.PARTICLE)
                    .createWithSuffix(block, "_" + hatch, textures, blockModels.modelOutput));
        };
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
                .with(PropertyDispatch.initial(BlockStateProperties.HATCH).generate(cracks)));
    }

    // Like vanilla's bookshelf, with purpur on top and bottom
    private static void createEnderBookshelf(BlockModelGenerators blockModels, Block block) {
        TextureMapping textures = TextureMapping.column(TextureMapping.getBlockTexture(block),
                TextureMapping.getBlockTexture(Blocks.PURPUR_BLOCK));
        blockModels.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block,
                BlockModelGenerators.plainVariant(ModelTemplates.CUBE_COLUMN.create(block, textures, blockModels.modelOutput))));
    }

    // Vanilla's generator only knows its own chiseled bookshelf, this is the same with the block's textures
    private static void createChiseledBookshelf(BlockModelGenerators blockModels, Block block) {
        TextureMapping textures = new TextureMapping()
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(block, "_top"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block, "_side"))
                .put(TextureSlot.FRONT, TextureMapping.getBlockTexture(block, "_empty"));
        Identifier body = vanillaChild("chiseled_bookshelf", TextureSlot.TOP, TextureSlot.SIDE)
                .create(block, textures, blockModels.modelOutput);
        Identifier inventory = vanillaChild("chiseled_bookshelf_inventory", TextureSlot.TOP, TextureSlot.SIDE, TextureSlot.FRONT)
                .createWithSuffix(block, "_inventory", textures, blockModels.modelOutput);

        List<ModelTemplate> templates = List.of(
                ModelTemplates.CHISELED_BOOKSHELF_SLOT_TOP_LEFT, ModelTemplates.CHISELED_BOOKSHELF_SLOT_TOP_MID,
                ModelTemplates.CHISELED_BOOKSHELF_SLOT_TOP_RIGHT, ModelTemplates.CHISELED_BOOKSHELF_SLOT_BOTTOM_LEFT,
                ModelTemplates.CHISELED_BOOKSHELF_SLOT_BOTTOM_MID, ModelTemplates.CHISELED_BOOKSHELF_SLOT_BOTTOM_RIGHT);
        // Per slot the model for an empty one and for an occupied one
        List<List<MultiVariant>> slots = templates.stream()
                .map(template -> Stream.of("_empty", "_occupied")
                        .map(suffix -> BlockModelGenerators.plainVariant(template.createWithSuffix(block, suffix,
                                new TextureMapping().put(TextureSlot.TEXTURE, TextureMapping.getBlockTexture(block, suffix)),
                                blockModels.modelOutput)))
                        .toList())
                .toList();

        MultiPartGenerator generator = MultiPartGenerator.multiPart(block);
        BlockModelGenerators.forEachHorizontalDirection((direction, rotation) -> {
            generator.with(BlockModelGenerators.condition().term(BlockStateProperties.HORIZONTAL_FACING, direction),
                    BlockModelGenerators.plainVariant(body).with(rotation).with(BlockModelGenerators.UV_LOCK));
            for (int slot = 0; slot < slots.size(); slot++) {
                for (boolean occupied : new boolean[]{false, true}) {
                    generator.with(BlockModelGenerators.condition()
                                    .term(BlockStateProperties.HORIZONTAL_FACING, direction)
                                    .term(ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES.get(slot), occupied),
                            slots.get(slot).get(occupied ? 1 : 0).with(rotation));
                }
            }
        });
        blockModels.blockStateOutput.accept(generator);
        blockModels.registerSimpleItemModel(block, inventory);
    }

    private static ModelTemplate vanillaChild(String parent, TextureSlot... slots) {
        return new ModelTemplate(Optional.of(Identifier.withDefaultNamespace("block/" + parent)), Optional.empty(), slots);
    }

    private static TrimmedArmorModel.PaletteTransform darkerTrim(Identifier palette, String name) {
        return new TrimmedArmorModel.PaletteTransform(palette, ModTrimMaterials.paletteId(name + "_darker"));
    }

    public ModModelProvider(PackOutput output) {
        super(output, OresAndToolsMod.MOD_ID);
    }

    @Override
    @ParametersAreNonnullByDefault
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        /* BLOCKS */
        blockModels.createTrivialCube(ModBlocks.HARDENED_DIAMOND_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.STEEL_BLOCK.get());
        createAnvil(blockModels, ModBlocks.STEEL_ANVIL.get(), ModBlocks.STEEL_ANVIL.get());
        createAnvil(blockModels, ModBlocks.CHIPPED_STEEL_ANVIL.get(), ModBlocks.STEEL_ANVIL.get());
        createAnvil(blockModels, ModBlocks.DAMAGED_STEEL_ANVIL.get(), ModBlocks.STEEL_ANVIL.get());
        createAnvil(blockModels, ModBlocks.ENDERITE_ANVIL.get(), ModBlocks.ENDERITE_ANVIL.get());
        blockModels.createTrivialCube(ModBlocks.URANIUM_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.RAW_URANIUM_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.ENDERITE_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.MOLTEN_BLOCK.get());
        blockModels.createTrivialBlock(ModBlocks.NUKE.get(), TexturedModel.CUBE_BOTTOM_TOP);
        createEnderBookshelf(blockModels, ModBlocks.ENDER_BOOKSHELF.get());
        createHatchingDragonEgg(blockModels, ModBlocks.HATCHING_DRAGON_EGG.get());
        createChiseledBookshelf(blockModels, ModBlocks.CHISELED_ENDER_BOOKSHELF.get());
        createEnchantingTable(blockModels, ModBlocks.ADVANCED_ENCHANTING_TABLE.get());

        /* ORES */
        blockModels.createTrivialCube(ModBlocks.ENDERITE_ORE.get());
        blockModels.createTrivialCube(ModBlocks.DEEPSLATE_ENDERITE_ORE.get());
        blockModels.createTrivialCube(ModBlocks.ENDSTONE_ENDERITE_ORE.get());
        blockModels.createTrivialCube(ModBlocks.OBSIDIAN_ORE.get());
        blockModels.createTrivialCube(ModBlocks.DEEPSLATE_OBSIDIAN_ORE.get());
        blockModels.createTrivialCube(ModBlocks.XP_ORE.get());
        blockModels.createTrivialCube(ModBlocks.DEEPSLATE_XP_ORE.get());
        blockModels.createTrivialCube(ModBlocks.URANIUM_ORE.get());
        blockModels.createTrivialCube(ModBlocks.DEEPSLATE_URANIUM_ORE.get());
        blockModels.createTrivialCube(ModBlocks.QUARTZ_ORE.get());
        blockModels.createTrivialCube(ModBlocks.DEEPSLATE_QUARTZ_ORE.get());

        for (ModOres.Variant ore : ModOres.variants()) {
            if (ore.host().isColumn()) {
                createColumn(blockModels, ore.get());
            } else {
                blockModels.createTrivialCube(ore.get());
            }
        }

        /* CHESTS */
        blockModels.createChest(ModBlocks.ENDERITE_CHEST.get(), ModBlocks.ENDERITE_CHEST.get(), Identifier.withDefaultNamespace("enderite"), false);


        /* ITEMS */
        itemModels.generateFlatItem(ModItems.STEEL_CHUNK.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.STEEL_INGOT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.RAW_URANIUM.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.URANIUM_INGOT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.URANIUM_NUGGET.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.DIAMOND_SHARD.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.EMERALD_SHARD.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.IMPROVISED_REACTOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.HARDENED_DIAMOND.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.HEATING_INGOT_1.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.HEATING_INGOT_2.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.HEATING_INGOT_3.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.MOLTEN_INGOT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.OBSIDIAN_SHARD.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.TOME.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ENDER_TOME.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ENDER_BUCKET.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ENDER_WATER_BUCKET.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ENDER_LAVA_BUCKET.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.OBSIDIAN_ARROW.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.DIAMOND_ARROW.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.EMERALD_ARROW.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ENDERITE_DUST.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ENDERITE_INGOT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ENDERITE_UPGRADE_SMITHING_TEMPLATE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ENDERITE_CHEST_UPGRADE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ENDERITE_LEATHER.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.DRAGON_WINGS.get(), ModelTemplates.FLAT_ITEM);
        // With another icon once it is too worn to glide, like vanilla's
        itemModels.generateElytra(ModItems.ENDERITE_ELYTRA.get());
        itemModels.generateFlatItem(ModItems.DRAGONS_APPLE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.DRAGON_PET_SPAWN_EGG.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.DRAGON_PET_HATCHLING_SPAWN_EGG.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.SHULKER_BACKPACK.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateBooleanDispatch(ModItems.MAGNET.get(), ItemModelUtils.hasComponent(ModDataComponents.MAGNET_OFF.get()),
                ItemModelUtils.plainModel(itemModels.createFlatItemModel(ModItems.MAGNET.get(), "_off", ModelTemplates.FLAT_ITEM)),
                ItemModelUtils.plainModel(itemModels.createFlatItemModel(ModItems.MAGNET.get(), ModelTemplates.FLAT_ITEM)));

        /* TOOLS */
        itemModels.generateFlatItem(ModItems.WOODEN_HAMMER.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.COPPER_HAMMER.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.STONE_HAMMER.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.GOLDEN_HAMMER.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.IRON_HAMMER.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.DIAMOND_HAMMER.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.NETHERITE_HAMMER.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.STEEL_SHOVEL.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.STEEL_PICKAXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.STEEL_AXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.STEEL_HOE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.STEEL_HAMMER.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.STEEL_SWORD.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.EMERALD_SHOVEL.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.EMERALD_PICKAXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.EMERALD_AXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.EMERALD_HOE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.EMERALD_HAMMER.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.EMERALD_SWORD.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.MOLTEN_SHOVEL.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.MOLTEN_PICKAXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.MOLTEN_AXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.MOLTEN_HOE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.MOLTEN_HAMMER.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.MOLTEN_SWORD.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.HARDENED_DIAMOND_SHOVEL.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.HARDENED_DIAMOND_PICKAXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.HARDENED_DIAMOND_AXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.HARDENED_DIAMOND_HOE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.HARDENED_DIAMOND_HAMMER.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.HARDENED_DIAMOND_SWORD.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.OBSIDIAN_SHOVEL.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.OBSIDIAN_PICKAXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.OBSIDIAN_AXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.OBSIDIAN_HOE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.OBSIDIAN_HAMMER.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.OBSIDIAN_SWORD.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.ENDERITE_SHOVEL.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.ENDERITE_PICKAXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.ENDERITE_AXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.ENDERITE_HOE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.ENDERITE_HAMMER.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.ENDERITE_SWORD.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.URANIUM_SHOVEL.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.URANIUM_PICKAXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.URANIUM_AXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.URANIUM_HOE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.URANIUM_HAMMER.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.URANIUM_SWORD.get(), ModelTemplates.FLAT_HANDHELD_ITEM);

        /* SPEARS */
        itemModels.generateSpear(ModItems.STEEL_SPEAR.get());
        itemModels.generateSpear(ModItems.EMERALD_SPEAR.get());
        itemModels.generateSpear(ModItems.URANIUM_SPEAR.get());
        itemModels.generateSpear(ModItems.MOLTEN_SPEAR.get());
        itemModels.generateSpear(ModItems.HARDENED_DIAMOND_SPEAR.get());
        itemModels.generateSpear(ModItems.OBSIDIAN_SPEAR.get());
        itemModels.generateSpear(ModItems.ENDERITE_SPEAR.get());

        /* ANIMAL ARMOR */
        itemModels.generateTwoLayerDyedItem(ModItems.STEEL_WOLF_ARMOR.get());
        itemModels.generateFlatItem(ModItems.STEEL_HORSE_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.EMERALD_HORSE_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.URANIUM_HORSE_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.MOLTEN_HORSE_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.HARDENED_DIAMOND_HORSE_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.OBSIDIAN_HORSE_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ENDERITE_HORSE_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.STEEL_DRAGON_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.EMERALD_DRAGON_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.URANIUM_DRAGON_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.DIAMOND_DRAGON_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.MOLTEN_DRAGON_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.HARDENED_DIAMOND_DRAGON_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.OBSIDIAN_DRAGON_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.NETHERITE_DRAGON_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ENDERITE_DRAGON_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.STEEL_NAUTILUS_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.EMERALD_NAUTILUS_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.URANIUM_NAUTILUS_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.MOLTEN_NAUTILUS_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.HARDENED_DIAMOND_NAUTILUS_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.OBSIDIAN_NAUTILUS_ARMOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ENDERITE_NAUTILUS_ARMOR.get(), ModelTemplates.FLAT_ITEM);

        /* ARMOR */
        generateTrimmableArmor(itemModels, ModItems.STEEL_HELMET.get(), ItemModelGenerators.TRIM_PREFIX_HELMET, STEEL_TRIM);
        generateTrimmableArmor(itemModels, ModItems.STEEL_CHESTPLATE.get(), ItemModelGenerators.TRIM_PREFIX_CHESTPLATE, STEEL_TRIM);
        generateTrimmableArmor(itemModels, ModItems.STEEL_LEGGINGS.get(), ItemModelGenerators.TRIM_PREFIX_LEGGINGS, STEEL_TRIM);
        generateTrimmableArmor(itemModels, ModItems.STEEL_BOOTS.get(), ItemModelGenerators.TRIM_PREFIX_BOOTS, STEEL_TRIM);
        generateTrimmableArmor(itemModels, ModItems.EMERALD_HELMET.get(), ItemModelGenerators.TRIM_PREFIX_HELMET, EMERALD_TRIM);
        generateTrimmableArmor(itemModels, ModItems.EMERALD_CHESTPLATE.get(), ItemModelGenerators.TRIM_PREFIX_CHESTPLATE, EMERALD_TRIM);
        generateTrimmableArmor(itemModels, ModItems.EMERALD_LEGGINGS.get(), ItemModelGenerators.TRIM_PREFIX_LEGGINGS, EMERALD_TRIM);
        generateTrimmableArmor(itemModels, ModItems.EMERALD_BOOTS.get(), ItemModelGenerators.TRIM_PREFIX_BOOTS, EMERALD_TRIM);
        generateTrimmableArmor(itemModels, ModItems.MOLTEN_HELMET.get(), ItemModelGenerators.TRIM_PREFIX_HELMET, MOLTEN_TRIM);
        generateTrimmableArmor(itemModels, ModItems.MOLTEN_CHESTPLATE.get(), ItemModelGenerators.TRIM_PREFIX_CHESTPLATE, MOLTEN_TRIM);
        generateTrimmableArmor(itemModels, ModItems.MOLTEN_LEGGINGS.get(), ItemModelGenerators.TRIM_PREFIX_LEGGINGS, MOLTEN_TRIM);
        generateTrimmableArmor(itemModels, ModItems.MOLTEN_BOOTS.get(), ItemModelGenerators.TRIM_PREFIX_BOOTS, MOLTEN_TRIM);
        generateTrimmableArmor(itemModels, ModItems.HARDENED_DIAMOND_HELMET.get(), ItemModelGenerators.TRIM_PREFIX_HELMET, HARDENED_DIAMOND_TRIM);
        generateTrimmableArmor(itemModels, ModItems.HARDENED_DIAMOND_CHESTPLATE.get(), ItemModelGenerators.TRIM_PREFIX_CHESTPLATE, HARDENED_DIAMOND_TRIM);
        generateTrimmableArmor(itemModels, ModItems.HARDENED_DIAMOND_LEGGINGS.get(), ItemModelGenerators.TRIM_PREFIX_LEGGINGS, HARDENED_DIAMOND_TRIM);
        generateTrimmableArmor(itemModels, ModItems.HARDENED_DIAMOND_BOOTS.get(), ItemModelGenerators.TRIM_PREFIX_BOOTS, HARDENED_DIAMOND_TRIM);
        generateTrimmableArmor(itemModels, ModItems.OBSIDIAN_HELMET.get(), ItemModelGenerators.TRIM_PREFIX_HELMET, OBSIDIAN_TRIM);
        generateTrimmableArmor(itemModels, ModItems.OBSIDIAN_CHESTPLATE.get(), ItemModelGenerators.TRIM_PREFIX_CHESTPLATE, OBSIDIAN_TRIM);
        generateTrimmableArmor(itemModels, ModItems.OBSIDIAN_LEGGINGS.get(), ItemModelGenerators.TRIM_PREFIX_LEGGINGS, OBSIDIAN_TRIM);
        generateTrimmableArmor(itemModels, ModItems.OBSIDIAN_BOOTS.get(), ItemModelGenerators.TRIM_PREFIX_BOOTS, OBSIDIAN_TRIM);
        generateTrimmableArmor(itemModels, ModItems.ENDERITE_HELMET.get(), ItemModelGenerators.TRIM_PREFIX_HELMET, ENDERITE_TRIM);
        generateTrimmableArmor(itemModels, ModItems.ENDERITE_CHESTPLATE.get(), ItemModelGenerators.TRIM_PREFIX_CHESTPLATE, ENDERITE_TRIM);
        generateTrimmableArmor(itemModels, ModItems.ENDERITE_LEGGINGS.get(), ItemModelGenerators.TRIM_PREFIX_LEGGINGS, ENDERITE_TRIM);
        generateTrimmableArmor(itemModels, ModItems.ENDERITE_BOOTS.get(), ItemModelGenerators.TRIM_PREFIX_BOOTS, ENDERITE_TRIM);
        generateTrimmableArmor(itemModels, ModItems.URANIUM_HELMET.get(), ItemModelGenerators.TRIM_PREFIX_HELMET, URANIUM_TRIM);
        generateTrimmableArmor(itemModels, ModItems.URANIUM_CHESTPLATE.get(), ItemModelGenerators.TRIM_PREFIX_CHESTPLATE, URANIUM_TRIM);
        generateTrimmableArmor(itemModels, ModItems.URANIUM_LEGGINGS.get(), ItemModelGenerators.TRIM_PREFIX_LEGGINGS, URANIUM_TRIM);
        generateTrimmableArmor(itemModels, ModItems.URANIUM_BOOTS.get(), ItemModelGenerators.TRIM_PREFIX_BOOTS, URANIUM_TRIM);

        /* BOWS */
        itemModels.createFlatItemModel(ModItems.ENDERITE_BOW.get(), ModelTemplates.BOW);
        itemModels.generateBow(ModItems.ENDERITE_BOW.get());

        /* SHIELDS */
        generateShield(itemModels, ModItems.OBSIDIAN_SHIELD.get());
    }

    private void createColumn(BlockModelGenerators blockModels, Block block) {
        TextureMapping textures = new TextureMapping()
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block))
                .put(TextureSlot.END, TextureMapping.getBlockTexture(block, "_top"));
        Identifier model = ModelTemplates.CUBE_COLUMN.create(block, textures, blockModels.modelOutput);
        blockModels.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(model)));
    }

    @Override
    protected @NotNull Stream<? extends Holder<Block>> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream();
    }

    @Override
    protected @NotNull Stream<? extends Holder<Item>> getKnownItems() {
        return ModItems.ITEMS.getEntries().stream();
    }

    private void generateTrimmableArmor(ItemModelGenerators itemModels, Item armor, Identifier slotTrimPrefix,
                                        TrimmedArmorModel.PaletteTransform ownMaterial) {
        // The base model, which the trim overlay gets added to at runtime
        itemModels.createFlatItemModel(armor, ModelTemplates.FLAT_ITEM);
        itemModels.generateDynamicTrimmableItem(armor, slotTrimPrefix, ownMaterial);
    }

    public void generateShield(ItemModelGenerators itemModels, Item shieldItem) {
        ItemModel.Unbaked itemmodel$unbaked = ItemModelUtils.specialModel(ModelLocationUtils.getModelLocation(shieldItem), new ObsidianShieldSpecialRenderer.Unbaked());
        ItemModel.Unbaked itemmodel$unbaked1 = ItemModelUtils.specialModel(ModelLocationUtils.getModelLocation(shieldItem, "_blocking"), new ObsidianShieldSpecialRenderer.Unbaked());
        itemModels.itemModelOutput.accept(shieldItem, ItemModelUtils.conditional(ShieldSpecialRenderer.DEFAULT_TRANSFORMATION,
                ItemModelUtils.isUsingItem(), itemmodel$unbaked1, itemmodel$unbaked));
    }

    /** Vanilla's anvil model, which has one texture for the top of each stage and one for the rest. */
    private static void createAnvil(BlockModelGenerators blockModels, Block anvil, Block body) {
        TextureSlot bodySlot = TextureSlot.create("body");
        ModelTemplate template = ModelTemplates.ANVIL.extend()
                .requiredTextureSlot(TextureSlot.PARTICLE)
                .requiredTextureSlot(bodySlot)
                .build();
        TextureMapping textures = TextureMapping.top(anvil)
                .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(body))
                .put(bodySlot, TextureMapping.getBlockTexture(body));
        blockModels.blockStateOutput.accept(BlockModelGenerators
                .createSimpleBlock(anvil, BlockModelGenerators.plainVariant(template.create(anvil, textures, blockModels.modelOutput)))
                .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING_ALT));
    }
}
