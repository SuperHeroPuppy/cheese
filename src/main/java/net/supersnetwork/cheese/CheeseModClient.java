package net.supersnetwork.cheese;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.RenderLayer;
import net.supersnetwork.cheese.client.KegBarrelScreen;

public class CheeseModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlock(CheeseMod.CHEESE_WHEEL, RenderLayer.getCutout());
        BlockRenderLayerMap.INSTANCE.putBlock(CheeseMod.KEG_BARREL, RenderLayer.getCutout());
        HandledScreens.register(CheeseMod.KEG_BARREL_SCREEN, KegBarrelScreen::new);
    }
}
