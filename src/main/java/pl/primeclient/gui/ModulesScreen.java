package pl.primeclient.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import pl.primeclient.PrimeClient;
import pl.primeclient.module.Module;

import java.util.List;

/** All modules as cards (tag, name, description, status, switch). Scroll with the mouse wheel. */
public class ModulesScreen extends StyledScreen {
    private static final int LOGO_H = 26, CARD_W = 112, CARD_H = 62, GAP = 6, PAD = 10;

    private final StyledScreen parent;
    private List<Module> mods;
    private float scroll = 0;
    private int cols, panelX, panelY, panelW, panelH, viewX, viewY, viewW, viewH, contentH;

    public ModulesScreen(StyledScreen parent) {
        super(Text.literal("Modules"));
        this.parent = parent;
    }

    @Override
    protected void build() {
        mods = PrimeClient.modules().getModules();
        cols = Math.max(2, Math.min(4, (width - 2 * PAD - 20 + GAP) / (CARD_W + GAP)));
        int gridW = cols * CARD_W + (cols - 1) * GAP;
        panelW = gridW + 2 * PAD;
        panelX = (width - panelW) / 2;
        panelY = 6 + LOGO_H + 6;
        panelH = Math.max(80, height - 34 - panelY);
        viewX = panelX + PAD;
        viewY = panelY + 22;
        viewW = gridW;
        viewH = panelH - 22 - PAD;
        int rows = (mods.size() + cols - 1) / cols;
        contentH = rows * (CARD_H + GAP) - GAP;
        scroll = Math.max(0, Math.min(scroll, Math.max(0, contentH - viewH)));

        int bw = 120, by = height - 26;
        btn(width / 2 - bw - 3, by, bw, 20, () -> "Edit HUD", () -> client.setScreen(new HudEditorScreen(this)));
        btn(width / 2 + 3, by, bw, 20, () -> "Back", this::close);
    }

    private static String tag(String n) {
        return switch (n) {
            case "Performance" -> "PERF";
            case "Sky" -> "SKY";
            case "Lightning" -> "BOLT";
            case "Kill Effect" -> "KILL";
            case "Hitboxes" -> "HIT";
            case "Nametag" -> "TAG";
            case "Prime HUD" -> "PRIME";
            case "FPS HUD" -> "FPS";
            case "Ping HUD" -> "PING";
            case "Keystrokes HUD" -> "KEYS";
            case "Reach HUD" -> "REACH";
            case "Combo HUD" -> "COMBO";
            case "CPS HUD" -> "CPS";
            case "Coordinates HUD" -> "XYZ";
            case "Waypoints HUD" -> "WP";
            default -> n.length() > 4 ? n.substring(0, 4).toUpperCase() : n.toUpperCase();
        };
    }

    private String fit(String s, float scale, int maxW) {
        if (textRenderer.getWidth(Ui.text(s)) * scale <= maxW) return s;
        String t = s;
        while (t.length() > 1 && textRenderer.getWidth(Ui.text(t + "\u2026")) * scale > maxW) t = t.substring(0, t.length() - 1);
        return t + "\u2026";
    }

    private void drawScaled(DrawContext c, String s, int x, int y, float k, int color) {
        MatrixStack ms = c.getMatrices();
        ms.push();
        ms.translate(x, y, 0);
        ms.scale(k, k, 1f);
        c.drawText(textRenderer, Ui.text(s), 0, 0, color, false);
        ms.pop();
    }

    private int cardX(int i) { return viewX + (i % cols) * (CARD_W + GAP); }
    private int cardY(int i) { return viewY + (i / cols) * (CARD_H + GAP) - (int) scroll; }
    private boolean inView(double mx, double my) { return mx >= viewX && mx < viewX + viewW && my >= viewY && my < viewY + viewH; }

