package de.thedon.oresandtools.item.equipment;

import com.google.common.collect.Maps;
import de.thedon.oresandtools.util.ModTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.Map;

public class ModArmorMaterials {
    public static final ArmorMaterial STEEL;
    public static final ArmorMaterial ENDERITE;
    public static final ArmorMaterial H_DIAMOND;
    public static final ArmorMaterial MOLTEN;
    public static final ArmorMaterial EMERALD;
    public static final ArmorMaterial URANIUM;
    public static final ArmorMaterial OBSIDIAN;
    public static final ArmorMaterial STEEL_WOLF;

    private static Map<ArmorType, Integer> makeDefense(int boots, int leggings, int chestplate, int helmet, int body) {
        return Maps.newEnumMap(
                Map.of(
                        ArmorType.BOOTS, boots,
                        ArmorType.LEGGINGS, leggings,
                        ArmorType.CHESTPLATE, chestplate,
                        ArmorType.HELMET, helmet,
                        ArmorType.BODY, body
                )
        );
    }

    static {
        STEEL = new ArmorMaterial(20, makeDefense(2, 5, 7, 3, 7),
                9, SoundEvents.ARMOR_EQUIP_IRON, 0.0f, 0.0f, ModTags.Items.STEEL_TOOL_MATERIALS, ModEquipmentAssets.STEEL);

        EMERALD = new ArmorMaterial(28, makeDefense(3, 6, 8, 3, 11),
                12, SoundEvents.ARMOR_EQUIP_DIAMOND, 2.0f, 0.0f, ModTags.Items.EMERALD_TOOL_MATERIALS, ModEquipmentAssets.EMERALD);

        URANIUM = new ArmorMaterial(25, makeDefense(3, 5, 7, 3, 9),
                10, SoundEvents.ARMOR_EQUIP_IRON, 1.0f, 0.1f, ModTags.Items.URANIUM_TOOL_MATERIALS, ModEquipmentAssets.URANIUM);

        MOLTEN = new ArmorMaterial(33, makeDefense(3, 6, 8, 3, 19),
                15, SoundEvents.ARMOR_EQUIP_NETHERITE, 3.0f, 0.0f, ModTags.Items.MOLTEN_TOOL_MATERIALS, ModEquipmentAssets.MOLTEN);

        H_DIAMOND = new ArmorMaterial(42, makeDefense(3, 6, 8, 3, 15),
                10, SoundEvents.ARMOR_EQUIP_DIAMOND, 2.5f, 0.1f, ModTags.Items.H_DIAMOND_TOOL_MATERIALS, ModEquipmentAssets.H_DIAMOND);

        OBSIDIAN = new ArmorMaterial(43, makeDefense(3, 6, 7, 3, 10),
                9, SoundEvents.ARMOR_EQUIP_NETHERITE, 2.0f, 0.15f, ModTags.Items.OBSIDIAN_TOOL_MATERIALS, ModEquipmentAssets.OBSIDIAN);

        // Wolf armor takes the damage in the wolf's place, so only the durability makes it tougher. The body value
        // is the one of vanilla's wolf armor
        STEEL_WOLF = new ArmorMaterial(20, makeDefense(2, 5, 7, 3, 11),
                9, SoundEvents.ARMOR_EQUIP_WOLF, 0.0f, 0.0f, ModTags.Items.STEEL_TOOL_MATERIALS, ModEquipmentAssets.STEEL);

        ENDERITE = new ArmorMaterial(50, makeDefense(4, 7, 10, 4, 24),
                20, SoundEvents.ARMOR_EQUIP_NETHERITE, 3.0f, 0.2f, ModTags.Items.ENDERITE_TOOL_MATERIALS, ModEquipmentAssets.ENDERITE);
    }
}
