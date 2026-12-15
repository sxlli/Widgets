package de.sulli.effecthud.client;

import com.mojang.blaze3d.platform.InputConstants;
import de.sulli.effecthud.client.huds.ChestplateHudRenderer;
import de.sulli.effecthud.client.huds.EffectHudRenderer;
import de.sulli.effecthud.client.huds.HeartHudRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class EffectHudClient implements ClientModInitializer {
    public static final String MOD_ID = "effecthud";
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(id("general"));
    private static KeyMapping openEditorKey;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitializeClient() {
        EffectHudConfig.load();

        // Our HUD replaces this element, avoiding a second vanilla effect panel.
        HudElementRegistry.removeElement(VanillaHudElements.MOB_EFFECTS);

        openEditorKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.effecthud.open_editor", InputConstants.Type.KEYBOARD, InputConstants.KEY_F8, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openEditorKey.consumeClick()) {
                client.gui.setScreen(new EffectHudConfigScreen(null));
            }
        });

        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, id("effects"), EffectHudRenderer::render);
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, id("hearts"), HeartHudRenderer::render);
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, id("chestplate"), ChestplateHudRenderer::render);
    }
}
