package com.nightmarecore.client;

import com.nightmarecore.NightmareCore;
import com.nightmarecore.entity.NightmareEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * Renders the Crimson Flesh Organism's emissive pustules on top of the base
 * texture. The supplied _e texture already contains only the glowing pixels
 * (0 alpha everywhere else), so it can be used directly as an emissive layer.
 */
public class NightmareHeartGlowLayer extends AutoGlowingGeoLayer<NightmareEntity> {

    private static final ResourceLocation EMISSIVE =
            new ResourceLocation(NightmareCore.MOD_ID, "textures/entity/nightmare_heart_e.png");

    public NightmareHeartGlowLayer(NightmareHeartGeoRenderer renderer) {
        super(renderer);
    }

    @Override
    protected RenderType getRenderType(NightmareEntity animatable) {
        return RenderType.eyes(EMISSIVE);
    }
}