    @Override
    protected void drawContent(DrawContext c, int mouseX, int mouseY) {
        Ui.drawLogo(c, width / 2, 6, LOGO_H);

        // glass frame around the cards (transparent, the blurred world shows through)
        Ui.roundedFill(c, panelX, panelY, panelW, panelH, 7, 0x22FFFFFF);
        Ui.roundedBorder(c, panelX, panelY, panelW, panelH, 7, 0x66FFFFFF);
        c.drawText(textRenderer, Ui.text("TWOJE MODU\u0141Y"), viewX + 2, panelY + 8, 0xFFFFFFFF, true);
        String hint = "LPM: w\u0142\u0105cz/wy\u0142\u0105cz   PPM: ustawienia";
        float hk = 0.75f;
        int hw = Math.round(textRenderer.getWidth(Ui.text(hint)) * hk);
        drawScaled(c, hint, viewX + viewW - hw - 2, panelY + 10, hk, 0xFF9AA6B8);

        c.enableScissor(viewX, viewY, viewX + viewW, viewY + viewH);
        for (int i = 0; i < mods.size(); i++) {
            int x = cardX(i), y = cardY(i);
            if (y + CARD_H < viewY || y > viewY + viewH) continue;
            drawCard(c, mods.get(i), x, y, mouseX, mouseY);
        }
        c.disableScissor();

        if (contentH > viewH) { // scrollbar
            int barH = Math.max(14, viewH * viewH / contentH);
            int barY = viewY + (int) ((viewH - barH) * (scroll / (contentH - viewH)));
            Ui.roundedFill(c, panelX + panelW - 6, barY, 3, barH, 1, 0x88FFFFFF);
        }
    }

    private void drawCard(DrawContext c, Module m, int x, int y, int mx, int my) {
        boolean hover = inView(mx, my) && mx >= x && mx < x + CARD_W && my >= y && my < y + CARD_H;
        boolean on = m.isEnabled();
        int acc = Ui.accent();

        Ui.roundedFill(c, x, y, CARD_W, CARD_H, 5, hover ? 0xD0141E33 : 0xC00B1220);
        Ui.roundedBorder(c, x, y, CARD_W, CARD_H, 5, on ? Ui.withAlpha(acc, 0xAA) : 0x44FFFFFF);

        Text tag = Ui.text(tag(m.getName()));
        int tw = textRenderer.getWidth(tag);
        Ui.roundedFill(c, x + 6, y + 6, tw + 10, 13, 4, Ui.withAlpha(acc, 0x30));
        c.drawText(textRenderer, tag, x + 11, y + 9, acc, false);

        c.drawText(textRenderer, Text.literal(">"), x + CARD_W - 12, y + 9, 0xFF8896AA, false);

        c.drawText(textRenderer, Ui.text(fit(m.getName(), 1f, CARD_W - 12)), x + 6, y + 24, 0xFFFFFFFF, true);
        float dk = 0.75f;
        drawScaled(c, fit(m.getDescription(), dk, CARD_W - 12), x + 6, y + 35, dk, 0xFF9AA6B8);

        Text st = Ui.text(on ? "W\u0141\u0104CZONE" : "WY\u0141\u0104CZONE");
        c.drawText(textRenderer, st, x + 6, y + CARD_H - 14, on ? acc : 0xFF7C8798, false);

        int sx = x + CARD_W - 6 - 24, sy = y + CARD_H - 16;
        Ui.roundedFill(c, sx, sy, 24, 10, 5, on ? acc : 0xFF39414F);
        int kx = on ? sx + 24 - 8 : sx + 2;
        Ui.roundedFill(c, kx, sy + 2, 6, 6, 3, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        scroll = Math.max(0, Math.min(scroll - (float) vertical * 14f, Math.max(0, contentH - viewH)));
        return true;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inView(mx, my)) {
            for (int i = 0; i < mods.size(); i++) {
                int x = cardX(i), y = cardY(i);
                if (mx >= x && mx < x + CARD_W && my >= y && my < y + CARD_H) {
                    Module m = mods.get(i);
                    boolean chevron = mx >= x + CARD_W - 20 && my < y + 18;
                    if (button == 1 || (button == 0 && chevron)) client.setScreen(new ModuleSettingsScreen(this, m));
                    else if (button == 0) m.toggle();
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
