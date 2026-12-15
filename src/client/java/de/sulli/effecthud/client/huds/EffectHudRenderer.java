package de.sulli.effecthud.client.huds;

import de.sulli.effecthud.client.EffectHudConfig;
import de.sulli.effecthud.client.huds.HudTransform;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Collection;

public final class EffectHudRenderer {
    private static final int LINE_HEIGHT = 12;

    private EffectHudRenderer() { }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gui.hud.isHidden()) return;

        Collection<MobEffectInstance> effects = minecraft.player.getActiveEffects();
        if (effects.isEmpty()) return;

        EffectHudConfig config = EffectHudConfig.get();
        HudTransform.begin(graphics, (int) Math.round(config.x * graphics.guiWidth()), (int) Math.round(config.y * graphics.guiHeight()), config.effectScale);
        renderAt(graphics, minecraft, effects, 0, 0);
        HudTransform.end(graphics);
    }

    static void renderAt(GuiGraphicsExtractor graphics, Minecraft minecraft, Collection<MobEffectInstance> effects, int x, int y) {
        EffectHudConfig config = EffectHudConfig.get();
        int widest = widthFor(minecraft, effects, config);
        if (config.rightAligned) x -= widest;
        int rowY = y;
        for (MobEffectInstance effect : effects) {
            int effectColor = 0xFF000000 | effect.getEffect().value().getColor();
            int accentColor = config.useEffectColors ? effectColor : config.accentColor;
            int height = rowHeight(config);
            graphics.fill(x, rowY, x + 2, rowY + height - 2, accentColor);
            int textX = x + 5;
            if (config.showIcons) {
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, effectIcon(effect), textX, rowY + (height - 16) / 2, 16, 16);
                textX += 19;
            }
            Component name = nameFor(effect, config);
            Component level = levelFor(effect, config);
            int nameColor = config.useEffectColors ? effectColor : config.nameColor;
            int levelColor = config.useEffectColors ? effectColor : config.levelColor;
            graphics.text(minecraft.font, name, textX, rowY, nameColor, true);
            if (!name.getString().isEmpty() && !level.getString().isEmpty()) textX += minecraft.font.width(name) + minecraft.font.width(" ");
            graphics.text(minecraft.font, level, textX, rowY, levelColor, true);
            if (config.showTimer) {
                Component timer = Component.literal(formatDuration(effect));
                if (config.timerBold) timer = timer.copy().withStyle(style -> style.withBold(true));
                graphics.text(minecraft.font, timer, config.showIcons ? x + 24 : x + 5, rowY + LINE_HEIGHT, config.useEffectColors ? effectColor : config.timerColor, true);
            }
            rowY += height;
        }
    }

    static int widthFor(Minecraft minecraft, Collection<MobEffectInstance> effects, EffectHudConfig config) {
        int widest = 0;
        for (MobEffectInstance effect : effects) widest = Math.max(widest, rowWidth(minecraft, effect, config));
        return widest;
    }

    static int heightFor(Collection<MobEffectInstance> effects, EffectHudConfig config) {
        return effects.size() * rowHeight(config);
    }

    private static Component nameFor(MobEffectInstance effect, EffectHudConfig config) { return config.showName ? effect.getEffect().value().getDisplayName() : Component.empty(); }
    private static Component levelFor(MobEffectInstance effect, EffectHudConfig config) { return config.showLevel ? Component.translatable("enchantment.level." + (effect.getAmplifier() + 1)) : Component.empty(); }

    private static int rowWidth(Minecraft minecraft, MobEffectInstance effect, EffectHudConfig config) {
        int width = minecraft.font.width(nameFor(effect, config)) + minecraft.font.width(levelFor(effect, config));
        if (config.showName && config.showLevel) width += minecraft.font.width(" ");
        if (config.showTimer) {
            Component timer = Component.literal(formatDuration(effect));
            if (config.timerBold) timer = timer.copy().withStyle(style -> style.withBold(true));
            width = Math.max(width, minecraft.font.width(timer));
        }
        return width + (config.showIcons ? 22 : 0);
    }

    private static int rowHeight(EffectHudConfig config) {
        return config.showTimer ? LINE_HEIGHT * 2 : LINE_HEIGHT;
    }

    private static String formatDuration(MobEffectInstance effect) {
        if (effect.isInfiniteDuration()) return "∞";
        int seconds = Math.max(0, effect.getDuration() / 20);
        return "%d:%02d".formatted(seconds / 60, seconds % 60);
    }

    private static Identifier effectIcon(MobEffectInstance effect) {
        return effect.getEffect().unwrapKey()
                .map(key -> key.identifier().withPrefix("mob_effect/"))
                .orElse(Identifier.withDefaultNamespace("missingno"));
    }

}
