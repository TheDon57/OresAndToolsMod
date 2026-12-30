package de.thedon.oresandtools.item.custom;

import net.minecraft.world.item.ToolMaterial;

public class ModSpearItem extends ModItem {

    /** Vanilla's spears differ per tier in more than their damage, each set takes the numbers of the closest one. */
    public enum Timing {
        IRON(0.95F, 0.95F, 0.6F, 2.5F, 11.0F, 6.75F, 5.1F, 11.25F, 4.6F),
        DIAMOND(1.05F, 1.075F, 0.5F, 3.0F, 10.0F, 6.5F, 5.1F, 10.0F, 4.6F),
        NETHERITE(1.15F, 1.2F, 0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F);

        private final float attackDuration;
        private final float damageMultiplier;
        private final float delay;
        private final float dismountTime;
        private final float dismountThreshold;
        private final float knockbackTime;
        private final float knockbackThreshold;
        private final float damageTime;
        private final float damageThreshold;

        Timing(float attackDuration, float damageMultiplier, float delay, float dismountTime, float dismountThreshold,
               float knockbackTime, float knockbackThreshold, float damageTime, float damageThreshold) {
            this.attackDuration = attackDuration;
            this.damageMultiplier = damageMultiplier;
            this.delay = delay;
            this.dismountTime = dismountTime;
            this.dismountThreshold = dismountThreshold;
            this.knockbackTime = knockbackTime;
            this.knockbackThreshold = knockbackThreshold;
            this.damageTime = damageTime;
            this.damageThreshold = damageThreshold;
        }

        private Properties apply(Properties properties, ToolMaterial material) {
            return properties.spear(material, attackDuration, damageMultiplier, delay, dismountTime, dismountThreshold,
                    knockbackTime, knockbackThreshold, damageTime, damageThreshold);
        }
    }

    public ModSpearItem(ToolMaterial material, Timing timing, Properties properties) {
        this(material, timing, properties, false);
    }

    public ModSpearItem(ToolMaterial material, Timing timing, Properties properties, boolean withToolTip) {
        super(timing.apply(properties, material), withToolTip);
    }
}
