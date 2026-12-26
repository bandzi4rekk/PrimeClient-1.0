package pl.primemod.module.hud;

import pl.primemod.module.HudModule;
import pl.primemod.util.ClickTracker;

import java.util.List;

public class CpsHud extends HudModule {
    public CpsHud() { super("CPS HUD", "Clicks per second", 4, 36, true); }

    @Override
    protected List<String> lines() {
        return List.of("CPS: " + ClickTracker.leftCps() + " | " + ClickTracker.rightCps());
    }
}
