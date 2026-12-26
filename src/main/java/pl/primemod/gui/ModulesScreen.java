package pl.primemod.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import pl.primemod.PrimeMod;
import pl.primemod.module.Module;

import java.util.List;

/** List of all modules: left click = ON/OFF, right click = module settings. */
public class ModulesScreen extends StyledScreen {
    private static final int LOGO_H = 28;
    private final StyledScreen parent;
    private int logoY, hintY;

    public ModulesScreen(StyledScreen parent) {
        super(Text.literal("Modules"));
        this.parent = parent;
    }

    @Override
    protected void build() {
        List<Module> mods = PrimeMod.modules().getModules();
        int cols = 3, cw = 132, ch = 22, gap = 4;
        int rows = (mods.size() + cols - 1) / cols;
        int totalW = cols * cw + (cols - 1) * gap;
        int totalH = LOGO_H + 10 + rows * (ch + gap) + 6 + ch + 14;
        int top = Math.max(4, (height - totalH) / 2);
        int gridX = (width - totalW) / 2;
        int gridY = top + LOGO_H + 10;
        logoY = top;

        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            int x = gridX + (i % cols) * (cw + gap);
            int y = gridY + (i / cols) * (ch + gap);
            Btn b = btn(x, y, cw, ch, m::getName, m::toggle);
            b.on = m::isEnabled;
            b.status = () -> m.isEnabled() ? "ON" : "OFF";
            b.right = () -> client.setScreen(new ModuleSettingsScreen(this, m));
        }

        int by = gridY + rows * (ch + gap) + 6;
        int bw = (totalW - gap) / 2;
        btn(gridX, by, bw, ch, () -> "Edit HUD positions", () -> client.setScreen(new HudEditorScreen(this)));
        btn(gridX + bw + gap, by, bw, ch, () -> "Back", this::close);
        hintY = by + ch + 5;
    }

    @Override
    protected void drawContent(DrawContext c, int mouseX, int mouseY) {
        Ui.drawLogo(c, width / 2, logoY, LOGO_H);
        String hint = "Left click: ON/OFF   |   Right click: module settings";
        c.drawText(textRenderer, hint, (width - textRenderer.getWidth(hint)) / 2, hintY, 0xFFAAAAAA, true);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
