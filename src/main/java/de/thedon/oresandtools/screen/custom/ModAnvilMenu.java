package de.thedon.oresandtools.screen.custom;

import de.thedon.oresandtools.block.custom.EnderiteAnvilBlock;
import de.thedon.oresandtools.block.custom.ModAnvilBlock;
import de.thedon.oresandtools.screen.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Vanilla's anvil menu for the mod's anvils. The Enderite one has its own menu type, so that the client knows about
 * its higher level limit. The limit itself is applied by {@code AnvilMenuMixin} and {@code AnvilScreenMixin}.
 */
public class ModAnvilMenu extends AnvilMenu {
    /** Work which costs this many levels or more is "Too Expensive!". */
    public static final int STEEL_LEVEL_LIMIT = 40;
    public static final int ENDERITE_LEVEL_LIMIT = 60;

    private final boolean enderite;

    private ModAnvilMenu(int containerId, Inventory inventory, ContainerLevelAccess access, boolean enderite) {
        super(containerId, inventory, access);
        this.enderite = enderite;
    }

    public static ModAnvilMenu steel(int containerId, Inventory inventory, ContainerLevelAccess access) {
        return new ModAnvilMenu(containerId, inventory, access, false);
    }

    public static ModAnvilMenu enderite(int containerId, Inventory inventory, ContainerLevelAccess access) {
        return new ModAnvilMenu(containerId, inventory, access, true);
    }

    /** The client's side of the Enderite Anvil. */
    public static ModAnvilMenu enderite(int containerId, Inventory inventory, FriendlyByteBuf data) {
        return enderite(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public int levelLimit() {
        return enderite ? ENDERITE_LEVEL_LIMIT : STEEL_LEVEL_LIMIT;
    }

    @Override
    public MenuType<?> getType() {
        return enderite ? ModMenuTypes.ENDERITE_ANVIL_MENU.get() : super.getType();
    }

    @Override
    protected boolean isValidBlock(BlockState state) {
        return state.getBlock() instanceof ModAnvilBlock && state.getBlock() instanceof EnderiteAnvilBlock == enderite;
    }

    /** Called after something was taken out of the anvil. */
    public void wear(Player player) {
        access.execute((level, pos) -> {
            BlockState state = level.getBlockState(pos);
            if (!player.hasInfiniteMaterials() && state.getBlock() instanceof ModAnvilBlock anvil
                    && player.getRandom().nextFloat() < anvil.wearChance()) {
                anvil.wearDown(level, pos, state);
            }
        });
    }
}
