package rbasamoyai.ritchiesprojectilelib.projectile_burst;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;

public abstract class ProjectileBurstRenderer<T extends ProjectileBurst> extends EntityRenderer<T, ProjectileBurstRenderer.State> {
    public static class State extends EntityRenderState {
        /** Offsets of the sub-projectiles from the burst entity. */
        public final List<Vec3> offsets = new ArrayList<>();
        public final List<Vec3> velocities = new ArrayList<>();
    }

    protected ProjectileBurstRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(T entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.offsets.clear();
        state.velocities.clear();
        for (ProjectileBurst.SubProjectile sub : entity.getSubProjectiles()) {
            double[] disp = sub.displacement();
            double[] vel = sub.velocity();
            state.offsets.add(new Vec3(disp[0] + vel[0] * partialTick, disp[1] + vel[1] * partialTick,
                    disp[2] + vel[2] * partialTick));
            state.velocities.add(new Vec3(vel[0], vel[1], vel[2]));
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        for (int i = 0; i < state.offsets.size(); ++i) {
            Vec3 offset = state.offsets.get(i);
            poseStack.pushPose();
            poseStack.translate(offset.x, offset.y, offset.z);
            this.submitSubProjectile(state, state.velocities.get(i), poseStack, collector, camera);
            poseStack.popPose();
        }
        super.submit(state, poseStack, collector, camera);
    }

    protected void submitSubProjectile(State state, Vec3 velocity, PoseStack poseStack, SubmitNodeCollector collector,
                                       CameraRenderState camera) {
    }
}
