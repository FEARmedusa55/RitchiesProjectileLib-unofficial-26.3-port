package rbasamoyai.ritchiesprojectilelib.network;

import java.util.LinkedList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import rbasamoyai.ritchiesprojectilelib.RitchiesProjectileLib;
import rbasamoyai.ritchiesprojectilelib.projectile_burst.ProjectileBurst.SubProjectile;

public record ClientboundSyncBurstSubProjectilesPacket(int entityId, int age, List<SubProjectile> subProjectiles)
        implements RootPacket {
    public static final Type<ClientboundSyncBurstSubProjectilesPacket> TYPE =
            new Type<>(RitchiesProjectileLib.resource("burst"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSyncBurstSubProjectilesPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.entityId);
                buf.writeVarInt(p.age);
                buf.writeVarInt(p.subProjectiles.size());
                for (SubProjectile sub : p.subProjectiles) {
                    for (double d : sub.displacement()) buf.writeFloat((float) d);
                    for (double d : sub.velocity()) buf.writeFloat((float) d);
                }
            },
            buf -> {
                int entityId = buf.readVarInt();
                int age = buf.readVarInt();
                int size = buf.readVarInt();
                List<SubProjectile> list = new LinkedList<>();
                for (int i = 0; i < size; ++i) {
                    list.add(new SubProjectile(
                            new double[]{buf.readFloat(), buf.readFloat(), buf.readFloat()},
                            new double[]{buf.readFloat(), buf.readFloat(), buf.readFloat()}));
                }
                return new ClientboundSyncBurstSubProjectilesPacket(entityId, age, list);
            });

    @Override
    public Type<ClientboundSyncBurstSubProjectilesPacket> type() {
        return TYPE;
    }
}
