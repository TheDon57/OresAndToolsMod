package de.thedon.oresandtools;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

@EventBusSubscriber(modid = OresAndToolsMod.MOD_ID)
public class Config
{
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.IntValue IMPRO_REACTOR_BURN_TIME = BUILDER
            .comment("Burn time of the improvised reactor in the furnace")
            .defineInRange("impro_reactor_burn_time", 204800, 1200, Integer.MAX_VALUE);

    private static final ModConfigSpec.IntValue RADIATION_DAMAGE_INTERVAL = BUILDER
            .comment("Ticks between the damage of the radiation effect, on every level. 20 ticks are one second")
            .defineInRange("radiation_damage_interval", 100, 50, 1200);

    private static final ModConfigSpec.IntValue RADIATION_LEVEL_1_DAMAGE = radiationDamage(1, 3);
    private static final ModConfigSpec.IntValue RADIATION_LEVEL_1_DURATION = radiationDuration(1, 1200);

    private static final ModConfigSpec.IntValue RADIATION_LEVEL_2_AFTER = radiationAfter(2, 100);
    private static final ModConfigSpec.IntValue RADIATION_LEVEL_2_DAMAGE = radiationDamage(2, 6);
    private static final ModConfigSpec.IntValue RADIATION_LEVEL_2_DURATION = radiationDuration(2, 2400);

    private static final ModConfigSpec.IntValue RADIATION_LEVEL_3_AFTER = radiationAfter(3, 400);
    private static final ModConfigSpec.IntValue RADIATION_LEVEL_3_DAMAGE = radiationDamage(3, 12);
    private static final ModConfigSpec.IntValue RADIATION_LEVEL_3_DURATION = radiationDuration(3, 4800);

    private static final ModConfigSpec.IntValue RADIATION_AURA_RANGE = BUILDER
            .comment("How far in blocks the full uranium armor irradiates hostile mobs. 0 turns the aura off")
            .defineInRange("radiation_aura_range", 3, 0, 16);

    private static final ModConfigSpec.IntValue MAGNET_RANGE = BUILDER
            .comment("How far in blocks a held magnet pulls items to you. 0 turns it off")
            .defineInRange("magnet_range", 5, 0, 16);

    private static final ModConfigSpec.IntValue DRAGON_PET_HATCH_TIME = BUILDER
            .comment("Ticks a Dragon Egg on a Block of Molten needs to hatch. 20 ticks are one second")
            .defineInRange("dragon_pet_hatch_time", 12000, 20, 1728000);

    private static final ModConfigSpec.IntValue DRAGON_PET_GROWTH_TIME = BUILDER
            .comment("Ticks a dragon hatchling needs to grow up. Each chorus fruit takes off a tenth of what is left")
            .defineInRange("dragon_pet_growth_time", 72000, 20, 1728000);

    private static final ModConfigSpec.IntValue DRAGON_PET_EGG_TIME = BUILDER
            .comment("Ticks a dragon pet needs for an egg after its Dragon's Apple. 20 ticks are one second")
            .defineInRange("dragon_pet_egg_time", 72000, 20, 1728000);

    private static final ModConfigSpec.IntValue DRAGON_PET_BREATH_COOLDOWN = BUILDER
            .comment("Ticks before a dragon pet can fill another bottle with Dragon's Breath")
            .defineInRange("dragon_pet_breath_cooldown", 24000, 0, 1728000);

    private static final ModConfigSpec.DoubleValue EMERALD_ARROW_XP_MULTIPLIER = BUILDER
            .comment("How much more experience a mob drops when an Emerald Arrow kills it. 1 turns it off")
            .defineInRange("emerald_arrow_xp_multiplier", 2.0, 1.0, 10.0);

    private static final ModConfigSpec.DoubleValue EMERALD_TOOL_XP_BONUS = BUILDER
            .comment("Share of extra experience from mobs killed and blocks mined with emerald tools and weapons")
            .defineInRange("emerald_tool_xp_bonus", 0.25, 0, 10.0);

    private static final ModConfigSpec.DoubleValue EMERALD_SET_XP_BONUS = BUILDER
            .comment("Share of extra experience from mobs and blocks when you wear full Emerald armor")
            .defineInRange("emerald_set_xp_bonus", 0.25, 0, 10.0);

    private static final ModConfigSpec.BooleanValue DISABLE_ANVIL_INFINITY_3 = BUILDER
            .comment("Stops the anvil from making Infinity III out of two Infinity II. Existing Infinity III keeps working")
            .define("disable_anvil_infinity_3", false);

