package de.sulli.effecthud.client.huds;

import net.minecraft.client.gui.GuiGraphicsExtractor;

final class HudTransform {
    private HudTransform() { }

    static void begin(GuiGraphicsExtractor graphics, int x, int y, double scale) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale((float) scale, (float) scale);
    }

    static void end(GuiGraphicsExtractor graphics) {
        graphics.pose().popMatrix();
    }
}
