package de.sulli.effecthud.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Hex colour editor. Values update live only when they are valid six-digit hex colours. */
public final class EffectHudStyleScreen extends Screen {
    private final Screen parent;
    private EditBox name;
    private EditBox level;
    private EditBox timer;
    private Target selected = Target.NAME;
    private ColorPicker picker;

    public EffectHudStyleScreen(Screen parent) { super(Component.translatable("screen.effecthud.style")); this.parent = parent; }

    @Override protected void init() {
        int x = this.width / 2 - 50;
        name = hexBox(x, 48, "screen.effecthud.name_color", EffectHudConfig.get().nameColor, value -> EffectHudConfig.get().nameColor = value);
        level = hexBox(x, 76, "screen.effecthud.level_color", EffectHudConfig.get().levelColor, value -> EffectHudConfig.get().levelColor = value);
        timer = hexBox(x, 104, "screen.effecthud.timer_color", EffectHudConfig.get().timerColor, value -> EffectHudConfig.get().timerColor = value);
        addRenderableWidget(Button.builder(pickerLabel(), button -> { selected = selected.next(); picker.load(selectedColor()); button.setMessage(pickerLabel()); })
                .bounds(this.width / 2 - 100, 132, 200, 20).build());
        picker = addRenderableWidget(new ColorPicker(this.width / 2 - 70, 158));
        picker.load(selectedColor());
        addRenderableWidget(Button.builder(timerBoldLabel(), button -> { EffectHudConfig.get().timerBold = !EffectHudConfig.get().timerBold; button.setMessage(timerBoldLabel()); })
                .bounds(this.width / 2 - 100, 264, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose()).bounds(this.width / 2 - 50, this.height - 28, 100, 20).build());
    }

    private EditBox hexBox(int x, int y, String label, int value, IntSetter setter) {
        EditBox box = new EditBox(this.font, x, y, 100, 20, Component.translatable(label));
        box.setValue(String.format("#%06X", value & 0xFFFFFF));
        box.setMaxLength(7);
        box.setResponder(text -> parseHex(text, setter));
        addRenderableWidget(box);
        return box;
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.centeredText(this.font, this.title, this.width / 2, 18, 0xFFFFFFFF);
        label(graphics, "screen.effecthud.name_color", 48);
        label(graphics, "screen.effecthud.level_color", 76);
        label(graphics, "screen.effecthud.timer_color", 104);
        colorPreview(graphics, name.getValue(), 48);
        colorPreview(graphics, level.getValue(), 76);
        colorPreview(graphics, timer.getValue(), 104);
    }

    private void label(GuiGraphicsExtractor graphics, String key, int y) { graphics.text(this.font, Component.translatable(key), this.width / 2 - 155, y + 6, 0xFFFFFFFF, true); }
    private void colorPreview(GuiGraphicsExtractor graphics, String hex, int y) {
        int color = previewColor(hex);
        int x = this.width / 2 + 56;
        graphics.fill(x - 1, y - 1, x + 21, y + 21, 0xFFFFFFFF);
        graphics.fill(x, y, x + 20, y + 20, color);
    }
    private Component timerBoldLabel() { return Component.translatable("screen.effecthud.timer_bold").append(": ").append(Component.translatable(EffectHudConfig.get().timerBold ? "options.on" : "options.off")); }
    private Component pickerLabel() { return Component.translatable("screen.effecthud.picker_for", Component.translatable(selected.translationKey)); }
    private static void parseHex(String text, IntSetter setter) { String hex = text.startsWith("#") ? text.substring(1) : text; if (hex.matches("[0-9a-fA-F]{6}")) setter.set(0xFF000000 | Integer.parseInt(hex, 16)); }
    private static int previewColor(String text) { String hex = text.startsWith("#") ? text.substring(1) : text; return hex.matches("[0-9a-fA-F]{6}") ? 0xFF000000 | Integer.parseInt(hex, 16) : 0xFF555555; }
    private int selectedColor() { return switch (selected) { case NAME -> EffectHudConfig.get().nameColor; case LEVEL -> EffectHudConfig.get().levelColor; case TIMER -> EffectHudConfig.get().timerColor; }; }
    private void setSelectedColor(int color) {
        switch (selected) { case NAME -> name.setValue(hex(color)); case LEVEL -> level.setValue(hex(color)); case TIMER -> timer.setValue(hex(color)); }
    }
    private static String hex(int color) { return String.format("#%06X", color & 0xFFFFFF); }
    @Override public void onClose() { EffectHudConfig.save(); Minecraft.getInstance().gui.setScreen(parent); }
    @FunctionalInterface private interface IntSetter { void set(int value); }

