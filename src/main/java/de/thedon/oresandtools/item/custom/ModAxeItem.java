package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class ModAxeItem extends Item {

    public ModAxeItem(ToolMaterial material, Properties properties) {
        this(material, 6f, -3.1f, properties);
    }

    public ModAxeItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties properties) {
        super(properties.axe(material, attackDamage, attackSpeed));
    }
}
