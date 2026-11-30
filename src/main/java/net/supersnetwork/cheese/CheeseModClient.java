package net.supersnetwork.cheese;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.BlockRenderLayer;
import net.supersnetwork.cheese.client.KegBarrelScreen;

public class CheeseModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.putBlock(CheeseMod.CHEESE_WHEEL, BlockRenderLayer.CUTOUT);
        BlockRenderLayerMap.putBlock(CheeseMod.KEG_BARREL, BlockRenderLayer.CUTOUT);
        HandledScreens.register(CheeseMod.KEG_BARREL_SCREEN, KegBarrelScreen::new);
    }
}
