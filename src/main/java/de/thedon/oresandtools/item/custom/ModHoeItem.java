package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class ModHoeItem extends Item {

    public ModHoeItem(ToolMaterial material, Properties properties) {
        this(material, -2f, -1f, properties);
    }

    public ModHoeItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties properties) {
        super(properties.hoe(material, attackDamage, attackSpeed));
    }
}
