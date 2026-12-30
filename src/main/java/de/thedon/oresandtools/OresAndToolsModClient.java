package de.thedon.oresandtools;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = OresAndToolsMod.MOD_ID, dist = Dist.CLIENT)
public class OresAndToolsModClient {
    public OresAndToolsModClient(ModContainer modContainer) {
        // Enables the "Config" button of the mod list, with NeoForge's screen for the settings in Config
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
