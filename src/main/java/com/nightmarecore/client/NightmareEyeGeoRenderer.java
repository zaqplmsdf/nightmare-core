package com.nightmarecore.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.nightmarecore.entity.NightmareEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class NightmareEyeGeoRenderer extends GeoEntityRenderer<NightmareEntity> {

    /**
     * The GeckoLib eyeball's raw vertical bounds are about 0.22–1.28 blocks.
     * Shifting it down 0.25 blocks centers the ~1.06-block-tall model inside
     * the 1×1×1 hitbox (the old 0.8×0.8 hitbox used a -0.3 offset).
     */
    private static final double MODEL_Y_OFFSET = -0.25D;

    public NightmareEyeGeoRenderer(EntityRendererProvider.Context context) {
        super(context, new NightmareEyeGeoModel());
        this.shadowRadius = 0.5F;
    }

    @Override
    public void preRender(PoseStack poseStack, NightmareEntity animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int packedLight, int packedOverlay,
                          float red, float green, float blue, float alpha) {
        if (!isReRender) {
            poseStack.translate(0.0D, MODEL_Y_OFFSET, 0.0D);
        }
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender,
                partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
