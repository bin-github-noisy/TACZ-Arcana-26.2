package group.taczexpands.client.mixin;

import com.mojang.blaze3d.pipeline.MainTarget;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;

import group.taczexpands.client.TACZExpandsClient;
import group.taczexpands.client.accessor.IAccessorGameRenderer;
import group.taczexpands.client.accessor.IAccessorLightTexture;
import group.taczexpands.client.compat.CompatHelper;
import group.taczexpands.client.compat.RenderTargetStencilCompat;
import group.taczexpands.client.compat.iris.IrisCompat;
import group.taczexpands.client.config.ClientConfig;
import group.taczexpands.client.override.BeamRendererOverride;
import group.taczexpands.client.render.Depth;
import group.taczexpands.client.render.Flashlight;
import group.taczexpands.client.render.scope.ScopeVisibility;
import group.taczexpands.client.render.scope.ScopeLensComposition;
import group.taczexpands.client.render.surface.SurfaceEngine;
import group.taczexpands.client.render.surface.SurfaceRenderer;
import group.taczexpands.client.util.RenderHelper;
import group.taczexpands.client.util.TrueDarknessHelper;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Util;
import net.minecraft.world.entity.LivingEntity;

import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
        value = GameRenderer.class,
        priority = 1050)
public abstract class MixinGameRenderer implements IAccessorGameRenderer {
    @Shadow @Final private Minecraft minecraft;
    @Shadow @Final private Lightmap lightmap;
    @Shadow @Final private LightmapRenderStateExtractor lightmapRenderStateExtractor;
    @Shadow @Final private net.minecraft.client.renderer.fog.FogRenderer fogRenderer;
    @Shadow private boolean renderBlockOutline;
    @Unique private boolean taczexpands$entityOutlineEnabled = true;
    @Unique private boolean taczexpands$renderHand = true;
    @Unique private boolean taczexpands$deferredHand;
    @Unique private boolean taczexpands$handShaderHook;

    @Shadow
    public abstract void renderLevel(DeltaTracker deltaTracker);

