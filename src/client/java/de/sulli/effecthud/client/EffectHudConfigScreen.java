package de.sulli.effecthud.client;

import de.sulli.effecthud.client.huds.AllHudPositionScreen;
import de.sulli.effecthud.client.huds.HudWidgetsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Small, focused configuration page. Detailed colour editing lives on its own page. */
public final class EffectHudConfigScreen extends Screen {
    private final Screen parent;
    public EffectHudConfigScreen(Screen parent) { super(Component.translatable("screen.effecthud.title")); this.parent = parent; }
    @Override protected void init() {
        int x = this.width / 2 - 100, y = 42;
        addRenderableWidget(toggle(x, y, "screen.effecthud.name", () -> EffectHudConfig.get().showName, value -> EffectHudConfig.get().showName = value)); y += 24;
        addRenderableWidget(toggle(x, y, "screen.effecthud.level", () -> EffectHudConfig.get().showLevel, value -> EffectHudConfig.get().showLevel = value)); y += 24;
        addRenderableWidget(toggle(x, y, "screen.effecthud.timer", () -> EffectHudConfig.get().showTimer, value -> EffectHudConfig.get().showTimer = value)); y += 24;
        addRenderableWidget(toggle(x, y, "screen.effecthud.icons", () -> EffectHudConfig.get().showIcons, value -> EffectHudConfig.get().showIcons = value)); y += 30;
        addRenderableWidget(Button.builder(Component.translatable("screen.effecthud.style"), button -> Minecraft.getInstance().gui.setScreen(new EffectHudStyleScreen(this))).bounds(x, y, 200, 20).build()); y += 24;
        addRenderableWidget(Button.builder(Component.translatable("screen.effecthud.widgets"), button -> Minecraft.getInstance().gui.setScreen(new HudWidgetsScreen(this))).bounds(x, y, 200, 20).build()); y += 24;
        addRenderableWidget(Button.builder(Component.translatable("screen.effecthud.position_all"), button -> Minecraft.getInstance().gui.setScreen(new AllHudPositionScreen(this))).bounds(x, y, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose()).bounds(x, this.height - 28, 200, 20).build());
    }
    private Button toggle(int x, int y, String key, BoolGetter getter, BoolSetter setter) { return Button.builder(label(key, getter.get()), button -> { setter.set(!getter.get()); button.setMessage(label(key, getter.get())); }).bounds(x, y, 200, 20).build(); }
    private Component label(String key, boolean value) { return Component.translatable(key).append(": ").append(Component.translatable(value ? "options.on" : "options.off")); }
    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) { super.extractRenderState(graphics, mouseX, mouseY, delta); graphics.centeredText(this.font, this.title, this.width / 2, 15, 0xFFFFFFFF); }
    @Override public void onClose() { EffectHudConfig.save(); Minecraft.getInstance().gui.setScreen(parent); }
    @FunctionalInterface private interface BoolGetter { boolean get(); }
    @FunctionalInterface private interface BoolSetter { void set(boolean value); }
}
