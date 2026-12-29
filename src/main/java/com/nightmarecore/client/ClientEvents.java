package com.nightmarecore.client;

import com.nightmarecore.NightmareCore;
import com.nightmarecore.registry.ModBlocks;
import com.nightmarecore.registry.ModEntities;
import com.nightmarecore.registry.ModMenuTypes;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = NightmareCore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEvents {

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // Every Nightmare variant now uses its own GeckoLib renderer.
        event.registerEntityRenderer(ModEntities.RIFT_NIGHTMARE.get(), NightmareEyeGeoRenderer::new);
        event.registerEntityRenderer(ModEntities.ASHEN_NIGHTMARE.get(), NightmareSkullGeoRenderer::new);
        event.registerEntityRenderer(ModEntities.TIDAL_NIGHTMARE.get(), NightmareHeartGeoRenderer::new);
        event.registerEntityRenderer(ModEntities.VIGIL_NIGHTMARE.get(), NightmareShadowGeoRenderer::new);
        event.registerEntityRenderer(ModEntities.HOLLOW_NIGHTMARE.get(), NightmareHandGeoRenderer::new);
        event.registerEntityRenderer(ModEntities.NIGHTMARE_PROJECTILE.get(), NightmareProjectileRenderer::new);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenuTypes.NIGHTMARE_FORGE.get(), NightmareForgeScreen::new);
            MenuScreens.register(ModMenuTypes.FINAL_FRUIT.get(), FinalFruitScreen::new);
            // The Nightmare Altar model (converted from 梦魇祭坛.bbmodel) uses
            // a cut-out 64x64 texture, so it must not use the opaque solid layer.
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.NIGHTMARE_FORGE.get(), RenderType.cutout());
        });
    }

    private ClientEvents() {
    }
}
