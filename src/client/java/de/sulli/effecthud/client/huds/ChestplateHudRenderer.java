package de.sulli.effecthud.client.huds;

import de.sulli.effecthud.client.EffectHudConfig;
import de.sulli.effecthud.client.huds.HudTransform;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/** Shows the currently equipped chestplate and its remaining durability. */
public final class ChestplateHudRenderer {
    private ChestplateHudRenderer() { }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.gui.hud.isHidden() || !EffectHudConfig.get().showChestplateHud) return;
        ItemStack chestplate = minecraft.player.getItemBySlot(EquipmentSlot.CHEST);
        if (chestplate.isEmpty()) return;
        EffectHudConfig config = EffectHudConfig.get();
        HudTransform.begin(graphics, (int) Math.round(config.chestplateX * graphics.guiWidth()), (int) Math.round(config.chestplateY * graphics.guiHeight()), config.chestplateScale);
        renderAt(graphics, minecraft, chestplate, 0, 0);
        HudTransform.end(graphics);
    }

    static void renderAt(GuiGraphicsExtractor graphics, Minecraft minecraft, ItemStack chestplate, int x, int y) {
        graphics.item(chestplate, x, y);
        String durability = chestplate.isDamageableItem() ? (chestplate.getMaxDamage() - chestplate.getDamageValue()) + "" : "∞";
        graphics.text(minecraft.font, Component.literal(durability), x + 21, y + 4, durabilityColor(chestplate), true);
    }

    private static int durabilityColor(ItemStack stack) {
        if (!stack.isDamageableItem()) return 0xFFFFFFFF;
        double fraction = (double) (stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage();
        return fraction > 0.5 ? 0xFF55FF55 : fraction > 0.2 ? 0xFFFFFF55 : 0xFFFF5555;
    }
}
