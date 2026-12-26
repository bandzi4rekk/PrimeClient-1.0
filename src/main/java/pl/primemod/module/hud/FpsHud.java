package pl.primemod.module.hud;

import net.minecraft.client.MinecraftClient;
import pl.primemod.module.HudModule;

import java.util.List;

public class FpsHud extends HudModule {
    public FpsHud() { super("FPS HUD", "Shows your FPS", 4, 4, true); }

    @Override
    protected List<String> lines() {
        return List.of(MinecraftClient.getInstance().getCurrentFps() + " FPS");
    }
}
