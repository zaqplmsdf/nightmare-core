package com.nightmarecore.client;

import com.nightmarecore.entity.NightmareEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * Renderer for the Hand variant (梦魇之手), driven by the crawling severed
 * hand model. The model is rendered at its exported 1:1 scale.
 */
public class NightmareHandGeoRenderer extends GeoEntityRenderer<NightmareEntity> {

    public NightmareHandGeoRenderer(EntityRendererProvider.Context context) {
        super(context, new NightmareHandGeoModel());
        this.shadowRadius = 0.5F;
    }
}
