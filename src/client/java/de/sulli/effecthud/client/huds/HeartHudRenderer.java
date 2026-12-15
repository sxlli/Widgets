package de.sulli.effecthud.client.huds;

import java.util.Locale;

import de.sulli.effecthud.client.EffectHudConfig;
import de.sulli.effecthud.client.huds.HudTransform;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Displays heart count (not raw HP) in half-heart steps, including yellow absorption hearts. */
public final class HeartHudRenderer {
    private static final Identifier HEART = Identifier.withDefaultNamespace("hud/heart/full");
    private static final Identifier ABSORBING_HEART = Identifier.withDefaultNamespace("hud/heart/absorbing_full");

    private HeartHudRenderer() { }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gui.hud.isHidden() || !EffectHudConfig.get().showHeartHud) return;
        EffectHudConfig config = EffectHudConfig.get();
        int x = (int) Math.round(config.heartX * graphics.guiWidth());
        int y = (int) Math.round(config.heartY * graphics.guiHeight());
        HudTransform.begin(graphics, x, y, config.heartScale);
        renderAt(graphics, minecraft, 0, 0);
        HudTransform.end(graphics);
    }

    /** HP -> Herzen, auf halbe Herzen aufgerundet (1 HP = 0,5 Herz). */
    private static double toHearts(float hp) {
        return Math.ceil(hp) / 2.0;
    }

    /** Ganze Zahl ohne Komma, sonst mit einer Nachkommastelle (Komma als Trenner). */
    private static String format(double hearts) {
        if (hearts == Math.floor(hearts)) {
            return String.valueOf((long) hearts);
        }
        return String.format(Locale.GERMANY, "%.1f", hearts);
    }

    static void renderAt(GuiGraphicsExtractor graphics, Minecraft minecraft, int x, int y) {
        String normalText = format(toHearts(minecraft.player.getHealth()));
        double extraHearts = toHearts(minecraft.player.getAbsorptionAmount());

        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HEART, x, y, 9, 9);
        graphics.text(minecraft.font, Component.literal(normalText), x + 13, y, 0xFFFF5555, true);

        if (extraHearts > 0) {
            String extraText = "+" + format(extraHearts);
            int baseWidth = minecraft.font.width(normalText);
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ABSORBING_HEART, x + 18 + baseWidth, y, 9, 9);
            graphics.text(minecraft.font, Component.literal(extraText), x + 30 + baseWidth, y, 0xFFFFD75A, true);
        }
    }

    static int width(Minecraft minecraft) {
        String normalText = format(toHearts(minecraft.player.getHealth()));
        double extraHearts = toHearts(minecraft.player.getAbsorptionAmount());
        int width = 13 + minecraft.font.width(normalText);
        if (extraHearts > 0) {
            width += 17 + minecraft.font.width("+" + format(extraHearts));
        }
        return width;
    }
}