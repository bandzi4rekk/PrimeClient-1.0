package pl.primemod.module.world;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;
import pl.primemod.module.Module;
import pl.primemod.module.ModuleOption;

/**
 * Shows YOUR nick (and a PrimeMod logo) above your own skin in third person (F5).
 * Drawn on the 2D overlay: the 3D head position is projected to the screen every frame.
 */
public class NametagModule extends Module {
    private static final Identifier N_TEX = Identifier.of("primemod", "textures/gui/p.png");
    private static final int N_TEX_SIZE = 128;

    private static final Matrix4f PROJ = new Matrix4f();
    private static final Quaternionf ROT = new Quaternionf();
    private static Vec3d camPos = Vec3d.ZERO;
    private static float tickDelta = 1f;
    private static boolean valid = false;

    private final ModuleOption nick = addOption(new ModuleOption("Nick", new String[]{"On", "Off"}, 0));
    private final ModuleOption logo = addOption(new ModuleOption("Logo", new String[]{"On", "Off"}, 0));
    private final ModuleOption size = addOption(new ModuleOption("Size", new String[]{"Small", "Normal", "Large"}, 1));

    public NametagModule() {
        super("Nametag", "Your nick + PrimeMod logo above you in F5", true);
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

    @Override
    public void onHudRender(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null || !valid) return;
        if (mc.options.getPerspective().isFirstPerson()) return; // only in F5 views

        Vec3d head = p.getLerpedPos(tickDelta).add(0, p.getHeight() + 0.55, 0);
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
        MatrixStack ms = c.getMatrices();
        ms.push();
        ms.translate(sx, sy, 0);
        ms.scale(s, s, 1f);

        int base = 0;
        if (nick.get() == 0) {
            String name = p.getName().getString();
            int w = tr.getWidth(name);
            c.fill(-w / 2 - 2, -10, w - w / 2 + 2, 1, 0x55000000);
            c.drawText(tr, name, -w / 2, -9, 0xFFFFFFFF, false);
            base = -12;
        }
        if (logo.get() == 0) {
            int logoSize = 28;
            ms.push();
            ms.translate(-logoSize / 2f, base - logoSize - 2, 0);
            float k = logoSize / (float) N_TEX_SIZE;
            ms.scale(k, k, 1f);
            c.drawTexture(RenderLayer::getGuiTextured, N_TEX, 0, 0, 0f, 0f, N_TEX_SIZE, N_TEX_SIZE, N_TEX_SIZE, N_TEX_SIZE);
            ms.pop();
        }
        ms.pop();
    }
}
