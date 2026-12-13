package dev.totemtools.gui;

import net.minecraft.client.gui.DrawContext;

public final class Theme {
    public static final int PANEL = 0xF2101319, CARD = 0xFF181C25, TEXT = 0xFFE8ECF4,
            MUTED = 0xFF7E8798, OFF = 0xFF3A4152, TRACK = 0xFF262C3A;

    private Theme() {}

    public static int lerp(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int al = (int) (((a >>> 24) & 255) * (1 - t) + ((b >>> 24) & 255) * t);
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (al << 24) | (r << 16) | (g << 8) | bl;
    }

    /** Slowly pulsing cyan -> violet accent. */
    public static int accent(double offset) {
        float t = (float) (Math.sin(System.currentTimeMillis() / 700.0 + offset) * 0.5 + 0.5);
        return lerp(0xFF00E5FF, 0xFFB06BFF, t);
    }

    public static void roundRect(DrawContext c, int x, int y, int w, int h, int r, int color) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        c.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.ceil(r - Math.sqrt(r * r - dy * dy));
            c.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            c.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    public static void hGradient(DrawContext c, int x, int y, int w, int h, int c1, int c2) {
        for (int i = 0; i < w; i++)
            c.fill(x + i, y, x + i + 1, y + h, lerp(c1, c2, i / (float) Math.max(1, w - 1)));
    }
}
