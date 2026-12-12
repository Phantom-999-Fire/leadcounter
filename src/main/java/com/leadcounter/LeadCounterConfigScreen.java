package com.leadcounter;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class LeadCounterConfigScreen extends Screen {

    private static final int[] TEXT_COLORS = {0xFFFFFF, 0xFFD700, 0xC4CAD3, 0x55FF55, 0x55FFFF, 0xFF5555};
    private static final int[] HIGHLIGHT_COLORS = {0x55FFFF, 0xFF55FF, 0x55FF55, 0xFFAA00, 0xFF5555, 0xFFFFFF};
    private static final int ROW_H = 24;

    private record LabelEntry(String label, int y, Supplier<String> value) {
    }

    private final Screen parent;
    private final LeadCounterConfig cfg = LeadCounterClient.CONFIG;
    private final List<LabelEntry> labels = new ArrayList<>();

    public LeadCounterConfigScreen(Screen parent) {
        super(Text.literal("Lead Counter"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        labels.clear();
        int y = 40;

        // --- Lead Counter ---
        cycle("Show counter", y, () -> onOff(cfg.enabled), () -> cfg.enabled = !cfg.enabled);
        y += ROW_H;
        cycle("Hide at 0 leads", y, () -> onOff(cfg.hideWhenZero), () -> cfg.hideWhenZero = !cfg.hideWhenZero);
        y += ROW_H;
        cycle("Position", y, () -> cfg.anchor.name(), () -> cfg.anchor = cfg.anchor.next());
        y += ROW_H;
        stepper("Offset X", y, () -> String.valueOf(cfg.offsetX),
                () -> cfg.offsetX = LeadCounterConfig.clamp(cfg.offsetX - 2, -500, 500),
                () -> cfg.offsetX = LeadCounterConfig.clamp(cfg.offsetX + 2, -500, 500));
        y += ROW_H;
        stepper("Offset Y", y, () -> String.valueOf(cfg.offsetY),
                () -> cfg.offsetY = LeadCounterConfig.clamp(cfg.offsetY - 2, -500, 500),
                () -> cfg.offsetY = LeadCounterConfig.clamp(cfg.offsetY + 2, -500, 500));
        y += ROW_H;
        cycle("Text color", y, () -> hex(cfg.textColor), () -> cfg.textColor = nextColor(TEXT_COLORS, cfg.textColor));
        y += ROW_H;
        stepper("Text opacity", y, () -> cfg.textOpacity + "%",
                () -> cfg.textOpacity = LeadCounterConfig.clamp(cfg.textOpacity - 10, 5, 100),
                () -> cfg.textOpacity = LeadCounterConfig.clamp(cfg.textOpacity + 10, 5, 100));
        y += ROW_H;
        stepper("Size", y, () -> cfg.scale + "%",
                () -> cfg.scale = LeadCounterConfig.clamp(cfg.scale - 10, 50, 200),
                () -> cfg.scale = LeadCounterConfig.clamp(cfg.scale + 10, 50, 200));
        y += ROW_H;
        stepper("Background", y, () -> cfg.backgroundOpacity + "%",
                () -> cfg.backgroundOpacity = LeadCounterConfig.clamp(cfg.backgroundOpacity - 10, 0, 100),
                () -> cfg.backgroundOpacity = LeadCounterConfig.clamp(cfg.backgroundOpacity + 10, 0, 100));
        y += ROW_H;

        // --- Fox highlight (eigener Schalter, unabhaengig vom Lead Counter) ---
        cycle("Highlight foxes w/o items", y, () -> onOff(cfg.foxHighlightEnabled),
                () -> cfg.foxHighlightEnabled = !cfg.foxHighlightEnabled);
        y += ROW_H;
        cycle("Highlight color", y, () -> hex(cfg.foxHighlightColor),
                () -> cfg.foxHighlightColor = nextColor(HIGHLIGHT_COLORS, cfg.foxHighlightColor));
        y += ROW_H;
        stepper("Highlight intensity", y, () -> cfg.foxHighlightIntensity + "%",
                () -> cfg.foxHighlightIntensity = LeadCounterConfig.clamp(cfg.foxHighlightIntensity - 10, 20, 100),
                () -> cfg.foxHighlightIntensity = LeadCounterConfig.clamp(cfg.foxHighlightIntensity + 10, 20, 100));

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width / 2 - 75, height - 36, 150, 20).build());
    }

    private static String onOff(boolean v) {
        return v ? "On" : "Off";
    }

    private static String hex(int rgb) {
        return String.format("#%06X", rgb);
    }

    private static int nextColor(int[] palette, int current) {
        int idx = 0;
        for (int i = 0; i < palette.length; i++) {
            if (palette[i] == current) idx = i;
        }
        return palette[(idx + 1) % palette.length];
    }

    private void cycle(String label, int y, Supplier<String> value, Runnable press) {
        int cx = width / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal(value.get()), b -> {
            press.run();
            b.setMessage(Text.literal(value.get()));
        }).dimensions(cx - 20, y, 120, 20).build());
        labels.add(new LabelEntry(label, y, null));
    }

    private void stepper(String label, int y, Supplier<String> value, Runnable dec, Runnable inc) {
        int cx = width / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("-"), b -> dec.run())
                .dimensions(cx - 20, y, 20, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> inc.run())
                .dimensions(cx + 80, y, 20, 20).build());
        labels.add(new LabelEntry(label, y, value));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int cx = width / 2;
        ctx.drawCenteredTextWithShadow(textRenderer, title, cx, 14, 0xFFFFFF);
        for (LabelEntry e : labels) {
            ctx.drawTextWithShadow(textRenderer, e.label(), cx - 160, e.y() + 6, 0xFFAAAAAA);
            if (e.value() != null) {
                ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(e.value().get()), cx + 50, e.y() + 6, 0xFFFFFF);
            }
        }
    }

    @Override
    public void close() {
        cfg.sanitize();
        cfg.save();
        MinecraftClient.getInstance().setScreen(parent);
    }
}
