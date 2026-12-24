package group.taczexpands.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.client.model.BedrockAmmoModel;
import com.tacz.guns.client.renderer.entity.EntityBulletRenderer;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.entity.EntityKineticBullet;
import group.taczexpands.client.accessor.IAccessorAmmoEntityDisplay;
import group.taczexpands.client.accessor.IAccessorBedrockAmmoModel;
import group.taczexpands.client.accessor.IAccessorEntityKineticBullet;
import group.taczexpands.client.compat.MultiBufferSource;
import group.taczexpands.client.render.HookManager;
import group.taczexpands.common.accessor.IAccessorBullet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;
import java.util.Optional;

@Mixin(value = EntityBulletRenderer.class, remap = false)
public abstract class MixinEntityBulletRenderer {
    @Shadow
    public abstract void renderTracerAmmo(EntityKineticBullet bullet, float[] tracerColor, float partialTicks, PoseStack poseStack, SubmitNodeCollector collector, int packedLight);

    @Inject(method = "submit(Lcom/tacz/guns/client/renderer/entity/EntityBulletRenderer$BulletRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
    public void rewriteSubmit(EntityBulletRenderer.BulletRenderState renderState, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraRenderState, CallbackInfo ci) {
        EntityKineticBullet bullet = renderState.bullet;
        if (bullet == null) {
            return;
        }
        ci.cancel();

        float partialTicks = renderState.partialTicks;
        int packedLight = renderState.lightCoords;

        Identifier gunId = bullet.getGunId();
        Identifier gunDisplayId = bullet.getGunDisplayId();
        Optional<GunDisplayInstance> display = TimelessAPI.getGunDisplay(gunDisplayId, gunId);
        if (display.isEmpty()) {
            return;
        }
        float @Nullable [] tracerColor = bullet.getTracerColorOverride().orElse(display.get().getTracerColor());
        Identifier ammoId = bullet.getAmmoId();
        MultiBufferSource.withCollector(collector, () -> TimelessAPI.getClientAmmoIndex(ammoId).ifPresent(ammoIndex -> {
            BedrockAmmoModel ammoEntityModel = ammoIndex.getAmmoEntityModel();
            Identifier textureLocation = ammoIndex.getAmmoEntityTextureLocation();

            if (ammoEntityModel != null && textureLocation != null) {
                poseStack.pushPose();
                poseStack.rotate(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, bullet.yRotO, bullet.getYRot()) - 180.0F));
                poseStack.rotate(Axis.XP.rotationDegrees(Mth.lerp(partialTicks, bullet.xRotO, bullet.getXRot())));
                poseStack.translate(0, 1.5, 0);
                poseStack.scale(-1, -1, 1);

                ((IAccessorBedrockAmmoModel) ammoEntityModel).taczexpands$render(bullet, poseStack, ItemDisplayContext.GROUND, RenderTypes.entityTranslucent(textureLocation), packedLight, OverlayTexture.NO_OVERLAY);
                poseStack.popPose();
            }

            if (bullet.isTracerAmmo() && bullet != Minecraft.getInstance().getCameraEntity()) {
                float[] actualTracerColor = Objects.requireNonNullElse(tracerColor, ammoIndex.getTracerColor());
                renderTracerAmmo(bullet, actualTracerColor, partialTicks, poseStack, collector, packedLight);
            }

            var owner = bullet.getOwner();
            if (owner instanceof LivingEntity ownerLivingEntity) {
                if (((IAccessorBullet) bullet).taczexpands$isHook() && ammoEntityModel != null) {
                    HookManager.INSTANCE.renderLeash(bullet, ((IAccessorBedrockAmmoModel) ammoEntityModel).taczexpands$getHookPos(), partialTicks, poseStack, collector, ownerLivingEntity);
                }
            }
        }));
    }

    @Inject(method = "shouldRender(Lcom/tacz/guns/entity/EntityKineticBullet;Lnet/minecraft/client/renderer/culling/Frustum;DDDF)Z", at = @At("RETURN"), cancellable = true, remap = true)
    private void postShouldRender(EntityKineticBullet bullet, Frustum camera, double pCamX, double pCamY, double pCamZ, float partialTick, CallbackInfoReturnable<Boolean> cir) {
        var result = cir.getReturnValue();
        if (!result && ((IAccessorBullet) bullet).taczexpands$isHook() && bullet.getOwner() == Minecraft.getInstance().player) {
            cir.setReturnValue(true);
        }
    }
}