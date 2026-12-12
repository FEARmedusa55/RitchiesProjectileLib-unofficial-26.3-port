package rbasamoyai.ritchiesprojectilelib.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import rbasamoyai.ritchiesprojectilelib.RitchiesProjectileLib;

/** Server settings, kept in config/ritchiesprojectilelib.json. */
public class RPLConfigs {
    public static class IntValue {
        private int value;

        private IntValue(int value) {
            this.value = value;
        }

        public int get() {
            return value;
        }
    }

    public static class Server {
        /** Most chunks force loaded at once; 0 for no limit. */
        public final IntValue maxChunksForceLoaded = new IntValue(64);
        public final IntValue maxChunksLoadedEachTick = new IntValue(32);
        /** Ticks a chunk stays loaded. */
        public final IntValue projectileChunkAge = new IntValue(3);
        /** Ticks to wait for a chunk's entities before giving up. */
        public final IntValue entityLoadTimeout = new IntValue(10);
    }

    private static final Server SERVER = new Server();

    public static Server server() {
        return SERVER;
    }

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(RitchiesProjectileLib.MOD_ID + ".json");
        try {
            JsonObject json = Files.exists(file) ? JsonParser.parseString(Files.readString(file)).getAsJsonObject() : new JsonObject();
            read(json, "maxChunksForceLoaded", SERVER.maxChunksForceLoaded, 0, Integer.MAX_VALUE);
            read(json, "maxChunksLoadedEachTick", SERVER.maxChunksLoadedEachTick, 1, 256);
            read(json, "projectileChunkAge", SERVER.projectileChunkAge, 1, 20);
            read(json, "entityLoadTimeout", SERVER.entityLoadTimeout, 1, 200);
            Files.createDirectories(file.getParent());
            Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(json));
        } catch (IOException | RuntimeException e) {
            RitchiesProjectileLib.LOGGER.error("Could not load config {}", file, e);
        }
    }

    private static void read(JsonObject json, String key, IntValue value, int min, int max) {
        if (json.has(key)) {
            value.value = Math.clamp(json.get(key).getAsInt(), min, max);
        } else {
            json.addProperty(key, value.value);
        }
    }
}
