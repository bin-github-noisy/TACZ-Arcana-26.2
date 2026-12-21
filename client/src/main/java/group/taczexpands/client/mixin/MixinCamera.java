package group.taczexpands.client.mixin;

import com.tacz.guns.entity.EntityKineticBullet;
import group.taczexpands.client.input.InputManager;
import group.taczexpands.client.input.RemoteCameraSession;
import group.taczexpands.client.mixin.accessor.IAccessorCamera;
import group.taczexpands.common.entity.EntityKineticBulletShared;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class MixinCamera {
    @Shadow
    private Entity entity;

    @Inject(method = "alignWithEntity(F)V", at = @At("TAIL"))
    private void taczexpands$applyRemoteCameraRotation(float partialTicks, CallbackInfo ci) {
        if (!RemoteCameraSession.INSTANCE.isActive()) {
            return;
        }
        if (!(this.entity instanceof EntityKineticBullet)) {
            return;
        }
        EntityKineticBullet bullet = (EntityKineticBullet) this.entity;
        float yaw;
        float pitch;
        if (!bullet.getEntityData().get(EntityKineticBulletShared.INSTANCE.getTV_ROTATION_LOCK_DATA_ACCESSOR())) {
            yaw = InputManager.INSTANCE.getYaw();
            pitch = InputManager.INSTANCE.getPitch();
        } else {
            yaw = -(Mth.lerp(partialTicks, bullet.yRotO, bullet.getYRot()));
            pitch = -(Mth.lerp(partialTicks, bullet.xRotO, bullet.getXRot()));
        }
        ((IAccessorCamera) this).invokeSetRotation(yaw, pitch);
    }
}