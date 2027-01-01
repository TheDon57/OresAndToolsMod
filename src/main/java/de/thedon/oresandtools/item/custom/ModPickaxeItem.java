package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class ModPickaxeItem extends Item {

    public ModPickaxeItem(ToolMaterial material, Properties properties) {
        this(material, 1f, -2.8f, properties);
    }

    public ModPickaxeItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties properties) {
        super(properties.pickaxe(material, attackDamage, attackSpeed));
    }
}
