package com.nightmarecore.client;

import com.nightmarecore.entity.NightmareEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * Renderer for the Shadow variant (梦魇之影).
 *
 * <p>The supplied model is ~3.54 blocks tall; it is scaled to 0.55 so the
 * visible figure (~1.95 blocks) matches the vanilla zombie-sized hitbox.
 */
public class NightmareShadowGeoRenderer extends GeoEntityRenderer<NightmareEntity> {

    private static final float MODEL_SCALE = 0.55F;

    public NightmareShadowGeoRenderer(EntityRendererProvider.Context context) {
        super(context, new NightmareShadowGeoModel());
        this.shadowRadius = 0.5F;
        this.withScale(MODEL_SCALE);
    }
}
