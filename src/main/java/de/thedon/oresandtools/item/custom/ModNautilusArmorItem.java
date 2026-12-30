package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.equipment.ArmorMaterial;

public class ModNautilusArmorItem extends ModItem {

    public ModNautilusArmorItem(ArmorMaterial material, Properties properties) {
        this(material, properties, false);
    }

    public ModNautilusArmorItem(ArmorMaterial material, Properties properties, boolean withToolTip) {
        super(properties.nautilusArmor(material), withToolTip);
    }
}
