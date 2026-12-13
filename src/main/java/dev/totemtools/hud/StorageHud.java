package dev.totemtools.hud;

import dev.totemtools.gui.Theme;
import dev.totemtools.module.AutoTotem;
import dev.totemtools.module.ModuleManager;
import dev.totemtools.module.StorageFinder;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

public final class StorageHud {
    private static final String[] ARROWS = {"\u2191", "\u2197", "\u2192", "\u2198", "\u2193", "\u2199", "\u2190", "\u2196"};

    private StorageHud() {}

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        TextRenderer tr = mc.textRenderer;
        int x = 6, y = 6;

        AutoTotem at = ModuleManager.AUTO_TOTEM;
        if (at.isEnabled()) {
            int n = at.countTotems();
            String t = "AutoTotem  " + n + (n == 1 ? " totem" : " totems");
            int w = tr.getWidth(t) + 14;
            Theme.roundRect(ctx, x, y, w, 15, 4, 0xC0101319);
            ctx.fill(x, y + 3, x + 2, y + 12, n == 0 ? 0xFFE5604F : Theme.accent(0));
            ctx.drawText(tr, t, x + 8, y + 4, n == 0 ? 0xFFFF8A80 : Theme.TEXT, true);
            y += 19;
        }

        StorageFinder sf = ModuleManager.STORAGE;
        if (!sf.isEnabled()) return;

        List<String> lines = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        List<String> arrows = new ArrayList<>();
        for (var hit : sf.nearest(6)) {
            double dx = hit.pos().getX() + 0.5 - mc.player.getX();
            double dz = hit.pos().getZ() + 0.5 - mc.player.getZ();
            float target = (float) (MathHelper.atan2(-dx, dz) * 180.0 / Math.PI);
            float rel = MathHelper.wrapDegrees(target - mc.player.getYaw());
            int idx = Math.floorMod(Math.round(rel / 45f), 8);
            arrows.add(ARROWS[idx]);
            colors.add(hit.kind().color);
            lines.add(String.format("%-9s %3dm  %d %d %d", hit.kind().label, (int) hit.dist(),
                    hit.pos().getX(), hit.pos().getY(), hit.pos().getZ()));
        }

        String title = "STORAGE FINDER  -  " + sf.total();
        int w = tr.getWidth(title);
        for (String l : lines) w = Math.max(w, tr.getWidth(l) + 14);
        w += 16;
        int rows = Math.max(1, lines.size());
        int h = 20 + rows * 11 + (sf.counts().isEmpty() ? 0 : 13);

        Theme.roundRect(ctx, x, y, w, h, 5, 0xC0101319);
        Theme.hGradient(ctx, x + 6, y + 15, w - 12, 1, Theme.accent(0), Theme.accent(Math.PI));
        ctx.drawText(tr, title, x + 8, y + 5, Theme.TEXT, true);

        int cy = y + 20;
        if (!sf.counts().isEmpty()) {
            int cx = x + 8;
            for (var e : sf.counts().entrySet()) {
                ctx.fill(cx, cy + 2, cx + 4, cy + 6, e.getKey().color);
                String s = String.valueOf(e.getValue());
                ctx.drawText(tr, s, cx + 7, cy, Theme.MUTED, false);
                cx += 7 + tr.getWidth(s) + 8;
            }
            cy += 13;
        }
        if (lines.isEmpty()) {
            ctx.drawText(tr, "Nothing in range", x + 8, cy, Theme.MUTED, false);
        }
        for (int i = 0; i < lines.size(); i++) {
            ctx.drawText(tr, arrows.get(i), x + 8, cy, colors.get(i), false);
            ctx.drawText(tr, lines.get(i), x + 20, cy, colors.get(i), false);
            cy += 11;
        }
    }
}
