package de.thedon.oresandtools;

import de.thedon.oresandtools.advancement.ModTriggers;
import net.minecraft.world.item.CreativeModeTabs;
import de.thedon.oresandtools.render.DragonWingsExtensions;
import de.thedon.oresandtools.render.DragonWingsModel;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import de.thedon.oresandtools.render.TomeLecternRenderer;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import de.thedon.oresandtools.attachment.ModAttachments;
import de.thedon.oresandtools.screen.custom.TomeScreen;
import de.thedon.oresandtools.render.ArmorOverlayLayer;
import net.neoforged.neoforge.client.event.PlayerHeartTypeEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import de.thedon.oresandtools.render.RadiationHeartType;
import de.thedon.oresandtools.render.ShardArrowRenderer;
import de.thedon.oresandtools.entity.ModEntities;
import net.minecraft.world.level.block.DispenserBlock;
import de.thedon.oresandtools.effect.ModEffects;
import de.thedon.oresandtools.item.inventory.EnderBucketBehaviors;
import de.thedon.oresandtools.effect.ModPotions;
import de.thedon.oresandtools.item.fuel.ModFuels;
import de.thedon.oresandtools.item.custom.ModTooltips;
import de.thedon.oresandtools.item.ModDataComponents;
import net.neoforged.neoforge.common.tooltip.TooltipLocation;
import net.neoforged.neoforge.event.RegisterTooltipAppendersEvent;
import com.mojang.logging.LogUtils;
import de.thedon.oresandtools.block.ModBlocks;
import de.thedon.oresandtools.block.entity.ModBlockEntities;
import de.thedon.oresandtools.block.entity.renderer.EnderiteChestRenderer;
import de.thedon.oresandtools.item.ModCreativeModeTabs;
import de.thedon.oresandtools.item.ModItems;
import de.thedon.oresandtools.loot.ModLootModifiers;
import de.thedon.oresandtools.recipe.ModRecipes;
import de.thedon.oresandtools.render.ObsidianShieldSpecialRenderer;
import de.thedon.oresandtools.screen.ModMenuTypes;
import de.thedon.oresandtools.screen.custom.BackpackScreen;
import de.thedon.oresandtools.screen.custom.EnderiteChestScreen;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import de.thedon.oresandtools.block.entity.renderer.AdvancedEnchantingTableRenderer;
import de.thedon.oresandtools.screen.custom.AdvancedEnchantingScreen;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import de.thedon.oresandtools.entity.DragonPet;
import de.thedon.oresandtools.render.DragonPetRenderer;
import de.thedon.oresandtools.render.PrimedNukeRenderer;
import de.thedon.oresandtools.render.DragonPetModel;
import de.thedon.oresandtools.render.DragonPetHatchlingModel;

@Mod(OresAndToolsMod.MOD_ID)
public class OresAndToolsMod {
    public static final String MOD_ID = "oresandtools";
    private static final Logger LOGGER = LogUtils.getLogger();

