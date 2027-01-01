package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class ModSwordItem extends Item {

    public ModSwordItem(ToolMaterial material, Properties properties) {
        this(material, 3, -2.4f, properties);
    }

    public ModSwordItem(ToolMaterial material, int attackDamage, float attackSpeed, Properties properties) {
        super(properties.sword(material, attackDamage, attackSpeed));
    }
}
