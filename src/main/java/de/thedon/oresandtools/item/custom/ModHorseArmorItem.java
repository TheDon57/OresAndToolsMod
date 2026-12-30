package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.equipment.ArmorMaterial;

public class ModHorseArmorItem extends ModItem {

    public ModHorseArmorItem(ArmorMaterial material, Properties properties) {
        this(material, properties, false);
    }

    public ModHorseArmorItem(ArmorMaterial material, Properties properties, boolean withToolTip) {
        super(properties.horseArmor(material), withToolTip);
    }
}
