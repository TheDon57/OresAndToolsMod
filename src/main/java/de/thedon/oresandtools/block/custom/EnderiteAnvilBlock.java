package de.thedon.oresandtools.block.custom;

import de.thedon.oresandtools.screen.custom.ModAnvilMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;

/** Never wears out and allows more expensive work than other anvils. */
public class EnderiteAnvilBlock extends ModAnvilBlock {
    public EnderiteAnvilBlock(Properties properties) {
        super(0, null, properties);
    }

    @Override
    protected ModAnvilMenu createMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        return ModAnvilMenu.enderite(containerId, inventory, access);
    }
}
