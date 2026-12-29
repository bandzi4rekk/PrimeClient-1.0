package pl.primeclient.module.world;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;
import pl.primeclient.gui.Ui;
import pl.primeclient.module.Module;
import pl.primeclient.module.ModuleOption;

import java.util.Optional;

/**
 * Your own nametag in third person (F5): [logo] [server rank] nick - right above your head.
 * The rank is read from the server (team prefix or tab list name), so it only shows when you have one.
 * Drawn on the 2D overlay: the 3D head position is projected to the screen every frame.
 */
public class NametagModule extends Module {
    private static final Identifier LOGO_TEX = Identifier.of("primeclient", "textures/gui/p.png");
    private static final int LOGO_TEX_SIZE = 128;

    private static final Matrix4f PROJ = new Matrix4f();
    private static final Quaternionf ROT = new Quaternionf();
    private static Vec3d camPos = Vec3d.ZERO;
    private static float tickDelta = 1f;
    private static boolean valid = false;

    private final ModuleOption nick = addOption(new ModuleOption("Nick", new String[]{"On", "Off"}, 0));
    private final ModuleOption logo = addOption(new ModuleOption("Logo", new String[]{"On", "Off"}, 0));
    private final ModuleOption rank = addOption(new ModuleOption("Rank", new String[]{"On", "Off"}, 0));
    private final ModuleOption size = addOption(new ModuleOption("Size", new String[]{"Small", "Normal", "Large"}, 1));

    public NametagModule() {
        super("Nametag", "Logo, ranga i nick w F5", true);
    }

    /** Called every frame after the world was rendered. */
    public static void capture(WorldRenderContext ctx) {
        try {
            PROJ.set(ctx.projectionMatrix());
            ROT.set(ctx.camera().getRotation());
            camPos = ctx.camera().getPos();
            tickDelta = ctx.tickCounter().getTickDelta(false);
            valid = true;
        } catch (Throwable t) {
            valid = false;
        }
    }

    private record Rank(Text text, int color) {}

    /** The text the server shows for this player (with rank), or null if it is just the plain name. */
    private static Text rankSource(MinecraftClient mc, ClientPlayerEntity p) {
        String nickStr = p.getName().getString();
        Text d = p.getDisplayName();
        if (d != null && !d.getString().equals(nickStr)) return d;
        ClientPlayNetworkHandler nh = mc.getNetworkHandler();
        if (nh != null) {
            PlayerListEntry e = nh.getPlayerListEntry(p.getUuid());
            if (e != null && e.getDisplayName() != null) return e.getDisplayName();
        }
        return null;
    }

    /** Everything in front of the nick (keeps fonts, so custom rank icons from resource packs still work). */
    private static Rank rankOf(Text full, String nickStr) {
        if (full == null) return null;
        String s = full.getString();
        int cut = s.indexOf(nickStr);
        if (cut <= 0) return null;
        while (cut > 0 && Character.isWhitespace(s.charAt(cut - 1))) cut--;
        int start = 0;
        while (start < cut && Character.isWhitespace(s.charAt(start))) start++;
        if (start >= cut) return null;

        final int from = start, to = cut;
        MutableText out = Text.empty();
        int[] pos = {0};
        int[] color = {-1};
        full.visit((style, str) -> {
            int pieceStart = pos[0];
            int pieceEnd = pieceStart + str.length();
            int lo = Math.max(pieceStart, from);
            int hi = Math.min(pieceEnd, to);
            if (lo < hi) {
                if (color[0] < 0) {
                    TextColor tc = style.getColor();
                    if (tc != null && tc.getRgb() != 0xFFFFFF) color[0] = tc.getRgb();
                }
                Style st = style.withColor(0xFFFFFF).withBold(true);
                out.append(Text.literal(str.substring(lo - pieceStart, hi - pieceStart)).setStyle(st));
            }
            pos[0] = pieceEnd;
            return pos[0] >= to ? Optional.of(Boolean.TRUE) : Optional.<Boolean>empty();
        }, Style.EMPTY);

        if (out.getString().isBlank()) return null;
        return new Rank(out, color[0] < 0 ? Ui.accent() & 0xFFFFFF : color[0]);
    }

    @Override
    public void onHudRender(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null || !valid) return;
        if (mc.options.getPerspective().isFirstPerson()) return; // only in F5 views

        // anchor: just above the top of the head
        Vec3d head = p.getLerpedPos(tickDelta).add(0, p.getHeight() + 0.15, 0);
        Vec3d rel = head.subtract(camPos);
        Matrix4f m = new Matrix4f(PROJ).rotate(new Quaternionf(ROT).conjugate());
        Vector4f v = new Vector4f((float) rel.x, (float) rel.y, (float) rel.z, 1f);
        m.transform(v);
        if (v.w <= 0.05f) return; // behind the camera

        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();
        float sx = (v.x / v.w * 0.5f + 0.5f) * sw;
        float sy = (1f - (v.y / v.w * 0.5f + 0.5f)) * sh;
        float pixelsPerBlock = PROJ.m11() * 0.5f * sh / v.w;
        float factor = switch (size.get()) { case 0 -> 0.8f; case 2 -> 1.3f; default -> 1f; };
        float s = Math.max(0.5f, Math.min(4f, 0.025f * pixelsPerBlock * factor));

        TextRenderer tr = mc.textRenderer;
        String nickStr = p.getName().getString();
        boolean showNick = nick.get() == 0;
        boolean showLogo = logo.get() == 0;
        Rank r = rank.get() == 0 ? rankOf(rankSource(mc, p), nickStr) : null;
        if (!showNick && !showLogo && r == null) return;

        final int h = 12, gap = 3;
        int logoW = showLogo ? h : 0;
        int badgeW = r != null ? tr.getWidth(r.text()) + 8 : 0;
        int nickW = showNick ? tr.getWidth(nickStr) : 0;
        int total = logoW;
        if (badgeW > 0) total += (total > 0 ? gap : 0) + badgeW;
        if (nickW > 0) total += (total > 0 ? gap : 0) + nickW;

        MatrixStack ms = c.getMatrices();
        ms.push();
        ms.translate(sx, sy, 0);
        ms.scale(s, s, 1f);

        int x = -total / 2;
        if (showLogo) {
            c.fill(x, -h, x + h, 0, 0xCC101018);
            c.drawBorder(x, -h, h, h, 0xFF000000 | (Ui.accent() & 0xFFFFFF));
            ms.push();
            ms.translate(x + 1, -h + 1, 0);
            float k = (h - 2) / (float) LOGO_TEX_SIZE;
            ms.scale(k, k, 1f);
            c.drawTexture(RenderLayer::getGuiTextured, LOGO_TEX, 0, 0, 0f, 0f, LOGO_TEX_SIZE, LOGO_TEX_SIZE, LOGO_TEX_SIZE, LOGO_TEX_SIZE);
            ms.pop();
            x += h + gap;
        }
        if (r != null) {
            c.fill(x, -h, x + badgeW, 0, 0xE0000000 | (r.color() & 0xFFFFFF));
            c.drawText(tr, r.text(), x + 4, -h + (h - 8) / 2, 0xFFFFFFFF, false);
            x += badgeW + gap;
        }
        if (showNick) {
            c.drawText(tr, nickStr, x, -h + (h - 8) / 2, 0xFFFFFFFF, true);
        }
        ms.pop();
    }
}