    private static final ModConfigSpec.BooleanValue ADVANCED_ENCHANTING_DISCOVERY = BUILDER
            .comment("Whether the Advanced Enchanting Table only offers enchantments which somebody has put into it, on an item or book")
            .define("advanced_enchanting_discovery", true);

    private static final ModConfigSpec.IntValue ADVANCED_ENCHANTING_TREASURE_LEVELS = BUILDER
            .comment("Experience levels the Advanced Enchanting Table takes for each level of a treasure enchantment")
            .defineInRange("advanced_enchanting_treasure_levels", 20, 0, 1000);

    private static final ModConfigSpec.IntValue ADVANCED_ENCHANTING_RAREST_TREASURE_LEVELS = BUILDER
            .comment("The same for the rarest treasure: Soul Speed, Swift Sneak and Infinity III")
            .defineInRange("advanced_enchanting_rarest_treasure_levels", 30, 0, 1000);

    private static final ModConfigSpec.IntValue ADVANCED_ENCHANTING_CURSE_REMOVAL_LEVELS = BUILDER
            .comment("Experience levels the Advanced Enchanting Table takes to remove a curse")
            .defineInRange("advanced_enchanting_curse_removal_levels", 15, 0, 1000);

    private static final ModConfigSpec.IntValue NUKE_RADIUS = BUILDER
            .comment("Radius of a nuke's crater in blocks. TNT reaches about 4")
            .defineInRange("nuke_radius", 24, 8, 48);

    private static final ModConfigSpec.DoubleValue NUKE_SCORCH_MULTIPLIER = BUILDER
            .comment("How many times as far as its crater a nuke kills what grows. Its blast hits as far, at least half as far again as the crater")
            .defineInRange("nuke_scorch_multiplier", 2.0, 1.0, 3.0);

    private static final ModConfigSpec.BooleanValue NUKE_BLOCK_DAMAGE = BUILDER
            .comment("Whether a nuke leaves a crater and scorches the land. Without it, it still hurts and irradiates")
            .define("nuke_block_damage", true);

    private static final ModConfigSpec.IntValue NUKE_FALLOUT_DURATION = BUILDER
            .comment("How long the place stays radioactive after a nuke, in ticks. 0 leaves no fallout")
            .defineInRange("nuke_fallout_duration", 3600, 0, 72000);

    private static final ModConfigSpec.BooleanValue DISABLE_SET_BONUSES = BUILDER
            .comment("Disables all armor set bonuses")
            .define("disable_set_bonuses", false);

    private static final ModConfigSpec.DoubleValue MOLTEN_DAMAGE_REFLECT_PERCENTAGE = BUILDER
            .comment("How much of the damage is reflected to the attacking enemy when you wear full Molten armor")
            .defineInRange("molten_damage_reflect_percentage", 0.25, 0, 1.0);

    private static final ModConfigSpec.IntValue MOLTEN_FIRE_REFLECT_DURATION = BUILDER
            .comment("How long enemies will burn if they hit you when you wear full Molten armor")
            .defineInRange("molten_fire_reflect_duration", 50, 0, 100);

    private static final ModConfigSpec.BooleanValue DISABLE_MOLTEN_FIRE_ASPECT = BUILDER
            .comment("Disables the fire aspect effect for Molten tools and swords")
            .define("disable_molten_fire_aspect", false);

    private static final ModConfigSpec.IntValue MOLTEN_FIRE_ASPECT_DURATION = BUILDER
            .comment("How long enemies will burn if you hit them with a Molten tool or sword")
            .defineInRange("molten_fire_aspect_duration", 50, 1, Integer.MAX_VALUE);

    static final ModConfigSpec SPEC = BUILDER.build();

    private static ModConfigSpec.IntValue radiationAfter(int level, int defaultValue) {
        return BUILDER
                .comment("Contact with uranium, in ticks, after which radiation reaches level " + level)
                .defineInRange("radiation_level_" + level + "_after", defaultValue, 1, 72000);
    }

    private static ModConfigSpec.IntValue radiationDamage(int level, int defaultValue) {
        return BUILDER
                .comment("Damage of radiation level " + level + " each time, 2 is one heart")
                .defineInRange("radiation_level_" + level + "_damage", defaultValue, 1, 100);
    }

