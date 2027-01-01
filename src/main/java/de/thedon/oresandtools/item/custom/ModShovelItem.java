package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class ModShovelItem extends Item {

    public ModShovelItem(ToolMaterial material, Properties properties) {
        this(material, 1.5f, -3f, properties);
    }

    public ModShovelItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties properties) {
        super(properties.shovel(material, attackDamage, attackSpeed));
    }
}
