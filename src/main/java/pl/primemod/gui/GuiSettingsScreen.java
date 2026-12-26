package pl.primemod.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import pl.primemod.config.ConfigManager;

public class GuiSettingsScreen extends StyledScreen {
    private final StyledScreen parent;

    public GuiSettingsScreen(StyledScreen parent) {
        super(Text.literal("Settings"));
        this.parent = parent;
    }

    @Override
    protected void build() {
        int w = 220, h = 22, x = width / 2 - w / 2, y = Math.max(50, height / 2 - 40);
        btn(x, y, w, h, () -> "Accent color: " + Ui.ACCENT_NAMES[ConfigManager.data.gui.accent % Ui.ACCENTS.length],
                () -> ConfigManager.data.gui.accent = (ConfigManager.data.gui.accent + 1) % Ui.ACCENTS.length).on = () -> true;
        y += h + 4;
        btn(x, y, w, h, () -> "Background dim: " + Ui.OPACITY_NAMES[ConfigManager.data.gui.opacity % Ui.BG_ALPHA.length],
                () -> ConfigManager.data.gui.opacity = (ConfigManager.data.gui.opacity + 1) % Ui.BG_ALPHA.length);
        y += h + 14;
        btn(x, y, w, h, () -> "Back", this::close);
    }

    @Override
    protected void drawContent(DrawContext c, int mouseX, int mouseY) {
        Ui.drawLogo(c, width / 2, Math.max(8, height / 2 - 40 - 46), 30);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal("Settings"), width / 2, Math.max(8, height / 2 - 40 - 12), 0xFFFFFFFF);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
