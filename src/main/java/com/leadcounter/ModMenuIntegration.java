package com.leadcounter;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Oeffnet die Einstellungen ueber den Mod-Menue-Button. Laeuft nur, wenn Mod Menu installiert ist. */
public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return LeadCounterConfigScreen::new;
    }
}
