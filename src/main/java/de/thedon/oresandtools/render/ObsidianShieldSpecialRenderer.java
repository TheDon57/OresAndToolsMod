package de.thedon.oresandtools.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.equipment.ShieldModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Objects;

public class ObsidianShieldSpecialRenderer extends ShieldSpecialRenderer {
    public static final SpriteId OBSIDIAN_SHIELD_BASE = Sheets.SHIELD_MAPPER.defaultNamespaceApply("obsidian_shield_base");
    public static final SpriteId NO_PATTERN_OBSIDIAN_SHIELD = Sheets.SHIELD_MAPPER.defaultNamespaceApply("obsidian_shield_base_nopattern");

    private final ShieldModel model;
    private final SpriteGetter sprites;

    public ObsidianShieldSpecialRenderer(SpriteGetter sprites, ShieldModel model) {
        super(sprites, model);
        this.model = model;
        this.sprites = sprites;
    }

    @Override
    @ParametersAreNonnullByDefault
    public void submit(@Nullable DataComponentMap dataComponents, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, int overlayCoords, boolean glint, int outlineColor) {
        BannerPatternLayers patterns = dataComponents != null ? dataComponents.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY) : BannerPatternLayers.EMPTY;
        DyeColor baseColor = dataComponents != null ? dataComponents.get(DataComponents.BASE_COLOR) : null;
        boolean hasPatterns = !patterns.layers().isEmpty() || baseColor != null;
        SpriteId base = hasPatterns ? OBSIDIAN_SHIELD_BASE : NO_PATTERN_OBSIDIAN_SHIELD;
        if (glint && !hasPatterns) {
            submitNodeCollector.submitModel(this.model, Unit.INSTANCE, poseStack, RenderTypes.entitySolidGlint(base.atlasLocation()),
                    lightCoords, overlayCoords, -1, this.sprites.get(base), outlineColor);
        } else {
            submitNodeCollector.submitModel(this.model, Unit.INSTANCE, poseStack, lightCoords, overlayCoords, -1, base, this.sprites, outlineColor);
        }

        if (hasPatterns) {
            BannerRenderer.submitPatterns(this.sprites, poseStack, submitNodeCollector, lightCoords, overlayCoords, this.model, Unit.INSTANCE, false, Objects.requireNonNullElse(baseColor, DyeColor.WHITE), patterns);
            if (glint) {
                submitNodeCollector.order(patterns.layers().size() + 2)
                        .submitModel(this.model, Unit.INSTANCE, poseStack, RenderTypes.patternedShieldGlint(), lightCoords, overlayCoords, -1, this.sprites.get(base), 0);
            }
        }
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<DataComponentMap> {
        public static final ObsidianShieldSpecialRenderer.Unbaked INSTANCE = new ObsidianShieldSpecialRenderer.Unbaked();
        public static final MapCodec<ObsidianShieldSpecialRenderer.Unbaked> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override
        public @NotNull MapCodec<ObsidianShieldSpecialRenderer.Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public ObsidianShieldSpecialRenderer bake(SpecialModelRenderer.BakingContext context) {
            return new ObsidianShieldSpecialRenderer(context.sprites(), new ShieldModel(context.entityModelSet().bakeLayer(ModelLayers.SHIELD)));
        }
    }
}
