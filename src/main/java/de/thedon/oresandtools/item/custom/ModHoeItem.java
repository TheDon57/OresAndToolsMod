package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.ToolMaterial;

public class ModHoeItem extends ModItem {

    public ModHoeItem(ToolMaterial material, Properties properties) {
        this(material, properties, false);
    }

    public ModHoeItem(ToolMaterial material, Properties properties, boolean withToolTip) {
        this(material, -2f, -1f, properties, withToolTip);
    }

    public ModHoeItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties properties) {
        this(material, attackDamage, attackSpeed, properties, false);
    }

    public ModHoeItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties properties, boolean withToolTip) {
        super(properties.hoe(material, attackDamage, attackSpeed), withToolTip);
    }
}
