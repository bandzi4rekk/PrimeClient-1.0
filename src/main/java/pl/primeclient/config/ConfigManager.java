package pl.primeclient.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import pl.primeclient.PrimeClient;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class ConfigManager {
    public static class ModuleData {
        public boolean enabled;
        public int x, y;
        public float scale = 1f;
        public int color = 0xFFFFFFFF;
        public boolean background = true;
        public Map<String, Integer> options = new HashMap<>();
    }

    public static class Waypoint {
        public String name;
        public double x, y, z;
        public String dim;
    }

    public static class GuiData {
        public int accent = 0;   // index in Ui.ACCENTS
        public int opacity = 1;  // index in Ui.BG_ALPHA
        public int font = 0;     // 0 = pixel font, 1 = Minecraft font
        public boolean blur = true;
    }

    public static class Data {
        public GuiData gui = new GuiData();
        public Map<String, ModuleData> modules = new LinkedHashMap<>();
        public List<Waypoint> waypoints = new ArrayList<>();
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static Data data = new Data();

    private ConfigManager() {}

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("primeclient.json");
    }

    public static void load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                Data d = GSON.fromJson(Files.readString(p), Data.class);
                if (d != null) data = d;
            }
            if (data.modules == null) data.modules = new LinkedHashMap<>();
            if (data.gui == null) data.gui = new GuiData();
            if (data.waypoints == null) data.waypoints = new ArrayList<>();
        } catch (Exception e) {
            PrimeClient.LOGGER.error("Failed to load config", e);
        }
    }

    public static void save() {
        try {
            Files.writeString(path(), GSON.toJson(data));
        } catch (Exception e) {
            PrimeClient.LOGGER.error("Failed to save config", e);
        }
    }
}
