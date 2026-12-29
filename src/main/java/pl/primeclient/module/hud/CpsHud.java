package pl.primeclient.module.hud;

import pl.primeclient.module.HudModule;
import pl.primeclient.util.ClickTracker;

import java.util.List;

public class CpsHud extends HudModule {
    public CpsHud() { super("CPS HUD", "Kliknięcia LPM i PPM", 4, 36, true); }

    @Override
    protected List<String> lines() {
        return List.of("CPS: " + ClickTracker.leftCps() + " | " + ClickTracker.rightCps());
    }
}
