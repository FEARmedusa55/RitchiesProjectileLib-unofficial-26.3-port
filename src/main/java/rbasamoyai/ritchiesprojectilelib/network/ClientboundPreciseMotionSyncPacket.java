package rbasamoyai.ritchiesprojectilelib.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import rbasamoyai.ritchiesprojectilelib.RitchiesProjectileLib;

public record ClientboundPreciseMotionSyncPacket(int entityId, double x, double y, double z, double dx, double dy, double dz,
                                                 float yRot, float xRot, boolean onGround, int lerpSteps) implements RootPacket {
    public static final Type<ClientboundPreciseMotionSyncPacket> TYPE =
            new Type<>(RitchiesProjectileLib.resource("precise_motion"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundPreciseMotionSyncPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.entityId);
                buf.writeDouble(p.x).writeDouble(p.y).writeDouble(p.z);
                buf.writeDouble(p.dx).writeDouble(p.dy).writeDouble(p.dz);
                buf.writeFloat(p.yRot).writeFloat(p.xRot).writeBoolean(p.onGround);
                buf.writeVarInt(p.lerpSteps);
            },
            buf -> new ClientboundPreciseMotionSyncPacket(buf.readVarInt(), buf.readDouble(), buf.readDouble(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(),
                    buf.readFloat(), buf.readBoolean(), buf.readVarInt()));

    @Override
    public Type<ClientboundPreciseMotionSyncPacket> type() {
        return TYPE;
    }
}
