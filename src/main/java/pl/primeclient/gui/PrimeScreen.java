package pl.primeclient.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/** Main menu (Right Shift): Back to Game / Modules / Settings. */
public class PrimeScreen extends StyledScreen {
    private static final int LOGO_H = 44;
    private int logoY;

    public PrimeScreen() { super(Text.literal("PrimeClient")); }

    @Override
    protected void build() {
        int bw = 210, bh = 24, gap = 6;
        int total = LOGO_H + 16 + 3 * bh + 2 * gap;
        int top = Math.max(4, (height - total) / 2);
        int x = (width - bw) / 2;
        int y = top + LOGO_H + 16;
        logoY = top;

        btn(x, y, bw, bh, () -> "Back to Game", this::close).style = 2;
        y += bh + gap;
        btn(x, y, bw, bh, () -> "Modules", () -> client.setScreen(new ModulesScreen(this))).style = 1;
        y += bh + gap;
        btn(x, y, bw, bh, () -> "Settings", () -> client.setScreen(new GuiSettingsScreen(this))).style = 1;
    }

    @Override
    protected void drawContent(DrawContext c, int mouseX, int mouseY) {
        Ui.drawLogo(c, width / 2, logoY, LOGO_H);
    }
}