    private enum Target {
        NAME("screen.effecthud.name_color"), LEVEL("screen.effecthud.level_color"), TIMER("screen.effecthud.timer_color");
        final String translationKey;
        Target(String translationKey) { this.translationKey = translationKey; }
        Target next() { return values()[(ordinal() + 1) % values().length]; }
    }

    /** Saturation/value field plus hue strip: a fully interactive in-game hex colour chooser. */
    private final class ColorPicker extends AbstractWidget {
        private static final int SIZE = 120;
        private float hue;
        private float saturation;
        private float value;
        ColorPicker(int x, int y) { super(x, y, SIZE + 16, SIZE, Component.translatable("screen.effecthud.color_picker")); }
        void load(int color) {
            float[] hsv = rgbToHsv(color);
            hue = hsv[0]; saturation = hsv[1]; value = hsv[2];
        }
        @Override protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
            for (int x = 0; x < SIZE; x++) {
                int top = hsvToArgb(hue, x / (float) (SIZE - 1), 1.0f);
                int bottom = hsvToArgb(hue, x / (float) (SIZE - 1), 0.0f);
                g.fillGradient(getX() + x, getY(), getX() + x + 1, getY() + SIZE, top, bottom);
            }
            for (int y = 0; y < SIZE; y++) g.fill(getX() + SIZE + 4, getY() + y, getX() + SIZE + 14, getY() + y + 1, hsvToArgb(y / (float) (SIZE - 1), 1, 1));
            int sx = getX() + Math.round(saturation * (SIZE - 1));
            int sy = getY() + Math.round((1 - value) * (SIZE - 1));
            g.outline(sx - 2, sy - 2, 5, 5, 0xFFFFFFFF);
            int hy = getY() + Math.round(hue * (SIZE - 1));
            g.outline(getX() + SIZE + 2, hy - 2, 14, 5, 0xFFFFFFFF);
        }
        @Override public void onClick(MouseButtonEvent event, boolean doubleClick) { update(event); }
        @Override protected void onDrag(MouseButtonEvent event, double dx, double dy) { update(event); }
        private void update(MouseButtonEvent event) {
            double localX = event.x() - getX(), localY = event.y() - getY();
            if (localX < SIZE) { saturation = clamp((float) localX); value = 1 - clamp((float) localY); }
            else { hue = clamp((float) localY); }
            setSelectedColor(hsvToArgb(hue, saturation, value));
        }
        @Override protected void updateWidgetNarration(NarrationElementOutput output) { }
        private float clamp(float coordinate) { return Math.max(0, Math.min(1, coordinate / (SIZE - 1))); }
    }

    private static int hsvToArgb(float h, float s, float v) {
        float c = v * s, x = c * (1 - Math.abs((h * 6) % 2 - 1)), m = v - c;
        float r = 0, g = 0, b = 0;
        switch ((int) (h * 6) % 6) { case 0 -> { r = c; g = x; } case 1 -> { r = x; g = c; } case 2 -> { g = c; b = x; } case 3 -> { g = x; b = c; } case 4 -> { r = x; b = c; } case 5 -> { r = c; b = x; } }
        return 0xFF000000 | ((int) ((r + m) * 255) << 16) | ((int) ((g + m) * 255) << 8) | (int) ((b + m) * 255);
    }
    private static float[] rgbToHsv(int color) {
        float r = ((color >> 16) & 255) / 255f, g = ((color >> 8) & 255) / 255f, b = (color & 255) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), delta = max - min;
        float hue = delta == 0 ? 0 : max == r ? ((g - b) / delta + 6) % 6 : max == g ? (b - r) / delta + 2 : (r - g) / delta + 4;
        return new float[] { hue / 6, max == 0 ? 0 : delta / max, max };
    }
}