    private static ModConfigSpec.IntValue radiationDuration(int level, int defaultValue) {
        return BUILDER
                .comment("How long radiation level " + level + " lasts after the last contact with uranium, in ticks")
                .defineInRange("radiation_level_" + level + "_duration", defaultValue, 100, 72000);
    }

    public static int improReactorBurnTime;
    public static int radiationDamageInterval;
    public static int radiationLevel2After;
    public static int radiationLevel3After;
    public static int radiationAuraRange;
    public static int magnetRange;
    public static int dragonPetHatchTime;
    public static int dragonPetGrowthTime;
    public static int dragonPetEggTime;
    public static int dragonPetBreathCooldown;
    public static double emeraldArrowXpMultiplier;
    public static double emeraldToolXpBonus;
    public static double emeraldSetXpBonus;
    public static boolean disableAnvilInfinity3;
    public static boolean advancedEnchantingDiscovery;
    public static int advancedEnchantingTreasureLevels;
    public static int advancedEnchantingRarestTreasureLevels;
    public static int advancedEnchantingCurseRemovalLevels;
    public static int nukeRadius;
    public static double nukeScorchMultiplier;
    public static boolean nukeBlockDamage;
    public static int nukeFalloutDuration;
    /* Indexed by the effect's amplifier, so level 1 comes first */
    public static int[] radiationDamage;
    public static int[] radiationDuration;
    public static boolean disableSetBonuses;
    public static double moltenDamageReflectPercentage;
    public static int moltenFireReflectDuration;
    public static boolean disableMoltenFireAspect;
    public static int moltenFireAspectDuration;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event)
    {
        improReactorBurnTime = IMPRO_REACTOR_BURN_TIME.get();
        radiationDamageInterval = RADIATION_DAMAGE_INTERVAL.get();
        radiationLevel2After = RADIATION_LEVEL_2_AFTER.get();
        radiationLevel3After = RADIATION_LEVEL_3_AFTER.get();
        radiationAuraRange = RADIATION_AURA_RANGE.get();
        magnetRange = MAGNET_RANGE.get();
        dragonPetHatchTime = DRAGON_PET_HATCH_TIME.get();
        dragonPetGrowthTime = DRAGON_PET_GROWTH_TIME.get();
        dragonPetEggTime = DRAGON_PET_EGG_TIME.get();
        dragonPetBreathCooldown = DRAGON_PET_BREATH_COOLDOWN.get();
        emeraldArrowXpMultiplier = EMERALD_ARROW_XP_MULTIPLIER.get();
        emeraldToolXpBonus = EMERALD_TOOL_XP_BONUS.get();
        emeraldSetXpBonus = EMERALD_SET_XP_BONUS.get();
        disableAnvilInfinity3 = DISABLE_ANVIL_INFINITY_3.get();
        advancedEnchantingDiscovery = ADVANCED_ENCHANTING_DISCOVERY.get();
        advancedEnchantingTreasureLevels = ADVANCED_ENCHANTING_TREASURE_LEVELS.get();
        advancedEnchantingRarestTreasureLevels = ADVANCED_ENCHANTING_RAREST_TREASURE_LEVELS.get();
        advancedEnchantingCurseRemovalLevels = ADVANCED_ENCHANTING_CURSE_REMOVAL_LEVELS.get();
        nukeRadius = NUKE_RADIUS.get();
        nukeScorchMultiplier = NUKE_SCORCH_MULTIPLIER.get();
        nukeBlockDamage = NUKE_BLOCK_DAMAGE.get();
        nukeFalloutDuration = NUKE_FALLOUT_DURATION.get();
        radiationDamage = new int[]{RADIATION_LEVEL_1_DAMAGE.get(), RADIATION_LEVEL_2_DAMAGE.get(), RADIATION_LEVEL_3_DAMAGE.get()};
        radiationDuration = new int[]{RADIATION_LEVEL_1_DURATION.get(), RADIATION_LEVEL_2_DURATION.get(), RADIATION_LEVEL_3_DURATION.get()};
        disableSetBonuses = DISABLE_SET_BONUSES.get();
        moltenDamageReflectPercentage = MOLTEN_DAMAGE_REFLECT_PERCENTAGE.get();
        moltenFireReflectDuration = MOLTEN_FIRE_REFLECT_DURATION.get();
        disableMoltenFireAspect = DISABLE_MOLTEN_FIRE_ASPECT.get();
        moltenFireAspectDuration = MOLTEN_FIRE_ASPECT_DURATION.get();
    }
}
