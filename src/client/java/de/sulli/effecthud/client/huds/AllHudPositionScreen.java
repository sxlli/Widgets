package de.sulli.effecthud.client.huds;

import de.sulli.effecthud.client.EffectHudConfig;
import de.sulli.effecthud.client.huds.HudTransform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Collection;
import java.util.List;

/** One drag canvas for every HUD widget. */
public final class AllHudPositionScreen extends Screen {
    private final Screen parent;
    public AllHudPositionScreen(Screen parent) { super(Component.translatable("screen.effecthud.position_all")); this.parent = parent; }
    @Override protected void init() {
        addRenderableWidget(new Preview(Type.EFFECTS));
        addRenderableWidget(new Preview(Type.HEARTS));
        addRenderableWidget(new Preview(Type.CHESTPLATE));
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose()).bounds(width / 2 - 50, height - 28, 100, 20).build());
    }
    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) { super.extractRenderState(graphics, mouseX, mouseY, delta); graphics.centeredText(font, Component.translatable("screen.effecthud.position_all_hint"), width / 2, 15, 0xFFFFFFFF); }
    @Override public void onClose() { EffectHudConfig.save(); Minecraft.getInstance().gui.setScreen(parent); }

    private enum Type { EFFECTS, HEARTS, CHESTPLATE }
    private final class Preview extends AbstractWidget {
        private final Type type;
        private int dragX, dragY;
        Preview(Type type) { super(0, 0, 1, 1, Component.translatable("screen.effecthud.position_all")); this.type = type; updateBounds(); }
        private double scale() { EffectHudConfig c = EffectHudConfig.get(); return switch (type) { case EFFECTS -> c.effectScale; case HEARTS -> c.heartScale; case CHESTPLATE -> c.chestplateScale; }; }
        private double xValue() { EffectHudConfig c = EffectHudConfig.get(); return switch (type) { case EFFECTS -> c.x; case HEARTS -> c.heartX; case CHESTPLATE -> c.chestplateX; }; }
        private double yValue() { EffectHudConfig c = EffectHudConfig.get(); return switch (type) { case EFFECTS -> c.y; case HEARTS -> c.heartY; case CHESTPLATE -> c.chestplateY; }; }
        private void setValues(double x, double y) { EffectHudConfig c = EffectHudConfig.get(); switch (type) { case EFFECTS -> { c.x = x; c.y = y; } case HEARTS -> { c.heartX = x; c.heartY = y; } case CHESTPLATE -> { c.chestplateX = x; c.chestplateY = y; } } }
        private Collection<MobEffectInstance> effects() { Minecraft mc = Minecraft.getInstance(); return mc.player == null ? List.of() : mc.player.getActiveEffects(); }
        private int baseWidth() { Minecraft mc = Minecraft.getInstance(); EffectHudConfig c = EffectHudConfig.get(); return switch (type) { case EFFECTS -> effects().isEmpty() ? mc.font.width(Component.translatable("screen.effecthud.no_effects")) : EffectHudRenderer.widthFor(mc, effects(), c); case HEARTS -> HeartHudRenderer.width(mc); case CHESTPLATE -> 21 + mc.font.width("384/528"); }; }
        private int baseHeight() { return type == Type.EFFECTS ? (effects().isEmpty() ? 12 : EffectHudRenderer.heightFor(effects(), EffectHudConfig.get())) : 18; }
        private void updateBounds() { int widgetWidth = (int) Math.ceil(baseWidth() * scale()); setPosition((int) Math.round(xValue() * AllHudPositionScreen.this.width), (int) Math.round(yValue() * AllHudPositionScreen.this.height)); setSize(widgetWidth, (int) Math.ceil(baseHeight() * scale())); }
        @Override protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
            updateBounds(); Minecraft mc = Minecraft.getInstance(); HudTransform.begin(graphics, getX(), getY(), scale());
            switch (type) {
                case EFFECTS -> { if (effects().isEmpty()) graphics.text(mc.font, Component.translatable("screen.effecthud.no_effects"), 0, 0, 0xFFFFFFFF, true); else EffectHudRenderer.renderAt(graphics, mc, effects(), 0, 0); }
                case HEARTS -> HeartHudRenderer.renderAt(graphics, mc, 0, 0);
                case CHESTPLATE -> { ItemStack stack = mc.player == null ? ItemStack.EMPTY : mc.player.getItemBySlot(EquipmentSlot.CHEST); ChestplateHudRenderer.renderAt(graphics, mc, stack.isEmpty() ? new ItemStack(Items.IRON_CHESTPLATE) : stack, 0, 0); }
            }
            HudTransform.end(graphics);
        }
        @Override public void onClick(MouseButtonEvent event, boolean doubleClick) { dragX = (int) event.x() - getX(); dragY = (int) event.y() - getY(); }
        @Override protected void onDrag(MouseButtonEvent event, double dx, double dy) { setValues(clamp((event.x() - dragX) / AllHudPositionScreen.this.width), clamp((event.y() - dragY) / AllHudPositionScreen.this.height)); updateBounds(); }
        @Override public void onRelease(MouseButtonEvent event) { EffectHudConfig.save(); }
        @Override protected void updateWidgetNarration(NarrationElementOutput output) { }
    }
    private static double clamp(double value) { return Math.max(0, Math.min(0.98, value)); }
}
