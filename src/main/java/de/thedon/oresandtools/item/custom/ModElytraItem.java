package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.Item;
import de.thedon.oresandtools.item.equipment.ModEquipmentAssets;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;

/**
 * An Elytra which protects. It glides like vanilla's, but hits wear it down like any armor, so unlike vanilla's it can
 * break in a fight. Gliding alone never breaks it.
 */
public class ModElytraItem extends Item {
    /** Four times vanilla's. */
    public static final int DURABILITY = 4 * 432;
    /** Makes exactly 20 points with the other three pieces of Enderite armor. */
    private static final int ARMOR = 5;

    public ModElytraItem(Properties properties) {
        super(properties
                .durability(DURABILITY)
                .rarity(Rarity.EPIC)
                .component(DataComponents.GLIDER, Unit.INSTANCE)
                .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.CHEST)
                        .setEquipSound(SoundEvents.ARMOR_EQUIP_ELYTRA)
                        .setAsset(ModEquipmentAssets.ENDERITE_ELYTRA)
                        .build())
                .repairable(Items.PHANTOM_MEMBRANE)
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ARMOR, new AttributeModifier(Identifier.withDefaultNamespace("armor.chestplate"),
                                ARMOR, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.CHEST)
                        .build()));
    }
}
