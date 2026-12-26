package pl.primemod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.primemod.config.ConfigManager;
import pl.primemod.gui.HudEditorScreen;
import pl.primemod.gui.PrimeScreen;
import pl.primemod.module.ModuleManager;
import pl.primemod.module.hud.ComboHud;
import pl.primemod.module.hud.ReachHud;
import pl.primemod.module.world.CorpseEntity;
import pl.primemod.module.world.KillEffectModule;
import pl.primemod.module.world.NametagModule;
import pl.primemod.util.ClickTracker;

public class PrimeMod implements ClientModInitializer {
    public static final String MOD_ID = "primemod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static ModuleManager modules;
    private static KeyBinding openGuiKey;

    public static ModuleManager modules() { return modules; }

    @Override
    public void onInitializeClient() {
        ConfigManager.load();
        modules = new ModuleManager();
        modules.loadConfig();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.primemod.open_gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.primemod"));

        ClientLifecycleEvents.CLIENT_STARTED.register(client -> modules.startEnabled());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> modules.saveConfig());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new PrimeScreen());
            }
            if (client.world == null || client.player == null) return;
            modules.tick();
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null) return;
            ClickTracker.update(mc);
            if (mc.options.hudHidden || mc.currentScreen instanceof HudEditorScreen) return;
            modules.renderHud(ctx);
        });

        WorldRenderEvents.LAST.register(NametagModule::capture);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient()) return ActionResult.PASS;
            if (entity instanceof CorpseEntity) return ActionResult.FAIL; // client-only body, not a real target
            ReachHud.record(player, entity);
            if (entity instanceof LivingEntity living) {
                ComboHud.onHit();
                KillEffectModule.onAttack(living);
            }
            return ActionResult.PASS;
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> Waypoints.register(dispatcher));

        LOGGER.info("PrimeMod loaded.");
    }
}
