package pl.primeclient.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import pl.primeclient.config.ConfigManager;

public class GuiSettingsScreen extends StyledScreen {
    private final StyledScreen parent;
    private int titleY;

    public GuiSettingsScreen(StyledScreen parent) {
        super(Text.literal("Settings"));
        this.parent = parent;
    }

    @Override
    protected void build() {
        int w = 220, h = 22, gap = 4;
        int total = 5 * h + 4 * gap + 14;
        int top = Math.max(60, (height - total) / 2 + 20);
        titleY = top - 18;
        int x = width / 2 - w / 2, y = top;

        btn(x, y, w, h, () -> "Accent color: " + Ui.ACCENT_NAMES[ConfigManager.data.gui.accent % Ui.ACCENTS.length],
                () -> ConfigManager.data.gui.accent = (ConfigManager.data.gui.accent + 1) % Ui.ACCENTS.length).on = () -> true;
        y += h + gap;
        btn(x, y, w, h, () -> "Font: " + (ConfigManager.data.gui.font == 0 ? "Pixel" : "Minecraft"),
                () -> ConfigManager.data.gui.font = ConfigManager.data.gui.font == 0 ? 1 : 0);
        y += h + gap;
        btn(x, y, w, h, () -> "Background blur: " + (ConfigManager.data.gui.blur ? "ON" : "OFF"),
                () -> ConfigManager.data.gui.blur = !ConfigManager.data.gui.blur);
        y += h + gap;
        btn(x, y, w, h, () -> "Background dim (blur OFF): " + Ui.OPACITY_NAMES[ConfigManager.data.gui.opacity % Ui.BG_ALPHA.length],
                () -> ConfigManager.data.gui.opacity = (ConfigManager.data.gui.opacity + 1) % Ui.BG_ALPHA.length);
        y += h + 14;
        btn(x, y, w, h, () -> "Back", this::close);
    }

    @Override
    protected void drawContent(DrawContext c, int mouseX, int mouseY) {
        Ui.drawLogo(c, width / 2, Math.max(6, titleY - 38), 26);
        c.drawCenteredTextWithShadow(textRenderer, Ui.text("Settings"), width / 2, titleY, 0xFFFFFFFF);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
