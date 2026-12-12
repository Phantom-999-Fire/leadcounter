package com.leadcounter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Einstellungen, gespeichert in config/leadcounter.json. */
public class LeadCounterConfig {

    private static final Logger LOG = LoggerFactory.getLogger("leadcounter");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("leadcounter.json");

    public enum Anchor {
        TOP_LEFT, TOP_CENTER, TOP_RIGHT,
        MIDDLE_LEFT, MIDDLE_RIGHT,
        BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT;

        public Anchor next() {
            Anchor[] v = values();
            return v[(ordinal() + 1) % v.length];
        }
    }

    public boolean enabled = true;
    public boolean hideWhenZero = true;
    public Anchor anchor = Anchor.TOP_LEFT;
    public int offsetX = 6;
    public int offsetY = 6;
    public int textColor = 0xFFFFFF; // RGB
    public int textOpacity = 100;    // Prozent
    public int scale = 100;          // Prozent
    public int backgroundOpacity = 0; // Prozent, schwarzer Hintergrund

    // Fox-Hervorhebung (unabhaengig vom Lead Counter)
    public boolean foxHighlightEnabled = false;
    public int foxHighlightColor = 0x55FFFF; // RGB
    public int foxHighlightIntensity = 100;  // Prozent, skaliert die Farbhelligkeit

    public void sanitize() {
        if (anchor == null) anchor = Anchor.TOP_LEFT;
        offsetX = clamp(offsetX, -500, 500);
        offsetY = clamp(offsetY, -500, 500);
        textColor &= 0xFFFFFF;
        textOpacity = clamp(textOpacity, 5, 100);
        scale = clamp(scale, 50, 200);
        backgroundOpacity = clamp(backgroundOpacity, 0, 100);
        foxHighlightColor &= 0xFFFFFF;
        foxHighlightIntensity = clamp(foxHighlightIntensity, 20, 100);
    }

    public static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    public static LeadCounterConfig load() {
        LeadCounterConfig cfg = null;
        if (Files.exists(PATH)) {
            try {
                cfg = GSON.fromJson(Files.readString(PATH), LeadCounterConfig.class);
            } catch (IOException | RuntimeException e) {
                LOG.warn("leadcounter.json konnte nicht gelesen werden, nutze Standardwerte", e);
            }
        }
        if (cfg == null) cfg = new LeadCounterConfig();
        cfg.sanitize();
        return cfg;
    }

    public void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(this));
        } catch (IOException e) {
            LOG.warn("leadcounter.json konnte nicht gespeichert werden", e);
        }
    }
}
