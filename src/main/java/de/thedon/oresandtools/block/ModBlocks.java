package de.thedon.oresandtools.block;

import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.block.custom.EnderiteChestBlock;
import de.thedon.oresandtools.block.custom.MoltenBlock;
import de.thedon.oresandtools.block.custom.NukeBlock;
import de.thedon.oresandtools.block.custom.HatchingDragonEggBlock;
import de.thedon.oresandtools.block.custom.UraniumBlock;
import de.thedon.oresandtools.block.custom.XpOreBlock;
import de.thedon.oresandtools.block.entity.ModBlockEntities;
import de.thedon.oresandtools.item.ModItems;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import de.thedon.oresandtools.block.custom.EnderiteAnvilBlock;
import de.thedon.oresandtools.block.custom.ModAnvilBlock;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import de.thedon.oresandtools.block.custom.AdvancedEnchantingTableBlock;
import de.thedon.oresandtools.item.custom.AdvancedEnchantingTableItem;
import net.minecraft.world.item.Rarity;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(OresAndToolsMod.MOD_ID);

    /* NORMAL BLOCKS */
    public static final DeferredBlock<Block> HARDENED_DIAMOND_BLOCK = registerBlock("hardened_diamond_block", properties -> new Block(properties.strength(25f).requiresCorrectToolForDrops().mapColor(MapColor.DIAMOND).sound(SoundType.METAL)));
    public static final DeferredBlock<Block> STEEL_BLOCK = registerBlock("steel_block", properties -> new Block(properties.strength(8f, 10f).requiresCorrectToolForDrops().mapColor(MapColor.METAL).sound(SoundType.METAL)));
    public static final DeferredBlock<Block> URANIUM_BLOCK = registerBlock("uranium_block", properties -> new UraniumBlock(properties.strength(5f, 6f).requiresCorrectToolForDrops().mapColor(MapColor.COLOR_LIGHT_GREEN).sound(SoundType.METAL)));
    public static final DeferredBlock<Block> RAW_URANIUM_BLOCK = registerBlock("raw_uranium_block", properties -> new Block(properties.strength(5f, 6f).requiresCorrectToolForDrops().mapColor(MapColor.COLOR_LIGHT_GREEN)));
    public static final DeferredBlock<Block> ENDERITE_BLOCK = registerBlock("enderite_block", properties -> new Block(properties.strength(80f, 1200f).requiresCorrectToolForDrops().mapColor(MapColor.COLOR_PURPLE).sound(SoundType.NETHERITE_BLOCK)));
    // Goes by redstone alone, so no explosion may destroy it, and it breaks like TNT
    public static final DeferredBlock<Block> NUKE = registerBlock("nuke", properties -> new NukeBlock(properties.instabreak().explosionResistance(1200f).mapColor(MapColor.COLOR_GREEN).sound(SoundType.METAL)));
    // Glows like the ingots it is made of, and is as tough and fireproof as netherite
    public static final DeferredBlock<Block> MOLTEN_BLOCK = registerFireproofBlock("molten_block", properties -> new MoltenBlock(properties.strength(50f, 1200f).requiresCorrectToolForDrops().mapColor(MapColor.COLOR_ORANGE).sound(SoundType.NETHERITE_BLOCK).lightLevel(state -> 10).emissiveRendering(state -> true).isValidSpawn((state, level, pos, type) -> type.fireImmune())));
    // No item of its own: it is what becomes of a Dragon Egg set on a Block of Molten
    public static final DeferredBlock<Block> HATCHING_DRAGON_EGG = BLOCKS.registerBlock("hatching_dragon_egg", properties -> new HatchingDragonEggBlock(properties.strength(3f, 9f).mapColor(MapColor.COLOR_BLACK).lightLevel(state -> 1).noOcclusion().pushReaction(PushReaction.POPPED)));
    public static final DeferredBlock<Block> ENDERITE_CHEST = registerBlock("enderite_chest", properties -> new EnderiteChestBlock(ModBlockEntities.ENDERITE_CHEST::get, SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, properties.strength(25f, 1200f).requiresCorrectToolForDrops().mapColor(MapColor.COLOR_BLACK).sound(SoundType.METAL)));

    /* BOOKSHELVES */
    // Feeds the Advanced Enchanting Table, and the vanilla one like any bookshelf
    public static final DeferredBlock<Block> ENDER_BOOKSHELF = registerBlock("ender_bookshelf", properties -> new Block(bookshelfProperties(properties)));
    // Vanilla's chiseled bookshelf in purpur. Like that one it only stores books
    public static final DeferredBlock<Block> CHISELED_ENDER_BOOKSHELF = registerBlock("chiseled_ender_bookshelf", properties -> new ChiseledBookShelfBlock(bookshelfProperties(properties)));

    /* ENCHANTING */
    // There is a dragon egg in it, so it drops whatever breaks it, and neither explosions nor lava destroy it
    public static final DeferredBlock<Block> ADVANCED_ENCHANTING_TABLE = registerAdvancedEnchantingTable("advanced_enchanting_table");

    /* ANVILS */
    public static final DeferredBlock<Block> DAMAGED_STEEL_ANVIL = registerBlock("damaged_steel_anvil", properties -> new ModAnvilBlock(0.08f, null, anvilProperties(properties)));
    public static final DeferredBlock<Block> CHIPPED_STEEL_ANVIL = registerBlock("chipped_steel_anvil", properties -> new ModAnvilBlock(0.08f, DAMAGED_STEEL_ANVIL, anvilProperties(properties)));
    public static final DeferredBlock<Block> STEEL_ANVIL = registerBlock("steel_anvil", properties -> new ModAnvilBlock(0.08f, CHIPPED_STEEL_ANVIL, anvilProperties(properties)));
    public static final DeferredBlock<Block> ENDERITE_ANVIL = registerBlock("enderite_anvil", properties -> new EnderiteAnvilBlock(anvilProperties(properties).mapColor(MapColor.COLOR_PURPLE)));

    /* ORES */
    public static final DeferredBlock<Block> ENDERITE_ORE = registerBlock("enderite_ore", properties -> new DropExperienceBlock(UniformInt.of(3, 7), properties.strength(3f, 3f).requiresCorrectToolForDrops().mapColor(MapColor.STONE).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> DEEPSLATE_ENDERITE_ORE = registerBlock("deepslate_enderite_ore", properties -> new DropExperienceBlock(UniformInt.of(3, 7), properties.strength(4.5f, 3f).requiresCorrectToolForDrops().mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE)));
    public static final DeferredBlock<Block> ENDSTONE_ENDERITE_ORE = registerBlock("endstone_enderite_ore", properties -> new DropExperienceBlock(UniformInt.of(3, 7), properties.strength(3.5f, 3f).requiresCorrectToolForDrops().mapColor(MapColor.SAND).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> OBSIDIAN_ORE = registerBlock("obsidian_ore", properties -> new DropExperienceBlock(UniformInt.of(3, 7), properties.strength(5f, 3f).requiresCorrectToolForDrops().mapColor(MapColor.STONE).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> DEEPSLATE_OBSIDIAN_ORE = registerBlock("deepslate_obsidian_ore", properties -> new DropExperienceBlock(UniformInt.of(3, 7), properties.strength(6.5f, 3f).requiresCorrectToolForDrops().mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE)));
    public static final DeferredBlock<Block> XP_ORE = registerBlock("xp_ore", properties -> new XpOreBlock(UniformInt.of(12, 20), properties.strength(3f, 3f).requiresCorrectToolForDrops().lightLevel(getLightValueLit(8)).mapColor(MapColor.STONE).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> DEEPSLATE_XP_ORE = registerBlock("deepslate_xp_ore", properties -> new XpOreBlock(UniformInt.of(12, 20), properties.strength(4.5f, 3f).requiresCorrectToolForDrops().lightLevel(getLightValueLit(8)).mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE)));
    public static final DeferredBlock<Block> URANIUM_ORE = registerBlock("uranium_ore", properties -> new Block(properties.strength(3f, 3f).requiresCorrectToolForDrops().mapColor(MapColor.STONE).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> DEEPSLATE_URANIUM_ORE = registerBlock("deepslate_uranium_ore", properties -> new Block(properties.strength(4.5f, 3f).requiresCorrectToolForDrops().mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE)));
    public static final DeferredBlock<Block> QUARTZ_ORE = registerBlock("quartz_ore", properties -> new DropExperienceBlock(UniformInt.of(2, 5), properties.strength(3f, 3f).requiresCorrectToolForDrops().mapColor(MapColor.STONE).sound(SoundType.STONE)));
    public static final DeferredBlock<Block> DEEPSLATE_QUARTZ_ORE = registerBlock("deepslate_quartz_ore", properties -> new DropExperienceBlock(UniformInt.of(2, 5), properties.strength(4.5f, 3f).requiresCorrectToolForDrops().mapColor(MapColor.DEEPSLATE).sound(SoundType.DEEPSLATE)));


    /** Like vanilla's bookshelf, but of purpur: a stone, which doesn't burn. It needs no tool to drop its books. */
    private static BlockBehaviour.Properties bookshelfProperties(BlockBehaviour.Properties properties) {
        return properties.strength(1.5f, 6f).mapColor(MapColor.COLOR_MAGENTA).instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.STONE);
    }

    /** Like vanilla's anvil. */
    private static BlockBehaviour.Properties anvilProperties(BlockBehaviour.Properties properties) {
        return properties.strength(5f, 1200f).requiresCorrectToolForDrops().mapColor(MapColor.METAL).sound(SoundType.ANVIL)
                .pushReaction(PushReaction.IMMOVEABLE);
    }

    @SuppressWarnings("SameParameterValue")
    private static ToIntFunction<BlockState> getLightValueLit(int lightValue) {
        return (state) -> state.getValue(BlockStateProperties.LIT) ? lightValue : 0;
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> function) {
        DeferredBlock<T> toReturn = BLOCKS.registerBlock(name, function);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static DeferredBlock<Block> registerAdvancedEnchantingTable(String name) {
        DeferredBlock<Block> block = BLOCKS.registerBlock(name, properties -> new AdvancedEnchantingTableBlock(properties
                .strength(5f, 1200f).mapColor(MapColor.COLOR_PURPLE).instrument(NoteBlockInstrument.BASEDRUM)
                .lightLevel(state -> 7).pushReaction(PushReaction.IMMOVEABLE)));
        ModItems.ITEMS.registerItem(name, properties -> new AdvancedEnchantingTableItem(block.get(),
                properties.useBlockDescriptionPrefix().fireResistant().rarity(Rarity.EPIC)));
        return block;
    }

    /** Like netherite, the item doesn't burn. */
    private static <T extends Block> DeferredBlock<T> registerFireproofBlock(String name, Function<BlockBehaviour.Properties, T> function) {
        DeferredBlock<T> toReturn = BLOCKS.registerBlock(name, function);
        ModItems.ITEMS.registerItem(name, properties -> new BlockItem(toReturn.get(), properties.useBlockDescriptionPrefix().fireResistant()));
        return toReturn;
    }

    static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> function,
                                                            Supplier<BlockBehaviour.Properties> properties) {
        DeferredBlock<T> toReturn = BLOCKS.registerBlock(name, function, properties);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        ModItems.ITEMS.registerItem(name, properties -> new BlockItem(block.get(), properties.useBlockDescriptionPrefix()));
    }

    public static void register(IEventBus eventBus) {
        ModOres.init();
        BLOCKS.register(eventBus);
    }
}
