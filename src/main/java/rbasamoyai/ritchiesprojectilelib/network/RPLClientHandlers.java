package rbasamoyai.ritchiesprojectilelib.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.ritchiesprojectilelib.RitchiesProjectileLib;
import rbasamoyai.ritchiesprojectilelib.effects.screen_shake.RPLScreenShakeHandlerClient;
import rbasamoyai.ritchiesprojectilelib.projectile_burst.ProjectileBurst;

/** Client only. */
public class RPLClientHandlers {
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(ClientboundPreciseMotionSyncPacket.TYPE,
                (packet, context) -> syncPreciseMotion(packet));
        ClientPlayNetworking.registerGlobalReceiver(ClientboundShakeScreenPacket.TYPE,
                (packet, context) -> shakeScreen(packet));
        ClientPlayNetworking.registerGlobalReceiver(ClientboundSyncBurstSubProjectilesPacket.TYPE,
                (packet, context) -> addBurstSubProjectileData(packet));
    }

    public static void syncPreciseMotion(ClientboundPreciseMotionSyncPacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        Entity entity = minecraft.level.getEntity(packet.entityId());
        if (entity == null) return;
        entity.moveOrInterpolateTo(new Vec3(packet.x(), packet.y(), packet.z()), packet.yRot(), packet.xRot());
        entity.setDeltaMovement(packet.dx(), packet.dy(), packet.dz());
        entity.setOnGround(packet.onGround());
    }

    public static void shakeScreen(ClientboundShakeScreenPacket packet) {
        if (packet.modHandlerId() == null) {
            RPLScreenShakeHandlerClient.addShakeEffect(packet.effect());
        } else {
            RPLScreenShakeHandlerClient.addShakeEffect(packet.modHandlerId(), packet.effect());
        }
    }

    public static void addBurstSubProjectileData(ClientboundSyncBurstSubProjectilesPacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        Entity entity = minecraft.level.getEntity(packet.entityId());
        if (entity instanceof ProjectileBurst burst) {
            burst.updateClientData(packet.age(), packet.subProjectiles());
        } else {
            RitchiesProjectileLib.LOGGER.error("Burst data for an entity that is not a projectile burst: {}", entity);
        }
    }
}
