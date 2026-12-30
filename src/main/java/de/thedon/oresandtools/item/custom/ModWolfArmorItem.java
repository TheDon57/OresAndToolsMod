package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.equipment.ArmorMaterial;

public class ModWolfArmorItem extends ModItem {

    public ModWolfArmorItem(ArmorMaterial material, Properties properties) {
        this(material, properties, false);
    }

    public ModWolfArmorItem(ArmorMaterial material, Properties properties, boolean withToolTip) {
        super(properties.wolfArmor(material), withToolTip);
    }
}
