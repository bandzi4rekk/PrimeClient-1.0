package pl.primeclient.module.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import pl.primeclient.gui.Ui;
import pl.primeclient.module.HudModule;

import java.util.List;

/** One rounded bar in the top-left corner: server / ping / FPS. */
public class PrimeHud extends HudModule {
    private static final int SEPARATOR_COLOR = 0xFF8A8A92;

    public PrimeHud() {
        super("Prime HUD", "Serwer, ping i FPS w jednym pasku", 6, 6, true);
    }

    @Override
    protected List<String> lines() { return List.of(); }

    private static String serverName(MinecraftClient mc) {
        ServerInfo info = mc.getCurrentServerEntry();
        if (info != null && info.address != null && !info.address.isBlank()) return info.address;
        return "Singleplayer";
    }

    private static String ping(MinecraftClient mc) {
        ClientPlayNetworkHandler nh = mc.getNetworkHandler();
        if (nh != null && mc.player != null) {
            PlayerListEntry e = nh.getPlayerListEntry(mc.player.getUuid());
            if (e != null) return String.valueOf(e.getLatency());
        }
        return "--";
    }

    @Override
    protected void draw(DrawContext c, TextRenderer tr) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Text server = Ui.text(serverName(mc)).copy().formatted(Formatting.BOLD);
        Text sep = Ui.text("/");
        Text pingT = Ui.text(ping(mc) + " ms");
        Text fpsT = Ui.text(mc.getCurrentFps() + " FPS");

        int gap = 5, padX = 8;
        width = padX + tr.getWidth(server) + gap + tr.getWidth(sep) + gap + tr.getWidth(pingT)
                + gap + tr.getWidth(sep) + gap + tr.getWidth(fpsT) + padX;
        height = 15;
        if (background) Ui.roundedFill(c, 0, 0, width, height, 7, 0xCC101014);

        int y = (height - 8) / 2;
        int x = padX;
        c.drawText(tr, server, x, y, color, true);
        x += tr.getWidth(server) + gap;
        c.drawText(tr, sep, x, y, SEPARATOR_COLOR, true);
        x += tr.getWidth(sep) + gap;
        c.drawText(tr, pingT, x, y, color, true);
        x += tr.getWidth(pingT) + gap;
        c.drawText(tr, sep, x, y, SEPARATOR_COLOR, true);
        x += tr.getWidth(sep) + gap;
        c.drawText(tr, fpsT, x, y, color, true);
    }
}
