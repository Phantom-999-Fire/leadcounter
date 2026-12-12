package com.leadcounter;

import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.FoxEntity;

/**
 * Hebt Fuechse ohne Gegenstand im Maul hervor. Der Umriss (Glow) wird vom Client gezeichnet
 * und ist durch Waende sichtbar. Der Mixin in EntityMixin fragt hier pro Frame nach.
 * Da die Haupthand (Maul) per Equipment-Paket synchronisiert wird, aendert sich die Hervorhebung
 * sofort, wenn ein Fuchs etwas aufnimmt oder fallen laesst.
 */
public final class FoxHighlight {

    private FoxHighlight() {
    }

    public static boolean shouldHighlight(Entity entity) {
        LeadCounterConfig cfg = LeadCounterClient.CONFIG;
        if (!cfg.foxHighlightEnabled) return false;
        if (!(entity instanceof FoxEntity fox)) return false;
        if (fox.getWorld() == null || !fox.getWorld().isClient) return false;
        return fox.getMainHandStack().isEmpty();
    }

    /** Highlight-Farbe (RGB), mit der Intensitaet abgedunkelt. */
    public static int color() {
        LeadCounterConfig cfg = LeadCounterClient.CONFIG;
        int i = cfg.foxHighlightIntensity;
        int c = cfg.foxHighlightColor;
        int r = ((c >> 16) & 0xFF) * i / 100;
        int g = ((c >> 8) & 0xFF) * i / 100;
        int b = (c & 0xFF) * i / 100;
        return (r << 16) | (g << 8) | b;
    }
}