    public OresAndToolsMod(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        NeoForge.EVENT_BUS.register(this);

        ModCreativeModeTabs.register(modEventBus);

        ModItems.register(modEventBus);
        ModDataComponents.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModEffects.register(modEventBus);
        ModPotions.register(modEventBus);
        ModEntities.register(modEventBus);
        ModTriggers.register(modEventBus);
        modEventBus.addListener((EntityAttributeCreationEvent event) ->
                event.put(ModEntities.DRAGON_PET.get(), DragonPet.createAttributes().build()));
        ModAttachments.register(modEventBus);

        ModLootModifiers.register(modEventBus);
        ModFuels.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        // The chiseled Ender Bookshelf uses the block entity of vanilla's
        modEventBus.addListener((BlockEntityTypeAddBlocksEvent event) ->
                event.modify(BlockEntityTypes.CHISELED_BOOKSHELF, ModBlocks.CHISELED_ENDER_BOOKSHELF.get()));

        ModMenuTypes.register(modEventBus);
        ModRecipes.register(modEventBus);

        modEventBus.addListener(EnderBucketBehaviors::registerCauldronInteractions);
        modEventBus.addListener(this::addCreative);
        // The file name of the former COMMON type, so existing settings are kept
        modContainer.registerConfig(ModConfig.Type.LOCAL, Config.SPEC, "oresandtools-common.toml");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            EnderBucketBehaviors.registerDispenserBehaviors();
            DispenserBlock.registerProjectileBehavior(ModItems.OBSIDIAN_ARROW.get());
            DispenserBlock.registerProjectileBehavior(ModItems.DIAMOND_ARROW.get());
            DispenserBlock.registerProjectileBehavior(ModItems.EMERALD_ARROW.get());
        });
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ModItems.DRAGON_PET_HATCHLING_SPAWN_EGG.get());
            event.accept(ModItems.DRAGON_PET_SPAWN_EGG.get());
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }

    @EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onPlayerHeartType(PlayerHeartTypeEvent event) {
            if (event.getEntity().hasEffect(ModEffects.RADIATION)) {
                event.setType(RadiationHeartType.PROXY.getValue());
            }
        }

        @SubscribeEvent
        public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
            event.wrapLayer(VanillaGuiLayers.ARMOR_LEVEL, ArmorOverlayLayer::new);
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {

        }

        @SubscribeEvent
        public static void onRegisterEntityRenderers(final EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(ModBlockEntities.ENDERITE_CHEST.get(), EnderiteChestRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntities.ADVANCED_ENCHANTING_TABLE.get(), AdvancedEnchantingTableRenderer::new);
            // Replaces vanilla's, to give tomes their own look
            event.registerBlockEntityRenderer(BlockEntityTypes.LECTERN, TomeLecternRenderer::new);
            event.registerEntityRenderer(ModEntities.DRAGON_PET.get(), DragonPetRenderer::new);
            event.registerEntityRenderer(ModEntities.PRIMED_NUKE.get(), PrimedNukeRenderer::new);
            event.registerEntityRenderer(ModEntities.OBSIDIAN_ARROW.get(), context -> new ShardArrowRenderer(context, "obsidian_arrow"));
            event.registerEntityRenderer(ModEntities.DIAMOND_ARROW.get(), context -> new ShardArrowRenderer(context, "diamond_arrow"));
            event.registerEntityRenderer(ModEntities.EMERALD_ARROW.get(), context -> new ShardArrowRenderer(context, "emerald_arrow"));
        }

        @SubscribeEvent
        public static void onRegisterLayerDefinitions(final EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(DragonWingsModel.LAYER, DragonWingsModel::createLayer);
            event.registerLayerDefinition(DragonPetHatchlingModel.LAYER, DragonPetHatchlingModel::createLayer);
            event.registerLayerDefinition(DragonPetModel.LAYER, DragonPetModel::createLayer);
            event.registerLayerDefinition(DragonPetModel.ARMOR_LAYER, DragonPetModel::createArmorLayer);
        }

        @SubscribeEvent
        public static void onRegisterClientExtensions(final RegisterClientExtensionsEvent event) {
            event.registerItem(new DragonWingsExtensions(), ModItems.ENDERITE_ELYTRA.get());
        }

        @SubscribeEvent
        public static void onRegisterMenuScreens(final RegisterMenuScreensEvent event) {
            event.register(ModMenuTypes.BACKPACK_MENU.get(), BackpackScreen::new);
            event.register(ModMenuTypes.TOME_MENU.get(), TomeScreen::new);
            event.register(ModMenuTypes.ADVANCED_ENCHANTING_MENU.get(), AdvancedEnchantingScreen::new);
            event.register(ModMenuTypes.ENDERITE_CHEST_MENU_6x9.get(), EnderiteChestScreen::screen6x9);
            event.register(ModMenuTypes.ENDERITE_CHEST_MENU_9x12.get(), EnderiteChestScreen::screen9x12);
            event.register(ModMenuTypes.ENDERITE_ANVIL_MENU.get(), AnvilScreen::new);
        }

        @SubscribeEvent
        public static void registerTooltips(final RegisterTooltipAppendersEvent event) {
            // Between the item's own tooltip and the data component tooltips
            event.registerAppender(TooltipLocation.POST_CUSTOM, ModTooltips::append);
        }

        @SubscribeEvent
        public static void registerSpecialRenderers(RegisterSpecialModelRendererEvent event) {
            event.register(Identifier.fromNamespaceAndPath(MOD_ID, "obsidian_shield_special"),
                    ObsidianShieldSpecialRenderer.Unbaked.MAP_CODEC);
        }
    }
}
