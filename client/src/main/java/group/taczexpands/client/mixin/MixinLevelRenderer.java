package group.taczexpands.client.mixin;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.vertex.PoseStack;
import group.taczexpands.client.TACZExpandsClient;
import group.taczexpands.client.accessor.IAccessorGameRenderer;
import group.taczexpands.client.accessor.IAccessorLevelRenderer;
import group.taczexpands.client.gui.ScopeManager;
import group.taczexpands.client.override.BeamRendererOverride;
import group.taczexpands.client.render.Depth;
import group.taczexpands.client.render.FlashlightData;
import group.taczexpands.client.render.flashlight.FlashlightDepthState;
import group.taczexpands.client.render.surface.SurfaceRenderer;
import group.taczexpands.client.util.RenderHelper;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.level.material.FogType;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

@Mixin(LevelRenderer.class)
public abstract class MixinLevelRenderer implements IAccessorLevelRenderer {
    @Shadow
    @Final
    @Mutable
    private LevelRenderState levelRenderState;

    @Unique
    private RenderTarget taczexpands$mainTargetOverride;

    @Unique
    private Frustum taczexpands$cullingFrustum;

    @Unique
    private Frustum taczexpands$capturedFrustum;

    @Unique
    private boolean taczexpands$captureFrustum;

    @Inject(method = "render", at = @At("HEAD"))
    public void onRender(GraphicsResourceAllocator resourceAllocator, boolean renderBlockOutline,
            CameraRenderState cameraState, GpuBufferSlice fogBuffer, Vector4f clearColor,
            boolean renderSky, boolean renderClouds, CallbackInfo ci) {
        Matrix4f view = new Matrix4f(cameraState.viewRotationMatrix);
        view.translate(-(float) cameraState.pos.x, -(float) cameraState.pos.y, -(float) cameraState.pos.z);
        Matrix4f projection = new Matrix4f(cameraState.projectionMatrix);
        if (TACZExpandsClient.Companion.getPatchMainTargetDraw()) {
            ScopeManager.INSTANCE.setLastProjectionMatrix(new Matrix4f(projection));
            ScopeManager.INSTANCE.setLastViewMatrix(new Matrix4f(view));
        }
        BeamRendererOverride.lastProjectionMatrix = new Matrix4f(projection);
        BeamRendererOverride.lastViewMatrix = view;
    }

    @Redirect(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;mainRenderTarget()Lcom/mojang/blaze3d/pipeline/RenderTarget;"),
            require = 0)
    private RenderTarget taczexpands$redirectMainRenderTarget(net.minecraft.client.renderer.GameRenderer gameRenderer) {
        RenderTarget override = this.taczexpands$mainTargetOverride;
        return override != null ? override : gameRenderer.mainRenderTarget();
    }

    @Inject(method = "doEntityOutline", at = @At("HEAD"), cancellable = true, require = 0)
    public void hookDoEntityOutline(CallbackInfo ci) {
        ci.cancel();
        RenderHelper.INSTANCE.doEntityOutline((LevelRenderer) (Object) this);
    }

    @Inject(method = "executeClassicTransparency", at = @At("HEAD"), cancellable = true, require = 0)
    private void taczexpands$skipTransparencyChain(ChunkSectionsToRender sections, FeatureRenderDispatcher.PreparedFrame frame, RenderPass pass, CallbackInfo ci) {
        if (SurfaceRenderer.isRendering() || Depth.INSTANCE.getDepthRendering()) {
            ci.cancel();
        }
    }

    @Override
    public Frustum taczexpands$getCullingFrustum() {
        return taczexpands$cullingFrustum;
    }

    @Override
    public void taczexpands$setCullingFrustum(Frustum frustum) {
        taczexpands$cullingFrustum = frustum;
    }

    @Override
    public Frustum taczexpands$getCapturedFrustum() {
        return taczexpands$capturedFrustum;
    }

    @Override
    public void taczexpands$setCapturedFrustum(Frustum frustum) {
        taczexpands$capturedFrustum = frustum;
    }

    @Override
    public boolean taczexpands$getCaptureFrustum() {
        return taczexpands$captureFrustum;
    }

    @Override
    public void taczexpands$setCaptureFrustum(boolean capture) {
        taczexpands$captureFrustum = capture;
    }

    @Override
    public LevelRenderState taczexpands$getLevelRenderState() {
        return taczexpands$levelRenderState();
    }

    @Unique
    private LevelRenderState taczexpands$levelRenderState() {
        return this.levelRenderState;
    }

    @Override
    public RenderTarget taczexpands$getMainTargetOverride() {
        return taczexpands$mainTargetOverride;
    }

    @Override
    public void taczexpands$setMainTargetOverride(RenderTarget target) {
        taczexpands$mainTargetOverride = target;
    }

    @Unique
    @Override
    public void taczexpands$renderDepth(FlashlightData flashlight, PoseStack poseStack, float partialTick,
            Camera camera, Matrix4f projection) {
        Minecraft mc = Minecraft.getInstance();
        LevelRenderer self = (LevelRenderer) (Object) this;
        LevelRenderState state = this.levelRenderState;
        if (mc.level == null || state == null) {
            return;
        }

        CameraRenderState cameraState = new CameraRenderState();
        camera.extractRenderState(cameraState, mc.getDeltaTracker());
        cameraState.cameraEntityPartialTicks = partialTick;
        cameraState.initialized = true;
        cameraState.projectionMatrix = new Matrix4f(projection);
        cameraState.viewRotationMatrix = camera.getViewRotationMatrix(new Matrix4f());
        Frustum frustum = camera.getCapturedFrustum() != null ? camera.getCapturedFrustum() : camera.getCullFrustum();
        cameraState.cullFrustum = frustum;
        cameraState.depthFar = flashlight.getRange();
        cameraState.hudFov = flashlight.getAngle();
        cameraState.fogType = FogType.NONE;
        state.cameraRenderState = cameraState;

        LevelExtractor extractor = mc.levelExtractor;
        RenderTarget previousTarget = this.taczexpands$mainTargetOverride;
        this.taczexpands$mainTargetOverride = flashlight.getDepthRenderTarget().getTextureTarget();
        try {
            extractor.extract(mc.getDeltaTracker(), camera, partialTick);
            FogRenderer fog = ((IAccessorGameRenderer) mc.gameRenderer).taczexpands$getFogRenderer();
            GpuBufferSlice fogSlice = fog.getBuffer(FogRenderer.FogMode.NONE);
            self.render(GraphicsResourceAllocator.UNPOOLED, false, cameraState,
                    fogSlice, new Vector4f(0.0f, 0.0f, 0.0f, 1.0f), false, false);
        } finally {
            this.taczexpands$mainTargetOverride = previousTarget;
        }
    }
}