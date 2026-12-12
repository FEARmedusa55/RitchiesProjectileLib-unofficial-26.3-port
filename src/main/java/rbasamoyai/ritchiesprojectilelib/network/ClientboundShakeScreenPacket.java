package rbasamoyai.ritchiesprojectilelib.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import rbasamoyai.ritchiesprojectilelib.RitchiesProjectileLib;
import rbasamoyai.ritchiesprojectilelib.effects.screen_shake.ScreenShakeEffect;

public record ClientboundShakeScreenPacket(@Nullable Identifier modHandlerId, ScreenShakeEffect effect) implements RootPacket {
    public static final Type<ClientboundShakeScreenPacket> TYPE = new Type<>(RitchiesProjectileLib.resource("shake_screen"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundShakeScreenPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBoolean(p.modHandlerId != null);
                if (p.modHandlerId != null) {
                    buf.writeIdentifier(p.modHandlerId);
                }
                ScreenShakeEffect e = p.effect;
                buf.writeVarInt(e.duration);
                buf.writeFloat(e.yawMagnitude).writeFloat(e.pitchMagnitude).writeFloat(e.rollMagnitude);
                buf.writeFloat(e.yawJitter).writeFloat(e.pitchJitter).writeFloat(e.rollJitter);
                buf.writeDouble(e.posX).writeDouble(e.posY).writeDouble(e.posZ);
            },
            buf -> new ClientboundShakeScreenPacket(buf.readBoolean() ? buf.readIdentifier() : null,
                    new ScreenShakeEffect(buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
                            buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readDouble(), buf.readDouble(),
                            buf.readDouble())));

    @Override
    public Type<ClientboundShakeScreenPacket> type() {
        return TYPE;
    }
}
