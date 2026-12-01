package net.supersnetwork.cheese.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.supersnetwork.cheese.CheeseMod;
import net.supersnetwork.cheese.keg.KegHeatTypes;
import net.supersnetwork.cheese.screen.KegBarrelScreenHandler;

public class KegBarrelScreen extends HandledScreen<KegBarrelScreenHandler> {
    private static final Identifier BACKGROUND = CheeseMod.id("textures/screens/keg_barrel_gui.png");
    private static final Identifier BUCKET = CheeseMod.id("textures/screens/bucket_placeholder.png");
    private static final Identifier ARROW = CheeseMod.id("textures/screens/arrow_placeholder.png");
    private static final Identifier[] CLOCK = new Identifier[65];
    private static final Identifier NO_HEAT = CheeseMod.id("textures/screens/heated_placeholder.png");

    static {
        for (int frame = 0; frame < CLOCK.length; frame++) {
            CLOCK[frame] = CheeseMod.id("textures/screens/clock/clock_" + frame + ".png");
        }
    }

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
        int progress = handler.progress();
        int maxProgress = handler.maxProgress();
        int stage = progress > 0 && maxProgress > 0
                ? 1 + (int) Math.min(63, ((long) progress - 1) * 64 / maxProgress)
                : 0;
        context.drawTexture(RenderPipelines.GUI_TEXTURED, CLOCK[stage], x + 74, y + 43, 0, 0, 23, 23, 23, 23);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, ARROW, x + 75, y + 26, 0, 0, 22, 15, 22, 15);
        drawProgressArrow(context, progress, maxProgress);
        KegHeatTypes.HeatType heat = handler.heatType();
        context.drawTexture(RenderPipelines.GUI_TEXTURED, heat == null ? NO_HEAT : heat.texture(),
                x + 49, y + 47, 0, 0, 16, 14, 16, 14);
    }

    private void drawProgressArrow(DrawContext context, int progress, int maxProgress) {
        if (progress <= 0 || maxProgress <= 0) return;
        int width = (int) Math.min(22, ((long) progress * 22 + maxProgress - 1) / maxProgress);
        // Match the opaque pixels of arrow_placeholder.png so the bright fill
        // follows the arrowhead instead of drawing a rectangle over the GUI.
        for (int row = 0; row < 15; row++) {
            int left = row >= 6 && row <= 8 ? 0 : 14;
            int right = Math.min(width, 22 - Math.abs(row - 7));
            if (right > left) context.fill(x + 75 + left, y + 26 + row,
                    x + 75 + right, y + 27 + row, 0xFFF5F5F5);
        }
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        // The original interface uses icons instead of text labels.
    }
}
