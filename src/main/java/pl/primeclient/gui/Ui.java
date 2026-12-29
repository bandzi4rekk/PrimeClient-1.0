package pl.primeclient.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import pl.primeclient.config.ConfigManager;

/** Shared look of all PrimeClient screens: glass background, rounded cards, outlined buttons, accent colour. */
public final class Ui {
    public static final String[] ACCENT_NAMES = {"Purple", "Blue", "Cyan", "Green", "Pink", "Red", "Orange"};
    public static final int[] ACCENTS = {0xFFA050FF, 0xFF2F6BFF, 0xFF2EE6FF, 0xFF3BFF7A, 0xFFFF5FB8, 0xFFFF4B4B, 0xFFFF9A3B};
    public static final String[] OPACITY_NAMES = {"0%", "15%", "30%", "50%"};
    public static final int[] BG_ALPHA = {0x00, 0x26, 0x4D, 0x80};

    private static final Identifier LOGO = Identifier.of("primeclient", "textures/gui/logo.png");
    private static final int LOGO_W = 256, LOGO_H = 211;
    private static final Identifier FONT = Identifier.of("primeclient", "ui");

    private Ui() {}

    public static int accent() {
        int i = ConfigManager.data.gui.accent;
        return ACCENTS[Math.floorMod(i, ACCENTS.length)];
    }

    public static int bgAlpha() {
        int i = ConfigManager.data.gui.opacity;
        return BG_ALPHA[Math.floorMod(i, BG_ALPHA.length)];
    }

    public static int withAlpha(int color, int alpha) {
        return (alpha << 24) | (color & 0xFFFFFF);
    }

    /** Text in the GUI font (pixel font, or plain Minecraft font if switched off in Settings). */
    public static Text text(String s) {
        if (ConfigManager.data.gui.font == 0) return Text.literal(s).setStyle(Style.EMPTY.withFont(FONT));
        return Text.literal(s);
    }

    // ---------- rounded shapes (no textures needed) ----------
    private static int[] insets(int r) {
        int[] a = new int[r];
        for (int i = 0; i < r; i++) {
            double yy = r - i - 0.5;
            double dx = Math.sqrt(Math.max(0, (double) r * r - yy * yy));
            a[i] = (int) Math.ceil(r - dx);
        }
        return a;
    }

    public static void roundedFill(DrawContext c, int x, int y, int w, int h, int r, int color) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) { c.fill(x, y, x + w, y + h, color); return; }
        int[] in = insets(r);
        for (int i = 0; i < r; i++) {
            c.fill(x + in[i], y + i, x + w - in[i], y + i + 1, color);
            c.fill(x + in[i], y + h - 1 - i, x + w - in[i], y + h - i, color);
        }
        c.fill(x, y + r, x + w, y + h - r, color);
    }

    public static void roundedBorder(DrawContext c, int x, int y, int w, int h, int r, int color) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) { c.drawBorder(x, y, w, h, color); return; }
        int[] in = insets(r);
        c.fill(x + in[0], y, x + w - in[0], y + 1, color);
        c.fill(x + in[0], y + h - 1, x + w - in[0], y + h, color);
        for (int i = 1; i < r; i++) {
            int end = Math.max(in[i] + 1, in[i - 1]);
            c.fill(x + in[i], y + i, x + end, y + i + 1, color);
            c.fill(x + w - end, y + i, x + w - in[i], y + i + 1, color);
            c.fill(x + in[i], y + h - 1 - i, x + end, y + h - i, color);
            c.fill(x + w - end, y + h - 1 - i, x + w - in[i], y + h - i, color);
        }
        c.fill(x, y + r, x + 1, y + h - r, color);
        c.fill(x + w - 1, y + r, x + w, y + h - r, color);
    }

    // ---------- buttons ----------
    /** Outlined, semi-transparent button. */
    public static void button(DrawContext c, TextRenderer tr, int x, int y, int w, int h,
                              String label, String status, boolean on, boolean hover) {
        int acc = accent();
        int border = on ? acc : (hover ? 0xFFFFFFFF : 0xFF7A7A7A);
        int fill = on ? withAlpha(acc, hover ? 0x66 : 0x44) : (hover ? 0x55FFFFFF : 0x33000000);
        roundedFill(c, x, y, w, h, 3, fill);
        roundedBorder(c, x, y, w, h, 3, border);
        int ty = y + (h - 8) / 2;
        c.drawText(tr, text(label), x + 6, ty, 0xFFFFFFFF, true);
        if (status != null) {
            Text st = text(status);
            c.drawText(tr, st, x + w - 6 - tr.getWidth(st), ty, on ? acc : 0xFFAAAAAA, true);
        }
    }

    /** Big centred menu button (pause-menu look). primary = filled with the accent colour. */
    public static void menuButton(DrawContext c, TextRenderer tr, int x, int y, int w, int h,
                                  String label, boolean primary, boolean hover) {
        int acc = accent();
        int fill = primary ? withAlpha(acc, hover ? 0xEE : 0xCC) : (hover ? 0xCC2A3340 : 0xAA141A22);
        int border = primary ? 0xDDFFFFFF : (hover ? 0xFFFFFFFF : 0xFFB5BDC6);
        roundedFill(c, x, y, w, h, 4, fill);
        roundedBorder(c, x, y, w, h, 4, border);
        Text t = text(label);
        c.drawText(tr, t, x + (w - tr.getWidth(t)) / 2, y + (h - 8) / 2, 0xFFFFFFFF, true);
    }

    /** Draws the emblem + "PrimeClient" (bold, white), centred on centerX; height is the emblem height in GUI pixels. */
    public static void drawLogo(DrawContext c, int centerX, int y, int height) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        float k = height / (float) LOGO_H;
        int emblemW = Math.round(LOGO_W * k);
        Text name = text("PrimeClient").copy().formatted(Formatting.BOLD);
        float ts = height / 11f;
        int textW = Math.round(tr.getWidth(name) * ts);
        int gap = Math.max(4, height / 5);
        int startX = centerX - (emblemW + gap + textW) / 2;

        MatrixStack ms = c.getMatrices();
        ms.push();
        ms.translate(startX, y, 0);
        ms.scale(k, k, 1f);
        c.drawTexture(RenderLayer::getGuiTextured, LOGO, 0, 0, 0f, 0f, LOGO_W, LOGO_H, LOGO_W, LOGO_H);
        ms.pop();

        ms.push();
        ms.translate(startX + emblemW + gap, y + (height - 8 * ts) / 2f, 0);
        ms.scale(ts, ts, 1f);
        c.drawText(tr, name, 0, 0, 0xFFFFFFFF, true);
        ms.pop();
    }
}
