package pl.primeclient;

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
import pl.primeclient.config.ConfigManager;
import pl.primeclient.gui.HudEditorScreen;
import pl.primeclient.gui.PrimeScreen;
import pl.primeclient.module.ModuleManager;
import pl.primeclient.module.hud.ComboHud;
import pl.primeclient.module.hud.ReachHud;
import pl.primeclient.module.world.CorpseEntity;
import pl.primeclient.module.world.KillEffectModule;
import pl.primeclient.module.world.NametagModule;
import pl.primeclient.util.ClickTracker;

public class PrimeClient implements ClientModInitializer {
    public static final String MOD_ID = "primeclient";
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
                "key.primeclient.open_gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.primeclient"));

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

        LOGGER.info("PrimeClient loaded.");
    }
}
