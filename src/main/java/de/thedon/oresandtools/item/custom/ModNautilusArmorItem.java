package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;

public class ModNautilusArmorItem extends Item {

    public ModNautilusArmorItem(ArmorMaterial material, Properties properties) {
        super(properties.nautilusArmor(material));
    }
}
