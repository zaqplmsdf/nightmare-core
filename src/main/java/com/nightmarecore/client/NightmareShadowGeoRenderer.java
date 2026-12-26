package com.nightmarecore.client;

import com.nightmarecore.entity.NightmareEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * Renderer for the Shadow variant (梦魇之影).
 *
 * <p>The supplied model is ~3.54 blocks tall. 0.8.28 rendered it at 0.55x
 * (~1.95 blocks); 0.8.29 enlarges the model by 1.5x to 0.825x (~2.92 blocks
 * tall, ~1.20 blocks wide). The entity hitbox is unchanged.
 */
public class NightmareShadowGeoRenderer extends GeoEntityRenderer<NightmareEntity> {

    private static final float MODEL_SCALE = 0.825F;

    public NightmareShadowGeoRenderer(EntityRendererProvider.Context context) {
        super(context, new NightmareShadowGeoModel());
        this.shadowRadius = 0.5F;
        this.withScale(MODEL_SCALE);
    }
}
