package dev.totemtools.gui;

import dev.totemtools.module.Module;
import dev.totemtools.module.ModuleManager;
import dev.totemtools.module.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class ClickGui extends Screen {
    private static final int PW = 290, HEADER = 36, CARD_HEAD = 30, ROW = 24, GAP = 6, PAD = 10;

    private int px, py, ph;
    private int[] cardY, cardH;

    public ClickGui() { super(Text.literal("Totem Tools")); }

    @Override
    protected void init() {
        var mods = ModuleManager.ALL;
        cardY = new int[mods.size()];
        cardH = new int[mods.size()];

        int total = HEADER + 8;
        for (int i = 0; i < mods.size(); i++) {
            cardH[i] = CARD_HEAD + mods.get(i).settings.size() * ROW + (mods.get(i).settings.isEmpty() ? 0 : 6);
            total += cardH[i] + GAP;
        }
        ph = total + 16;
        px = (width - PW) / 2;
        py = Math.max(4, (height - ph) / 2);

        int y = py + HEADER + 8;
        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            cardY[i] = y;
            int cx = px + PAD, cw = PW - PAD * 2;
            addDrawableChild(new ToggleButton(cx, y, cw, CARD_HEAD, m));
            int sy = y + CARD_HEAD;
            for (NumberSetting s : m.settings) {
                addDrawableChild(new SettingSlider(cx + 10, sy, cw - 20, ROW - 2, s));
                sy += ROW;
            }
            y += cardH[i] + GAP;
        }
    }

    @Override public boolean shouldPause() { return false; }

    // We draw our own backdrop in render().
    @Override public void renderBackground(DrawContext ctx, int mx, int my, float delta) {}

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x99000000);

        Theme.roundRect(ctx, px - 1, py - 1, PW + 2, ph + 2, 7, Theme.lerp(Theme.accent(0), Theme.accent(2), 0.5f) & 0x66FFFFFF | 0x66000000);
        Theme.roundRect(ctx, px, py, PW, ph, 6, Theme.PANEL);

        ctx.drawText(textRenderer, "TOTEM TOOLS", px + PAD + 2, py + 10, Theme.TEXT, true);
        String ver = "v1.0";
        ctx.drawText(textRenderer, ver, px + PW - PAD - textRenderer.getWidth(ver) - 2, py + 10, Theme.MUTED, false);
        Theme.hGradient(ctx, px + PAD, py + HEADER - 4, PW - PAD * 2, 2, Theme.accent(0), Theme.accent(Math.PI));

        for (int i = 0; i < cardY.length; i++)
            Theme.roundRect(ctx, px + PAD, cardY[i], PW - PAD * 2, cardH[i], 4, Theme.CARD);

        super.render(ctx, mx, my, delta);

        String foot = "Esc to close  -  Right Shift to reopen";
        ctx.drawText(textRenderer, foot, px + (PW - textRenderer.getWidth(foot)) / 2, py + ph - 12, Theme.MUTED, false);
    }

    // ---------------------------------------------------------------- widgets

    private static class ToggleButton extends ButtonWidget {
        private final Module module;
        private float anim;

        ToggleButton(int x, int y, int w, int h, Module m) {
            super(x, y, w, h, Text.literal(m.name), b -> m.toggle(), DEFAULT_NARRATION_SUPPLIER);
            this.module = m;
            this.anim = m.isEnabled() ? 1f : 0f;
        }

        @Override
        public void renderWidget(DrawContext ctx, int mx, int my, float delta) {
            var tr = MinecraftClient.getInstance().textRenderer;
            boolean on = module.isEnabled();
            anim += ((on ? 1f : 0f) - anim) * 0.25f;

            if (isHovered()) Theme.roundRect(ctx, getX(), getY(), getWidth(), getHeight(), 4, 0x16FFFFFF);
            if (on) ctx.fill(getX(), getY() + 6, getX() + 2, getY() + getHeight() - 6, Theme.accent(0));

            ctx.drawText(tr, module.name, getX() + 10, getY() + 6, on ? Theme.TEXT : 0xFFB4BCCB, true);
            ctx.drawText(tr, module.description, getX() + 10, getY() + 17, Theme.MUTED, false);

            // switch
            int sw = 26, sh = 12;
            int sx = getX() + getWidth() - sw - 8, sy = getY() + (getHeight() - sh) / 2;
            Theme.roundRect(ctx, sx, sy, sw, sh, 6, Theme.lerp(Theme.OFF, Theme.accent(1), anim));
            int kx = sx + 2 + Math.round(anim * (sw - sh));
            Theme.roundRect(ctx, kx, sy + 2, sh - 4, sh - 4, 4, 0xFFFFFFFF);
        }
    }

    private static class SettingSlider extends SliderWidget {
        private final NumberSetting setting;

        SettingSlider(int x, int y, int w, int h, NumberSetting s) {
            super(x, y, w, h, Text.empty(), s.normalized());
            this.setting = s;
            updateMessage();
        }

        @Override protected void updateMessage() {
            if (setting != null) setMessage(Text.literal(setting.name + ": " + setting.display()));
        }

        @Override protected void applyValue() {
            setting.set(setting.min + value * (setting.max - setting.min));
            value = setting.normalized();
        }

        @Override
        public void renderWidget(DrawContext ctx, int mx, int my, float delta) {
            var tr = MinecraftClient.getInstance().textRenderer;
            int x = getX(), y = getY(), w = getWidth();
            ctx.drawText(tr, setting.name, x, y + 1, isHovered() ? Theme.TEXT : 0xFFB4BCCB, false);
            String v = setting.display();
            ctx.drawText(tr, v, x + w - tr.getWidth(v), y + 1, Theme.accent(0.5), false);

            int ty = y + 13;
            Theme.roundRect(ctx, x, ty, w, 4, 2, Theme.TRACK);
            int fw = Math.max(4, (int) (w * value));
            Theme.hGradient(ctx, x + 1, ty, Math.max(1, fw - 2), 4, Theme.accent(0), Theme.accent(Math.PI));
            Theme.roundRect(ctx, x + fw - 3, ty - 2, 6, 8, 3, 0xFFFFFFFF);
        }
    }
}
