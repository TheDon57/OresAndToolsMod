package de.thedon.oresandtools.item.equipment;

import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.item.equipment.trim.TrimMaterial;

public class ModTrimMaterials {
    public static final ResourceKey<TrimMaterial> STEEL = registryKey("steel");
    public static final ResourceKey<TrimMaterial> URANIUM = registryKey("uranium");
    public static final ResourceKey<TrimMaterial> MOLTEN = registryKey("molten");
    public static final ResourceKey<TrimMaterial> H_DIAMOND = registryKey("hardened_diamond");
    public static final ResourceKey<TrimMaterial> ENDERITE = registryKey("enderite");
    public static final ResourceKey<TrimMaterial> OBSIDIAN = registryKey("obsidian");

    public static void bootstrap(BootstrapContext<TrimMaterial> context) {
        register(context, STEEL, 0x8A8A8A);
        register(context, URANIUM, 0x9CCC20);
        register(context, MOLTEN, 0xF9600E);
        register(context, H_DIAMOND, 0x62A4F4);
        register(context, ENDERITE, 0xA8569F);
        register(context, OBSIDIAN, 0x6440D0);
    }

    // The color of the material's name in the armor tooltip
    private static void register(BootstrapContext<TrimMaterial> context, ResourceKey<TrimMaterial> key, int color) {
        Component description = Component.translatable(Util.makeDescriptionId("trim_material", key.identifier()))
                .withStyle(Style.EMPTY.withColor(color));
        context.register(key, new TrimMaterial(paletteId(key.identifier().getPath()), description));
    }

    // The palette name is all the item icons go by, so it carries the mod id to not clash with other mods
    public static Identifier paletteId(String name) {
        return Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "trim/" + OresAndToolsMod.MOD_ID + "_" + name);
    }

    private static ResourceKey<TrimMaterial> registryKey(String name) {
        return ResourceKey.create(Registries.TRIM_MATERIAL, Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, name));
    }
}
