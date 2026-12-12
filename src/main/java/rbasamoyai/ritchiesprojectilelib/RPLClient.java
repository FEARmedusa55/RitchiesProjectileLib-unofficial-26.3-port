package rbasamoyai.ritchiesprojectilelib;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import rbasamoyai.ritchiesprojectilelib.effects.screen_shake.RPLScreenShakeHandlerClient;
import rbasamoyai.ritchiesprojectilelib.network.RPLClientHandlers;

public class RPLClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        RPLClientHandlers.register();
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            if (minecraft.player != null && minecraft.level != null) {
                RPLScreenShakeHandlerClient.tick(minecraft);
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, minecraft) -> RPLScreenShakeHandlerClient.onPlayerLogOut(minecraft.player));
    }
}
