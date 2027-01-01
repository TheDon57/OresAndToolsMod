package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;

public class ModHorseArmorItem extends Item {

    public ModHorseArmorItem(ArmorMaterial material, Properties properties) {
        super(properties.horseArmor(material));
    }
}
