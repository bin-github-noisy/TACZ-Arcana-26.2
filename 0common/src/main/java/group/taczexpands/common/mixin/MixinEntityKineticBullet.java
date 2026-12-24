package group.taczexpands.common.mixin;

import com.tacz.guns.entity.EntityKineticBullet;
import com.tacz.guns.resource.pojo.data.gun.BulletData;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.util.ExplodeUtil;
import group.taczexpands.common.accessor.IAccessorBullet;
import group.taczexpands.common.accessor.IAccessorBulletData;
import group.taczexpands.common.data.HookData;
import group.taczexpands.common.entity.EntityKineticBulletShared;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityKineticBullet.class)
public abstract class MixinEntityKineticBullet extends Projectile implements IAccessorBullet {

    @Unique
    private boolean taczexpands$isFirstTick = true;

    @Unique
    private boolean taczexpands$isSecondTick = true;

    @Unique
    private BulletData taczexpands$bulletDataForPredicate = null;

    @Shadow(remap = false)
    private int life;

    @Shadow(remap = false)
    private boolean explosion;

    @Shadow(remap = false)
    private float explosionDamage;

    @Shadow(remap = false)
    private float explosionRadius;

    @Shadow(remap = false)
    private boolean explosionKnockback;

    @Shadow(remap = false)
    private boolean explosionDestroyBlock;

    @Unique
    private Double taczexpands$xoCache = null;

    @Unique
    private Double taczexpands$yoCache = null;

    @Unique
    private Double taczexpands$zoCache = null;

    @Unique
    private Double taczexpands$xOldCache = null;

    @Unique
    private Double taczexpands$yOldCache = null;

    @Unique
    private Double taczexpands$zOldCache = null;

    @Unique
    private boolean taczexpands$isHook = false;

    @Unique
    private HookData taczexpands$hookData = null;

    @Shadow(remap = false)
    protected abstract void onBulletTick();

    protected MixinEntityKineticBullet(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "writeSpawnData", at = @At("TAIL"), remap = false)
    public void postWriteSpawnData(FriendlyByteBuf buffer, CallbackInfo ci) {
        buffer.writeBoolean(taczexpands$isHook);
        if (taczexpands$isHook) {
            IAccessorBulletData.getBulletExtraHolder(taczexpands$bulletDataForPredicate).hookData.serialize(buffer);
        }
    }

    @Inject(method = "readSpawnData", at = @At("TAIL"), remap = false)
    public void postReadSpawnData(FriendlyByteBuf buffer, CallbackInfo ci) {
        taczexpands$isHook = buffer.readBoolean();
        if (taczexpands$isHook) {
            taczexpands$hookData = HookData.deserialize(buffer);
        }
    }

    @Override
    public HookData taczexpands$getHookData() {
        return taczexpands$hookData;
    }

    @Override
    public boolean taczexpands$isHook() {
        return taczexpands$isHook;
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void taczexpands$addSynchedData(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(EntityKineticBulletShared.INSTANCE.getIS_MISSILE_TICK_DATA_ACCESSOR(), false);
        builder.define(EntityKineticBulletShared.INSTANCE.getOVERLAY_TEXTURE_DATA_ACCESSOR(), "");
        builder.define(EntityKineticBulletShared.INSTANCE.getTV_SPEED_DATA_ACCESSOR(), 0.0f);
        builder.define(EntityKineticBulletShared.INSTANCE.getMAX_SPEED_DATA_ACCESSOR(), 10.0f);
        builder.define(EntityKineticBulletShared.INSTANCE.getACCELERATION_LIMIT_DATA_ACCESSOR(), 0.0f);
        builder.define(EntityKineticBulletShared.INSTANCE.getTV_ROTATION_CLAMP_DATA_ACCESSOR(), false);
        builder.define(EntityKineticBulletShared.INSTANCE.getTV_ROTATION_LOCK_DATA_ACCESSOR(), false);
        builder.define(EntityKineticBulletShared.INSTANCE.getTV_ROTATION_CLAMP_MODIFIER_DATA_ACCESSOR(), 1.0f);
    }

    @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/resources/Identifier;Lnet/minecraft/resources/Identifier;Lnet/minecraft/resources/Identifier;ZLcom/tacz/guns/resource/pojo/data/gun/GunData;Lcom/tacz/guns/resource/pojo/data/gun/BulletData;)V", at = @At("TAIL"))
    public void onPostInit(EntityType type, Level worldIn, LivingEntity throwerIn, ItemStack gunItem, Identifier ammoId, Identifier gunId, Identifier gunDisplayId, boolean isTracerAmmo, GunData gunData, BulletData bulletData, CallbackInfo ci) {
        this.taczexpands$bulletDataForPredicate = bulletData;
        this.taczexpands$hookData = IAccessorBulletData.getBulletExtraHolder(bulletData).hookData;
        this.taczexpands$isHook = taczexpands$hookData.isHook;
    }

