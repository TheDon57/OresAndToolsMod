package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.Item;

public class ModItem extends Item implements TooltipItem {
    private final boolean withTooltip;

    public ModItem(Properties properties, boolean withTooltip) {
        super(properties);
        this.withTooltip = withTooltip;
    }

    @Override
    public boolean hasModTooltip() {
        return withTooltip;
    }
}
