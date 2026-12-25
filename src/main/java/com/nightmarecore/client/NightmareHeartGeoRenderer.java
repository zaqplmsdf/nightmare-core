package com.nightmarecore.client;

import com.nightmarecore.entity.NightmareEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * Renderer for the Heart variant (梦魇之心), driven by the Crimson Flesh
 * Organism model and its idle/emissive textures.
 */
public class NightmareHeartGeoRenderer extends GeoEntityRenderer<NightmareEntity> {

    public NightmareHeartGeoRenderer(EntityRendererProvider.Context context) {
        super(context, new NightmareHeartGeoModel());
        this.shadowRadius = 0.6F;
        this.addRenderLayer(new NightmareHeartGlowLayer(this));
    }
}
