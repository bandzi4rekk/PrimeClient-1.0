package pl.primemod.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import pl.primemod.config.ConfigManager;

/** Shared look of all PrimeMod screens: transparent background, outlined buttons, accent colour. */
public final class Ui {
    public static final String[] ACCENT_NAMES = {"Purple", "Blue", "Cyan", "Green", "Pink", "Red", "Orange"};
    public static final int[] ACCENTS = {0xFFA050FF, 0xFF2F6BFF, 0xFF2EE6FF, 0xFF3BFF7A, 0xFFFF5FB8, 0xFFFF4B4B, 0xFFFF9A3B};
    public static final String[] OPACITY_NAMES = {"0%", "15%", "30%", "50%"};
    public static final int[] BG_ALPHA = {0x00, 0x26, 0x4D, 0x80};

    private static final Identifier LOGO = Identifier.of("primemod", "textures/gui/logo.png");
    private static final int LOGO_W = 256, LOGO_H = 211;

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

    /** Outlined, semi-transparent button. */
    public static void button(DrawContext c, TextRenderer tr, int x, int y, int w, int h,
                              String label, String status, boolean on, boolean hover) {
        int acc = accent();
        int border = on ? acc : (hover ? 0xFFFFFFFF : 0xFF7A7A7A);
        int fill = on ? withAlpha(acc, hover ? 0x66 : 0x44) : (hover ? 0x55FFFFFF : 0x33000000);
        c.fill(x, y, x + w, y + h, fill);
        c.drawBorder(x, y, w, h, border);
        int ty = y + (h - 8) / 2;
        c.drawText(tr, label, x + 6, ty, 0xFFFFFFFF, true);
        if (status != null) {
            c.drawText(tr, status, x + w - 6 - tr.getWidth(status), ty, on ? acc : 0xFFAAAAAA, true);
        }
    }

    /** Big centred menu button (pause-menu look). primary = filled with the accent colour. */
    public static void menuButton(DrawContext c, TextRenderer tr, int x, int y, int w, int h,
                                  String label, boolean primary, boolean hover) {
        int acc = accent();
        int fill = primary ? withAlpha(acc, hover ? 0xEE : 0xCC) : (hover ? 0xCC2A3340 : 0xAA141A22);
        int border = primary ? 0xDDFFFFFF : (hover ? 0xFFFFFFFF : 0xFFB5BDC6);
        c.fill(x, y, x + w, y + h, fill);
        c.drawBorder(x, y, w, h, border);
        c.fill(x + 1, y + 1, x + w - 1, y + 2, 0x30FFFFFF);
        int tw = tr.getWidth(label);
        c.drawText(tr, label, x + (w - tw) / 2, y + (h - 8) / 2, 0xFFFFFFFF, true);
    }

    /** Draws the emblem + "PrimeClient" (bold, white), centred on centerX; height is the emblem height in GUI pixels. */
    public static void drawLogo(DrawContext c, int centerX, int y, int height) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        float k = height / (float) LOGO_H;
        int emblemW = Math.round(LOGO_W * k);
        Text name = Text.literal("PrimeClient").formatted(Formatting.BOLD);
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
