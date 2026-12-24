package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.ToolMaterial;

public class ModShovelItem extends ShovelItem implements TooltipItem {
    private final boolean withTooltip;

    public ModShovelItem(ToolMaterial material, Properties properties) {
        this(material, properties, false);
    }

    public ModShovelItem(ToolMaterial material, Properties properties, boolean withToolTip) {
        this(material, 1.5f, -3f, properties, withToolTip);
    }

    public ModShovelItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties properties) {
        this(material, attackDamage, attackSpeed, properties, false);
    }

    public ModShovelItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties properties, boolean withToolTip) {
        super(material, attackDamage, attackSpeed, properties);
        this.withTooltip = withToolTip;
    }

    @Override
    public boolean hasModTooltip() {
        return withTooltip;
    }
}
