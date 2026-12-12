package rbasamoyai.ritchiesprojectilelib.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class RPLNetwork {
    public static void init() {
        var clientbound = PayloadTypeRegistry.clientboundPlay();
        clientbound.register(ClientboundPreciseMotionSyncPacket.TYPE, ClientboundPreciseMotionSyncPacket.CODEC);
        clientbound.register(ClientboundShakeScreenPacket.TYPE, ClientboundShakeScreenPacket.CODEC);
        clientbound.register(ClientboundSyncBurstSubProjectilesPacket.TYPE, ClientboundSyncBurstSubProjectilesPacket.CODEC);
    }

    public static void sendToClientPlayer(RootPacket packet, ServerPlayer player) {
        if (ServerPlayNetworking.canSend(player, packet.type())) {
            ServerPlayNetworking.send(player, packet);
        }
    }

    public static void sendToClientTracking(RootPacket packet, Entity tracked) {
        for (ServerPlayer player : PlayerLookup.tracking(tracked)) {
            sendToClientPlayer(packet, player);
        }
    }

    public static void sendToClientAll(RootPacket packet, MinecraftServer server) {
        for (ServerPlayer player : PlayerLookup.all(server)) {
            sendToClientPlayer(packet, player);
        }
    }
}
