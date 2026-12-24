package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ToolMaterial;

public class ModAxeItem extends AxeItem implements TooltipItem {
    private final boolean withTooltip;

    public ModAxeItem(ToolMaterial material, Properties properties) {
        this(material, properties, false);
    }

    public ModAxeItem(ToolMaterial material, Properties properties, boolean withToolTip) {
        this(material, 6f, -3.1f, properties, withToolTip);
    }

    public ModAxeItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties properties) {
        this(material, attackDamage, attackSpeed, properties, false);
    }

    public ModAxeItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties properties, boolean withToolTip) {
        super(material, attackDamage, attackSpeed, properties);
        this.withTooltip = withToolTip;
    }

    @Override
    public boolean hasModTooltip() {
        return withTooltip;
    }
}
