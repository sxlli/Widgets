package de.sulli.effecthud.client.huds;

import de.sulli.effecthud.client.EffectHudConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Controls visibility and scale for each HUD widget. */
public final class HudWidgetsScreen extends Screen {
    private final Screen parent;

    public HudWidgetsScreen(Screen parent) { super(Component.translatable("screen.effecthud.widgets")); this.parent = parent; }

    @Override protected void init() {
        int left = this.width / 2 - 100;
        addRenderableWidget(toggle(left, 42, "screen.effecthud.hearts", () -> EffectHudConfig.get().showHeartHud, value -> EffectHudConfig.get().showHeartHud = value));
        addRenderableWidget(toggle(left, 66, "screen.effecthud.chestplate", () -> EffectHudConfig.get().showChestplateHud, value -> EffectHudConfig.get().showChestplateHud = value));
        scaleRow(98, "screen.effecthud.effect_scale", () -> EffectHudConfig.get().effectScale, value -> EffectHudConfig.get().effectScale = value);
        scaleRow(126, "screen.effecthud.heart_scale", () -> EffectHudConfig.get().heartScale, value -> EffectHudConfig.get().heartScale = value);
        scaleRow(154, "screen.effecthud.chestplate_scale", () -> EffectHudConfig.get().chestplateScale, value -> EffectHudConfig.get().chestplateScale = value);
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose()).bounds(left, this.height - 28, 200, 20).build());
    }

    private void scaleRow(int y, String label, DoubleGetter getter, DoubleSetter setter) {
        int center = this.width / 2;
        addRenderableWidget(Button.builder(Component.literal("−"), button -> { setter.set(clamp(getter.get() - 0.1)); refresh(); }).bounds(center - 100, y, 28, 20).build());
        addRenderableWidget(Button.builder(scaleLabel(label, getter.get()), button -> { setter.set(1.0); refresh(); }).bounds(center - 68, y, 136, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> { setter.set(clamp(getter.get() + 0.1)); refresh(); }).bounds(center + 72, y, 28, 20).build());
    }

    private Button toggle(int x, int y, String key, BoolGetter getter, BoolSetter setter) {
        return Button.builder(toggleLabel(key, getter.get()), button -> { setter.set(!getter.get()); button.setMessage(toggleLabel(key, getter.get())); }).bounds(x, y, 200, 20).build();
    }
    private Component toggleLabel(String key, boolean value) { return Component.translatable(key).append(": ").append(Component.translatable(value ? "options.on" : "options.off")); }
    private Component scaleLabel(String key, double scale) { return Component.translatable(key).append(": ").append("%.0f%%".formatted(scale * 100)); }
    private void refresh() { Minecraft.getInstance().gui.setScreen(new HudWidgetsScreen(parent)); }
    private static double clamp(double value) { return Math.max(0.5, Math.min(3.0, value)); }
    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) { super.extractRenderState(graphics, mouseX, mouseY, delta); graphics.centeredText(this.font, this.title, this.width / 2, 15, 0xFFFFFFFF); }
    @Override public void onClose() { EffectHudConfig.save(); Minecraft.getInstance().gui.setScreen(parent); }
    @FunctionalInterface private interface BoolGetter { boolean get(); }
    @FunctionalInterface private interface BoolSetter { void set(boolean value); }
    @FunctionalInterface private interface DoubleGetter { double get(); }
    @FunctionalInterface private interface DoubleSetter { void set(double value); }
}
