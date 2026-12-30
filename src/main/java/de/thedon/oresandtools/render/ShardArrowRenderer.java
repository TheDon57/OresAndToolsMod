package de.thedon.oresandtools.render;

import de.thedon.oresandtools.OresAndToolsMod;
import de.thedon.oresandtools.entity.ShardArrow;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class ShardArrowRenderer extends ArrowRenderer<ShardArrow, ArrowRenderState> {
    private final Identifier texture;

    public ShardArrowRenderer(EntityRendererProvider.Context context, String name) {
        super(context);
        this.texture = Identifier.fromNamespaceAndPath(OresAndToolsMod.MOD_ID, "textures/entity/projectiles/" + name + ".png");
    }

    @Override
    protected @NotNull Identifier getTextureLocation(@NotNull ArrowRenderState state) {
        return texture;
    }

    @Override
    public @NotNull ArrowRenderState createRenderState() {
        return new ArrowRenderState();
    }
}
