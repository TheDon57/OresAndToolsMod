package de.thedon.oresandtools.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * Draws the dragon wings in place of the Elytra's model. Vanilla's renderer still does the rest, so the cape is hidden,
 * the enchantment glint shows and armor stands wear them like the Elytra.
 */
public class DragonWingsExtensions implements IClientItemExtensions {
    private EntityModelSet modelSet;
    private DragonWingsModel model;

    @Override
    public Model getGenericArmorModel(ItemStack stack, EquipmentClientInfo.LayerType layerType, Model original) {
        if (layerType != EquipmentClientInfo.LayerType.WINGS) {
            return original;
        }
        // Loading resource packs replaces the set of models
        EntityModelSet current = Minecraft.getInstance().getEntityModels();
        if (current != modelSet) {
            modelSet = current;
            model = new DragonWingsModel(current.bakeLayer(DragonWingsModel.LAYER));
        }
        return model;
    }
}