    @Inject(
            method = "renderLevel",
            at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/renderer/GameRenderer;renderItemInHand(Lnet/minecraft/client/renderer/state/level/CameraRenderState;FLorg/joml/Matrix4fc;)V",
                shift = At.Shift.AFTER),
            require = 0)
    public void afterRenderLevel(DeltaTracker deltaTracker, CallbackInfo ci) {
        Flashlight.INSTANCE.onRenderLevel(
                deltaTracker.getGameTimeDeltaPartialTick(false), new PoseStack());
    }

    @Inject(method = "renderItemInHand", at = @At(value = "HEAD"), cancellable = true, require = 0)
    public void taczexpands$skipHandRender(
            CameraRenderState cameraState, float partialTick, Matrix4fc projection,
            CallbackInfo ci) {
        if (!this.taczexpands$renderHand)
            ci.cancel();
    }

    @Inject(method = "renderItemInHand", at = @At(value = "HEAD"), require = 0)
    public void onPreRenderItemInHand(
            CameraRenderState cameraState, float partialTick, Matrix4fc projection,
            CallbackInfo ci) {
        taczexpands$deferredHand = CompatHelper.INSTANCE.hasIris()
                && minecraft.player != null
                && IGun.getIGunOrNull(minecraft.player.getMainHandItem()) != null
                && (ClientConfig.INSTANCE.getEnableRenderFunc().get()
                        || ClientConfig.INSTANCE.getEnableAdvancedBeamRendering().get()
                                && BeamRendererOverride.lastHasLaser);
        if (taczexpands$deferredHand)
            taczexpands$handShaderHook = IrisCompat.INSTANCE.setHookUsingShaderPack();
    }

    @Inject(method = "renderItemInHand", at = @At(value = "RETURN"), require = 0)
    public void onPostRenderItemInHand(
            CameraRenderState cameraState, float partialTick, Matrix4fc projection,
            CallbackInfo ci) {
        if (taczexpands$deferredHand) {
            IrisCompat.INSTANCE.restoreHookUsingShaderPack(taczexpands$handShaderHook);
            taczexpands$deferredHand = false;
        }
    }

    // Accelerated hand layers can capture another lens after TacZ's in-world composition.
    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel(Lnet/minecraft/client/DeltaTracker;)V",
            shift = At.Shift.AFTER), require = 0)
    private void taczexpands$finishScopeLenses(DeltaTracker deltaTracker, boolean renderLevelFlag,
            CallbackInfo ci) {
        ScopeLensComposition.finish();
    }

    @Inject(
            method = "render",
            at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel(Lnet/minecraft/client/DeltaTracker;)V"),
            require = 0)
    public void beforeRenderLevel(
            DeltaTracker deltaTracker, boolean renderLevelFlag, CallbackInfo ci) {
        float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(false);
        SurfaceEngine.render(partialTicks, Util.getNanos());
        if (!ScopeVisibility.gate((boolean) TACZExpandsClient.Companion.isAdvancedRendering())) {
            this.taczexpands$entityOutlineEnabled = true;
            return;
        }
        this.taczexpands$entityOutlineEnabled = true;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null
                && IGunOperator.fromLivingEntity((LivingEntity) player).getSynAimingProgress()
                        > 0.0f) {
            this.taczexpands$entityOutlineEnabled = false;
        }
        RenderTarget main = this.minecraft.gameRenderer.mainRenderTarget();
        int width = Minecraft.getInstance().getWindow().getWidth();
        int height = Minecraft.getInstance().getWindow().getHeight();
        RenderTarget target = TACZExpandsClient.Companion.getMainTarget();
        if (target == null) {
            target = new MainTarget(width, height);
            RenderTargetStencilCompat.enableStencil(target);
            TACZExpandsClient.Companion.setMainTarget(target);
        } else if (target.width != width || target.height != height) {
            target.resize(width, height);
        }
        RenderHelper.INSTANCE.fitStencil(target, main);
        TACZExpandsClient.Companion.setPatchMainTargetDraw(true);
        boolean prevRenderHand = this.taczexpands$renderHand;
        this.taczexpands$renderHand = false;
        boolean updateLight =
                TACZExpandsClient.Companion.shouldUseThermalImaging()
                        || TACZExpandsClient.Companion.shouldUseNightVision();
        boolean updateTrueDarkness =
                !TACZExpandsClient.Companion.shouldUseThermalImaging()
                        && TACZExpandsClient.Companion.shouldUseNightVision();
        if (updateLight) {
            ((IAccessorLightTexture) this.lightmapRenderStateExtractor)
                    .taczexpands$setUpdateLightTexture();
            if (updateTrueDarkness) {
                TrueDarknessHelper.INSTANCE.saveStateAndTurnOff();
            }
            this.taczexpands$updateLightmap(partialTicks);
        }
        boolean lightweight = CompatHelper.INSTANCE.hasIris()
                && IrisCompat.INSTANCE.isLightweightScope();
        boolean previousLayout = lightweight && IrisCompat.INSTANCE.beginLightweightLayout();
        boolean previousShaderHook = lightweight && IrisCompat.INSTANCE.setHookUsingShaderPack();
        try {
            this.renderLevel(deltaTracker);
            this.minecraft.levelRenderer.doEntityOutline();
        } finally {
            if (lightweight) {
                IrisCompat.INSTANCE.restoreHookUsingShaderPack(previousShaderHook);
                IrisCompat.INSTANCE.endLightweightLayout(previousLayout);
            }
            this.taczexpands$renderHand = prevRenderHand;
            TACZExpandsClient.Companion.setPatchMainTargetDraw(false);
        }
        RenderHelper.INSTANCE.copy(main, target);
        if (updateLight) {
            ((IAccessorLightTexture) this.lightmapRenderStateExtractor)
                    .taczexpands$setUpdateLightTexture();
            if (updateTrueDarkness) {
                TrueDarknessHelper.INSTANCE.restoreState();
            }
            this.taczexpands$updateLightmap(partialTicks);
            ((IAccessorLightTexture) this.lightmapRenderStateExtractor)
                    .taczexpands$setUpdateLightTexture();
        }
    }

    @Unique
    @Override
    public void taczexpands$updateLightmap(float partialTicks) {
        LightmapRenderState state =
                this.minecraft.gameRenderer.gameRenderState().lightmapRenderState;
        this.lightmapRenderStateExtractor.extract(state, partialTicks);
        this.lightmap.render(state);
    }

    @Redirect(
            method = "render",
            at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V"),
            require = 0)
    public void taczexpands$redirectDoEntityOutline(LevelRenderer levelRenderer) {
        if (this.taczexpands$entityOutlineEnabled) {
            levelRenderer.doEntityOutline();
        }
    }

    public boolean taczexpands$getRenderBlockOutline() {
        return this.renderBlockOutline;
    }

    public boolean taczexpands$getRenderHand() {
        return this.taczexpands$renderHand;
    }

    public void taczexpands$setRenderHand(boolean renderHand) {
        this.taczexpands$renderHand = renderHand;
    }

    public double taczexpands$getFOV(Camera camera, float partialTicks, boolean b) {
        return camera.getFov();
    }

    public net.minecraft.client.renderer.fog.FogRenderer taczexpands$getFogRenderer() {
        return this.fogRenderer;
    }

    @Inject(
            method = "nightVisionScale",
            at = @At(value = "HEAD"),
            cancellable = true,
            require = 0)
    private static void hookNightVisionScale(
            LivingEntity entity, float partialTicks, CallbackInfoReturnable<Float> cir) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null
                && entity == player
                && !TACZExpandsClient.Companion.shouldUseThermalImaging()
                && TACZExpandsClient.Companion.shouldUseNightVision()) {
            cir.setReturnValue(1.0f);
        }
    }

    @Inject(method = "mainCamera", at = @At("HEAD"), cancellable = true, require = 0)
    private void taczexpands$surfaceCamera(CallbackInfoReturnable<Camera> cir) {
        if (SurfaceRenderer.isCameraView()) {
            cir.setReturnValue(SurfaceRenderer.camera());
        }
    }

    @Inject(method = "mainRenderTarget", at = @At("HEAD"), cancellable = true)
    private void taczexpands$overrideMainRenderTarget(CallbackInfoReturnable<RenderTarget> cir) {
        // Complete the Surface offscreen pass before depth rendering.
        RenderTarget surface = SurfaceRenderer.target();
        if (surface != null) {
            cir.setReturnValue(surface);
        } else if (Depth.INSTANCE.getDepthRendering()) {
            cir.setReturnValue(Depth.INSTANCE.getDepthRenderTarget());
        }
    }
}