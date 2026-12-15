package de.sulli.effecthud.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Adds the Configure button in Mod Menu without making Mod Menu mandatory. */
public final class EffectHudModMenuApi implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return EffectHudConfigScreen::new;
    }
}
