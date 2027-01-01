package de.thedon.oresandtools.render;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class DragonPetRenderState extends LivingEntityRenderState {
    public boolean sitting;
    public boolean flying;
    // How far through a bite, from 0 to 1
    public float bite;
}
