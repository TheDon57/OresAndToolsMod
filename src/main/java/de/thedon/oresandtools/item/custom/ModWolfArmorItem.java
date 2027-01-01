package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;

public class ModWolfArmorItem extends Item {

    public ModWolfArmorItem(ArmorMaterial material, Properties properties) {
        super(properties.wolfArmor(material));
    }
}