    @Override
    public BulletData taczexpands$getBulletData() {
        return taczexpands$bulletDataForPredicate;
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lcom/tacz/guns/entity/EntityKineticBullet;onBulletTick()V", shift = At.Shift.AFTER, remap = false), cancellable = true)
    public void onPreTick(CallbackInfo ci) {
        if (this.level().isClientSide()) {
            InterpolationHandler interpolation = this.taczexpands$getInterpolation();
            if (interpolation != null && interpolation.hasActiveInterpolation()) {
                interpolation.interpolate();
            }
        }
        if (this.level().isClientSide()) {
            var missileTick = this.entityData.get(EntityKineticBulletShared.INSTANCE.getIS_MISSILE_TICK_DATA_ACCESSOR());
            if (!missileTick) return;

            ci.cancel();

            var particleDelegate = EntityKineticBulletShared.INSTANCE.getOnMissileAmmoParticleSpawnDelegate();
            if (particleDelegate != null) {
                particleDelegate.invoke((EntityKineticBullet) (Object) this);
            }
        }

        if (!this.level().isClientSide()) {
            if (this.getRemovalReason() == RemovalReason.DISCARDED) return;

            var tickDelegate = EntityKineticBulletShared.INSTANCE.getOnMissileBulletTickDelegate();
            if (tickDelegate == null) {
                this.entityData.set(EntityKineticBulletShared.INSTANCE.getIS_MISSILE_TICK_DATA_ACCESSOR(), false);
                return;
            }

            var result = tickDelegate.invoke((EntityKineticBullet) (Object) this);
            var isMissileTick = result.component1();
            this.entityData.set(EntityKineticBulletShared.INSTANCE.getIS_MISSILE_TICK_DATA_ACCESSOR(), isMissileTick);
            if (isMissileTick) {
                ci.cancel();
            } else {
                return;
            }

            var shouldExplode = result.component2();
            if (shouldExplode) {
                if (this.explosion) {
                    ExplodeUtil.createExplosion(this.getOwner(), this, this.explosionDamage, this.explosionRadius, this.explosionKnockback, this.explosionDestroyBlock, this.position());
                }
                this.discard();
                return;
            }
        }

        if (!this.level().isClientSide()) {
            float newYaw = this.getYRot();
            float newPitch = this.getXRot();

            Vec3 movement = this.getDeltaMovement();
            if (movement.lengthSqr() > 0.001) {
                newYaw = (float) Math.toDegrees(Mth.atan2(movement.x, movement.z));
                newPitch = (float) Math.toDegrees(Mth.atan2(movement.y, movement.horizontalDistance()));
            }

            var isMissileDrone = EntityKineticBulletShared.INSTANCE.isMissileDroneDelegate();
            if (isMissileDrone != null) {
                var isDrone = isMissileDrone.invoke((EntityKineticBullet) (Object) this);
                if (isDrone) {
                    newPitch = 0.0f;
                }
            }

            this.yRotO = this.getYRot();
            this.xRotO = this.getXRot();

            double nextX = this.getX() + movement.x;
            double nextY = this.getY() + movement.y;
            double nextZ = this.getZ() + movement.z;

            Vec3 endpoint = this.taczexpands$getDecayEndpoint();
            if (endpoint != null) {
                nextX = endpoint.x;
                nextY = endpoint.y;
                nextZ = endpoint.z;
            }

            this.absSnapTo(nextX, nextY, nextZ, newYaw, newPitch);

            if (taczexpands$isSecondTick) {
                this.yRotO = newYaw;
                this.xRotO = newPitch;
                taczexpands$isSecondTick = false;
            }
        }

        if (this.tickCount >= this.life - 1) {
            this.discard();
        }
    }

    @Unique
    private InterpolationHandler taczexpands$interpolation;

    @Unique
    private InterpolationHandler taczexpands$getInterpolation() {
        if (taczexpands$interpolation == null) {
            taczexpands$interpolation = LinearInterpolationHandler.create((Entity) (Object) this);
        }
        return taczexpands$interpolation;
    }
}