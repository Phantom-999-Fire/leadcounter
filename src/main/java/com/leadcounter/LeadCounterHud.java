package com.leadcounter;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public final class LeadCounterHud {

    private static final int MARGIN = 4;

    private LeadCounterHud() {
    }

    static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        LeadCounterConfig cfg = LeadCounterClient.CONFIG;
        MinecraftClient client = MinecraftClient.getInstance();
        if (!cfg.enabled || client.options.hudHidden || client.player == null) return;

        int count = LeadCounterClient.getLeadCount();
        if (count == 0 && cfg.hideWhenZero) return;

        String text = "Leads: " + count;
        TextRenderer tr = client.textRenderer;
        float s = cfg.scale / 100f;
        int w = Math.round(tr.getWidth(text) * s);
        int h = Math.round(tr.fontHeight * s);

        int[] p = place(cfg.anchor, ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight(),
                w, h, cfg.offsetX, cfg.offsetY);
        int x = p[0];
        int y = p[1];

        if (cfg.backgroundOpacity > 0) {
            ctx.fill(x - 2, y - 2, x + w + 2, y + h + 2, alpha(cfg.backgroundOpacity) << 24);
        }

        int color = (alpha(cfg.textOpacity) << 24) | cfg.textColor;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.getMatrices().scale(s, s, 1f);
        ctx.drawText(tr, text, 0, 0, color, false);
        ctx.getMatrices().pop();
    }

    static int[] place(LeadCounterConfig.Anchor anchor, int sw, int sh, int w, int h, int offX, int offY) {
        String n = anchor.name();
        int x = n.endsWith("LEFT") ? MARGIN : n.endsWith("RIGHT") ? sw - w - MARGIN : (sw - w) / 2;
        int y = n.startsWith("TOP") ? MARGIN : n.startsWith("BOTTOM") ? sh - h - MARGIN : (sh - h) / 2;
        x = Math.max(0, Math.min(sw - w, x + offX));
        y = Math.max(0, Math.min(sh - h, y + offY));
        return new int[]{x, y};
    }

    static int alpha(int percent) {
        return Math.round(percent * 255f / 100f);
    }
}
