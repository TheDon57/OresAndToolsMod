package de.thedon.oresandtools.render;

import de.thedon.oresandtools.OresAndToolsMod;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

/** The hearts of an irradiated player, added to vanilla's heart types by META-INF/enumextensions.json. */
public class RadiationHeartType {
    public static final EnumProxy<Hud.HeartType> PROXY = new EnumProxy<>(Hud.HeartType.class,
            sprite("full"), sprite("full_blinking"), sprite("half"), sprite("half_blinking"),
            sprite("hardcore_full"), sprite("hardcore_full_blinking"), sprite("hardcore_half"), sprite("hardcore_half_blinking"));

    private static Identifier sprite(String name) {
        return Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "hud/heart/radiation_" + name);
    }
}
