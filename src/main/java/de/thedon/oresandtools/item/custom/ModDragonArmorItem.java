package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.Item;
import de.thedon.oresandtools.entity.ModEntities;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.Equippable;

/** Armor for the grown dragon pet. Like horse armor it never wears out and is taken off with shears. */
public class ModDragonArmorItem extends Item {
    private final String wornTexture;

    /** The worn texture is textures/entity/dragon_pet_armor/[wornTexture].png. */
    public ModDragonArmorItem(ArmorMaterial material, String wornTexture, Properties properties) {
        super(properties.attributes(material.createAttributes(ArmorType.BODY))
                .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.BODY)
                        .setEquipSound(SoundEvents.HORSE_ARMOR)
                        .setAllowedEntities(HolderSet.direct(ModEntities.DRAGON_PET))
                        .setDamageOnHurt(false)
                        .setCanBeSheared(true)
                        .setShearingSound(SoundEvents.HORSE_ARMOR_UNEQUIP)
                        .build())
                .stacksTo(1));
        this.wornTexture = wornTexture;
    }

    public String wornTexture() {
        return wornTexture;
    }
}
