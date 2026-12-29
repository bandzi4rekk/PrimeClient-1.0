package pl.primeclient.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import pl.primeclient.PrimeClient;
import pl.primeclient.config.ConfigManager;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Base class: transparent background + custom outlined buttons (left and right click). */
public abstract class StyledScreen extends Screen {
    protected static class Btn {
        final int x, y, w, h;
        final Supplier<String> label;
        final Runnable left;
        Runnable right;
        Supplier<String> status;
        Supplier<Boolean> on;
        int style; // 0 = list button, 1 = menu button, 2 = primary menu button

        Btn(int x, int y, int w, int h, Supplier<String> label, Runnable left) {
            this.x = x; this.y = y; this.w = w; this.h = h;
            this.label = label; this.left = left;
        }

        boolean hit(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    protected final List<Btn> btns = new ArrayList<>();

    protected StyledScreen(Text title) { super(title); }

    protected abstract void build();

    /** Extra drawing under the buttons (logo, titles, hints). */
    protected void drawContent(DrawContext c, int mouseX, int mouseY) {}

    protected Btn btn(int x, int y, int w, int h, Supplier<String> label, Runnable left) {
        Btn b = new Btn(x, y, w, h, label, left);
        btns.add(b);
        return b;
    }

    @Override
    protected void init() {
        btns.clear();
        build();
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        if (ConfigManager.data.gui.blur) {
            super.renderBackground(c, mouseX, mouseY, delta); // vanilla background blur
        } else {
            c.fill(0, 0, width, height, Ui.bgAlpha() << 24);
        }
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        drawContent(c, mouseX, mouseY);
        for (Btn b : btns) {
            if (b.style == 0) {
                Ui.button(c, textRenderer, b.x, b.y, b.w, b.h, b.label.get(),
                        b.status == null ? null : b.status.get(),
                        b.on != null && b.on.get(), b.hit(mouseX, mouseY));
            } else {
                Ui.menuButton(c, textRenderer, b.x, b.y, b.w, b.h, b.label.get(), b.style == 2, b.hit(mouseX, mouseY));
            }
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (Btn b : btns) {
            if (!b.hit(mx, my)) continue;
            Runnable r = button == 0 ? b.left : (button == 1 ? b.right : null);
            if (r != null) {
                r.run();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void removed() { PrimeClient.modules().saveConfig(); }

    @Override
    public boolean shouldPause() { return false; }
}
