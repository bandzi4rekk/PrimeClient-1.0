package pl.primeclient.module.hud;

import net.minecraft.client.MinecraftClient;
import pl.primeclient.module.HudModule;

import java.util.List;

public class FpsHud extends HudModule {
    public FpsHud() { super("FPS HUD", "Licznik FPS", 4, 4, false); }

    @Override
    protected List<String> lines() {
        return List.of(MinecraftClient.getInstance().getCurrentFps() + " FPS");
    }
}
