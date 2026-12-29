package pl.primeclient.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import pl.primeclient.module.HudModule;
import pl.primeclient.module.Module;
import pl.primeclient.module.ModuleOption;

import java.util.Locale;

public class ModuleSettingsScreen extends StyledScreen {
    private final StyledScreen parent;
    private final Module module;
    private int headerY;

    public ModuleSettingsScreen(StyledScreen parent, Module module) {
        super(Text.literal(module.getName()));
        this.parent = parent;
        this.module = module;
    }

    @Override
    protected void build() {
        int rows = 1 + module.getOptions().size() + (module instanceof HudModule ? 4 : 0) + 1;
        int w = 220, h = 20, step = 22;
        int total = 40 + rows * step + 10;
        int top = Math.max(4, (height - total) / 2);
        headerY = top;
        int x = width / 2 - w / 2, y = top + 40;

        Btn t = btn(x, y, w, h, () -> "Enabled", module::toggle);
        t.on = module::isEnabled;
        t.status = () -> module.isEnabled() ? "ON" : "OFF";
        y += step;

        if (module instanceof HudModule hud) {
            btn(x, y, w, h, () -> "Color: " + HudModule.COLOR_NAMES[hud.colorIndex()], hud::cycleColor);
            y += step;
            btn(x, y, w, h, () -> String.format(Locale.ROOT, "Scale: %.2fx", hud.scale), () -> {
                float s = hud.scale + 0.25f;
                hud.scale = s > 3.01f ? 0.5f : s;
            });
            y += step;
            btn(x, y, w, h, () -> "Background: " + (hud.background ? "ON" : "OFF"), () -> hud.background = !hud.background);
            y += step;
            btn(x, y, w, h, () -> "Reset position & scale", hud::resetPosition);
            y += step;
        }

        for (ModuleOption o : module.getOptions()) {
            btn(x, y, w, h, () -> o.name + ": " + o.current(), () -> {
                o.cycle();
                module.optionChanged();
            });
            y += step;
        }

        y += 6;
        btn(x, y, w, h, () -> "Back", this::close);
    }

    @Override
    protected void drawContent(DrawContext c, int mouseX, int mouseY) {
        c.drawCenteredTextWithShadow(textRenderer, Ui.text(module.getName()), width / 2, headerY + 8, Ui.accent());
        c.drawCenteredTextWithShadow(textRenderer, Ui.text(module.getDescription()), width / 2, headerY + 22, 0xFFAAAAAA);
    }

    @Override
    public void close() { client.setScreen(parent); }
}
