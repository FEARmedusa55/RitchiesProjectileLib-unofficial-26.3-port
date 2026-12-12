package rbasamoyai.ritchiesprojectilelib;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rbasamoyai.ritchiesprojectilelib.chunkloading.ChunkManager;
import rbasamoyai.ritchiesprojectilelib.config.RPLConfigs;
import rbasamoyai.ritchiesprojectilelib.effects.screen_shake.ScreenShakeEffect;
import rbasamoyai.ritchiesprojectilelib.network.ClientboundShakeScreenPacket;
import rbasamoyai.ritchiesprojectilelib.network.RPLNetwork;

public class RitchiesProjectileLib implements ModInitializer {
    public static final String MOD_ID = "ritchiesprojectilelib";
    public static final String NAME = "Ritchie's Projectile Lib";
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

    @Override
    public void onInitialize() {
        RPLConfigs.load();
        RPLNetwork.init();
        ServerTickEvents.END_LEVEL_TICK.register(level -> getChunkManager(level).tick(level));
    }

    public static Identifier resource(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    private static ChunkManager getChunkManager(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(ChunkManager.TYPE);
    }

    /** Queue a chunk for temporary force loading. */
    public static void queueForceLoad(ServerLevel level, int chunkX, int chunkZ) {
        getChunkManager(level).queueForceLoad(new ChunkPos(chunkX, chunkZ));
    }

    /** Shakes a player's screen from the server, using the client handler with this id. */
    public static void shakePlayerScreen(ServerPlayer player, Identifier modHandlerId, ScreenShakeEffect effect) {
        RPLNetwork.sendToClientPlayer(new ClientboundShakeScreenPacket(modHandlerId, effect), player);
    }

    /** Shakes a player's screen from the server, using the default client handler. */
    public static void shakePlayerScreen(ServerPlayer player, ScreenShakeEffect effect) {
        RPLNetwork.sendToClientPlayer(new ClientboundShakeScreenPacket(null, effect), player);
    }
}
