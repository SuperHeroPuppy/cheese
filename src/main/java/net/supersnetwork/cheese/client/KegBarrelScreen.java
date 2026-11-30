package net.supersnetwork.cheese.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.supersnetwork.cheese.CheeseMod;
import net.supersnetwork.cheese.screen.KegBarrelScreenHandler;

public class KegBarrelScreen extends HandledScreen<KegBarrelScreenHandler> {
    private static final Identifier BACKGROUND = CheeseMod.id("textures/screens/keg_barrel_gui.png");
    private static final Identifier BUCKET = CheeseMod.id("textures/screens/bucket_placeholder.png");
    private static final Identifier ARROW = CheeseMod.id("textures/screens/arrow_placeholder.png");
    private static final Identifier CLOCK = CheeseMod.id("textures/screens/clock_placeholder.png");
    private static final Identifier HEAT = CheeseMod.id("textures/screens/heated_placeholder.png");

    public KegBarrelScreen(KegBarrelScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        backgroundWidth = 176;
        backgroundHeight = 166;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        drawMouseoverTooltip(context, mouseX, mouseY);
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, 0, 0, 176, 166, 176, 166);
        if (!handler.getSlot(0).hasStack()) {
            context.drawTexture(RenderPipelines.GUI_TEXTURED, BUCKET, x + 49, y + 26, 0, 0, 16, 16, 16, 16);
        }
        // Frame 0 is an unused blank face. Frame 1 is the idle face; frames 2-9
        // divide an active cycle into eight equal time intervals.
        int progress = handler.progress();
        int maxProgress = handler.maxProgress();
        int stage = progress > 0 && maxProgress > 0
                ? 2 + Math.min(7, (progress - 1) * 8 / maxProgress)
                : 1;
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CLOCK, x + 74, y + 43, 0, stage * 23, 23, 23, 23, 230);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, ARROW, x + 75, y + 26, 0, 0, 22, 15, 22, 15);
        // The sprite is ordered: unheated, normal heat, soul heat.
        int heatFrame = handler.heated() ? (handler.soul() ? 2 : 1) : 0;
        context.drawTexture(RenderPipelines.GUI_TEXTURED, HEAT, x + 49, y + 47, 0, heatFrame * 14, 16, 14, 16, 42);
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        // The original interface uses icons instead of text labels.
    }
}
