package pl.primeclient;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;
import pl.primeclient.config.ConfigManager;
import pl.primeclient.config.ConfigManager.Waypoint;
import pl.primeclient.module.hud.WaypointsHud;

import java.util.Locale;

/** Client commands: /nwp add <name> | del <name> | list | clear */
public final class Waypoints {
    private Waypoints() {}

    public static void register(CommandDispatcher<FabricClientCommandSource> d) {
        d.register(ClientCommandManager.literal("nwp")
                .then(ClientCommandManager.literal("add")
                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                .executes(ctx -> add(ctx.getSource(), StringArgumentType.getString(ctx, "name")))))
                .then(ClientCommandManager.literal("del")
                        .then(ClientCommandManager.argument("name", StringArgumentType.word())
                                .executes(ctx -> del(ctx.getSource(), StringArgumentType.getString(ctx, "name")))))
                .then(ClientCommandManager.literal("list").executes(ctx -> list(ctx.getSource())))
                .then(ClientCommandManager.literal("clear").executes(ctx -> clear(ctx.getSource()))));
    }

    private static int add(FabricClientCommandSource s, String name) {
        Waypoint w = new Waypoint();
        w.name = name;
        w.x = s.getPlayer().getX();
        w.y = s.getPlayer().getY();
        w.z = s.getPlayer().getZ();
        w.dim = WaypointsHud.currentDim();
        ConfigManager.data.waypoints.removeIf(o -> o.name.equalsIgnoreCase(name) && w.dim.equals(o.dim));
        ConfigManager.data.waypoints.add(w);
        ConfigManager.save();
        s.sendFeedback(Text.literal("[PrimeClient] Waypoint '" + name + "' added."));
        return 1;
    }

    private static int del(FabricClientCommandSource s, String name) {
        boolean removed = ConfigManager.data.waypoints.removeIf(o -> o.name.equalsIgnoreCase(name));
        ConfigManager.save();
        s.sendFeedback(Text.literal(removed ? "[PrimeClient] Waypoint removed." : "[PrimeClient] No such waypoint."));
        return 1;
    }

    private static int list(FabricClientCommandSource s) {
        if (ConfigManager.data.waypoints.isEmpty()) {
            s.sendFeedback(Text.literal("[PrimeClient] No waypoints."));
            return 1;
        }
        for (Waypoint w : ConfigManager.data.waypoints) {
            s.sendFeedback(Text.literal(String.format(Locale.ROOT, "[PrimeClient] %s: %.0f %.0f %.0f (%s)", w.name, w.x, w.y, w.z, w.dim)));
        }
        return 1;
    }

    private static int clear(FabricClientCommandSource s) {
        ConfigManager.data.waypoints.clear();
        ConfigManager.save();
        s.sendFeedback(Text.literal("[PrimeClient] All waypoints cleared."));
        return 1;
    }
}
