package rbasamoyai.ritchiesprojectilelib.projectile_burst;

import static net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.ritchiesprojectilelib.network.ClientboundSyncBurstSubProjectilesPacket;
import rbasamoyai.ritchiesprojectilelib.network.RPLNetwork;

public abstract class ProjectileBurst extends Projectile {
    protected int age = 0;
    protected final List<SubProjectile> subProjectiles = new LinkedList<>();

    protected ProjectileBurst(EntityType<? extends ProjectileBurst> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput view) {
        ValueOutput.ValueOutputList list = view.childrenList("SubProjectiles");
        for (SubProjectile sub : this.subProjectiles) {
            sub.save(list.addChild());
        }
        view.putInt("Age", this.age);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput view) {
        this.subProjectiles.clear();
        for (ValueInput child : view.childrenListOrEmpty("SubProjectiles")) {
            this.subProjectiles.add(SubProjectile.load(child));
        }
        this.age = view.getIntOr("Age", 0);
    }

    protected void syncAllDataToServer() {
        RPLNetwork.sendToClientTracking(new ClientboundSyncBurstSubProjectilesPacket(this.getId(), this.age,
                new LinkedList<>(this.subProjectiles)), this);
    }

    public void updateClientData(int age, List<SubProjectile> subProjectiles) {
        this.age = age;
        this.subProjectiles.clear();
        this.subProjectiles.addAll(subProjectiles);
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide() && this.tickCount % 10 == 1) {
            this.syncAllDataToServer();
        }
        for (Iterator<SubProjectile> iter = this.subProjectiles.iterator(); iter.hasNext(); ) {
            SubProjectile sub = iter.next();
            HitResult result = this.clipAndDamage(sub);
            if (result.getType() != HitResult.Type.MISS) {
                this.onSubProjectileHit(result, sub);
                iter.remove();
                continue;
            }
            for (int i = 0; i < 3; ++i) {
                sub.displacement[i] += sub.velocity[i];
            }
            this.applyForces(sub.velocity, sub.displacement);
        }
        super.tick();
        if (++this.age >= this.getLifetime()) {
            this.discard();
        }
    }

    protected abstract int getLifetime();

    protected abstract void applyForces(double[] velocity, double[] displacement);

    protected HitResult clipAndDamage(SubProjectile info) {
        Vec3 vel = new Vec3(info.velocity[0], info.velocity[1], info.velocity[2]);
        Vec3 start = new Vec3(info.displacement[0] + this.getX(), info.displacement[1] + this.getY(),
                info.displacement[2] + this.getZ());
        Vec3 end = start.add(vel);
        double halfHeight = this.getSubProjectileHeight() / 2d;
        double halfWidth = this.getSubProjectileWidth() / 2d;
        HitResult hitResult = this.level().clip(new ProjectileBurstClipContext(start, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, this, start.y - halfHeight));
        if (hitResult.getType() != HitResult.Type.MISS) {
            end = hitResult.getLocation();
        }
        AABB aabb = new AABB(start.x - halfWidth, start.y - halfHeight, start.z - halfWidth,
                start.x + halfWidth, start.y + halfHeight, start.z + halfWidth);
        HitResult entityHit = getEntityHitResult(this.level(), this, start, end, aabb.expandTowards(vel).inflate(1.0),
                this::canHitEntity, (float) halfWidth);
        return entityHit != null ? entityHit : hitResult;
    }

    public void addSubProjectile(double dispX, double dispY, double dispZ, double velX, double velY, double velZ) {
        this.subProjectiles.add(new SubProjectile(new double[]{dispX, dispY, dispZ}, new double[]{velX, velY, velZ}));
    }

    public int getSubProjectileCount() { return this.subProjectiles.size(); }
    public List<SubProjectile> getSubProjectiles() { return this.subProjectiles; }
    public abstract double getSubProjectileWidth();
    public abstract double getSubProjectileHeight();

    @Override
    public boolean isPickable() { return false; }

    @Override
    protected boolean canHitEntity(Entity target) { return super.canHitEntity(target) && !target.noPhysics; }

    protected void onSubProjectileHit(HitResult result, SubProjectile sub) {
        HitResult.Type type = result.getType();
        if (type == HitResult.Type.ENTITY) {
            this.onSubProjectileHitEntity((EntityHitResult) result, sub);
        } else if (type == HitResult.Type.BLOCK) {
            this.onSubProjectileHitBlock((BlockHitResult) result, sub);
        }
        if (type != HitResult.Type.MISS) {
            this.level().gameEvent(this, GameEvent.PROJECTILE_LAND, new Vec3(sub.displacement[0] + this.getX(),
                    sub.displacement[1] + this.getY(), sub.displacement[2] + this.getZ()));
        }
    }

    protected void onSubProjectileHitEntity(EntityHitResult result, SubProjectile sub) {
    }

    protected void onSubProjectileHitBlock(BlockHitResult result, SubProjectile sub) {
        BlockState state = this.level().getBlockState(result.getBlockPos());
        state.onProjectileHit(this.level(), state, result, this);
    }

    public record SubProjectile(double[] displacement, double[] velocity) {
        private void save(ValueOutput view) {
            view.putDouble("X", displacement[0]);
            view.putDouble("Y", displacement[1]);
            view.putDouble("Z", displacement[2]);
            view.putDouble("VX", velocity[0]);
            view.putDouble("VY", velocity[1]);
            view.putDouble("VZ", velocity[2]);
        }

        private static SubProjectile load(ValueInput view) {
            return new SubProjectile(
                    new double[]{view.getDoubleOr("X", 0), view.getDoubleOr("Y", 0), view.getDoubleOr("Z", 0)},
                    new double[]{view.getDoubleOr("VX", 0), view.getDoubleOr("VY", 0), view.getDoubleOr("VZ", 0)});
        }
    }
}
