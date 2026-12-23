package com.nightmarecore.client;

import com.nightmarecore.entity.NightmareEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * Renderer for the Skull variant (梦魇之颅), driven by the Parasitic Pod model.
 */
public class NightmareSkullGeoRenderer extends GeoEntityRenderer<NightmareEntity> {

    public NightmareSkullGeoRenderer(EntityRendererProvider.Context context) {
        super(context, new NightmareSkullGeoModel());
        this.shadowRadius = 0.6F;
    }
}
