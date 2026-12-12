package rbasamoyai.ritchiesprojectilelib.mixin;

import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rbasamoyai.ritchiesprojectilelib.effects.screen_shake.RPLScreenShakeHandlerClient;
import rbasamoyai.ritchiesprojectilelib.effects.screen_shake.ScreenShakeContext;

/** Applies screen shake to the camera. */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private float yRot;
    @Shadow private float xRot;
    @Shadow @Final private Quaternionf rotation;

    @Shadow protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void ritchiesprojectilelib$shake(float partialTicks, CallbackInfo ci) {
        ScreenShakeContext shake = RPLScreenShakeHandlerClient.getScreenShake(partialTicks);
        if (shake.getDeltaYaw() == 0 && shake.getDeltaPitch() == 0 && shake.getDeltaRoll() == 0) {
            return;
        }
        this.setRotation(this.yRot + shake.getDeltaYaw(), this.xRot + shake.getDeltaPitch());
        this.rotation.rotateZ(-shake.getDeltaRoll() * Mth.DEG_TO_RAD);
    }
}
