package group.taczexpands.client.render.surface;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.blaze3d.vertex.PoseStack;
import group.taczexpands.client.accessor.IAccessorGameRenderer;
import group.taczexpands.client.accessor.IAccessorLevelRenderer;
import group.taczexpands.client.render.Depth;
import group.taczexpands.client.render.Flashlight;
import group.taczexpands.client.util.RenderHelper;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/** Draws one offscreen view and owns its transient pass state. Registry and scheduling live in SurfaceEngine. */
public final class SurfaceRenderer {
    private static SurfaceFeed active;
    private static boolean worldPass, cameraView, shaderView;
    private static SurfaceCameraPose activeCamera;
    private static final SurfaceCamera camera = new SurfaceCamera();
    private static ProjectionMatrixBuffer surfaceProjection;
    private static SurfaceBackend backend = SurfaceBackend.VANILLA;
    private static RenderTarget hudTargetOverride;
    private static ProjectionMatrixBuffer surfaceProjection() {
        if (surfaceProjection == null) {
            surfaceProjection = new ProjectionMatrixBuffer("taczexpands_surface_camera");
        }
        return surfaceProjection;
    }

    private static final Matrix4f currentProjection = new Matrix4f();

    private SurfaceRenderer() {}

    static Matrix4f currentProjection() {
        return currentProjection;
    }

    public static RenderTarget getHudTargetOverride() {
        return hudTargetOverride;
    }

    static void setHudTargetOverride(RenderTarget target) {
        hudTargetOverride = target;
    }

    static void installBackend(SurfaceBackend integration) {
        if (active != null) throw new IllegalStateException("Cannot replace backend during a surface draw");
        backend = Objects.requireNonNull(integration);
    }
    static void configureCameraViews(boolean enabled) { backend.configureCameraViews(enabled); }
    static void releaseViews() { backend.release(); }

    public static SurfaceFeed activeFeed() {
        return active;
    }

    public static boolean isRendering() {
        return active != null;
    }

    public static boolean secondaryPass() {
        return isRendering() || Depth.INSTANCE.getDepthRendering();
    }

    public static boolean isWorldPass() {
        return worldPass;
    }

    public static SurfaceCamera camera() {
        return camera;
    }

    public static RenderTarget target() {
        return active == null ? null : worldPass ? active.viewTarget() : active.target();
    }

    static void endView() {
        active = null;
        worldPass = false;
        cameraView = false;
        shaderView = false;
        activeCamera = null;
    }

    public static boolean isCameraView() { return cameraView; }
    public static boolean isShaderView() { return shaderView; }

    public static boolean cameraPass() {
        return cameraView && !SurfaceHud.isDrawing();
    }
    public static boolean shaderPass() {
        return worldPass && shaderView;
    }
    public static float cameraDistance() { return activeCamera == null ? 0 : activeCamera.distance(); }
    public static String vision() { return cameraPass() ? activeCamera.vision() : "normal"; }

    static void prepare(SurfaceFeed feed, float partialTick, long now) {
        feed.resolveCamera(partialTick, now);
        if (feed.cameraPose() != null) feed.cameraFailure(backend.cameraUnavailableReason());
    }

    static void updateLight(float partialTick) {
        ((IAccessorGameRenderer) Minecraft.getInstance().gameRenderer).taczexpands$updateLightmap(partialTick);
    }

    static void clearTarget(RenderTarget target, float alpha) {
        GpuTexture color = target.getColorTexture();
        if (color == null) return;
        RenderSystem.getDevice()
                .createCommandEncoder()
                .clearColorAndDepthTextures(
                        color, new Vector4f(0, 0, 0, alpha), target.hasDepth() ? target.getDepthTexture() : null, 0.0);
    }

    static void update(SurfaceFeed feed, float partialTick, long nanos, Set<String> feedIds) {
        if (active != null) throw new IllegalStateException("Nested surface render");
        long start = System.nanoTime();
        prepare(feed, partialTick, start);
        boolean renderCamera = feed.cameraPose() != null && feed.cameraFailure() == null;
        SurfaceBackend passBackend = renderCamera ? backend : SurfaceBackend.VANILLA;
        boolean renderShaders = renderCamera && backend.usesShaders(feed.cameraSpec());
        try (var state = new SurfaceRenderState(renderCamera, partialTick, passBackend)) {
            feed.allocate();
            active = feed;
            activeCamera = renderCamera ? feed.cameraPose() : null;
            cameraView = renderCamera;
            shaderView = renderShaders;
            passBackend.beginView();
            clearTarget(feed.target(), renderCamera ? 1.0f : 0.0f);
            if (renderCamera) renderWorld(feed, partialTick, nanos);
            composite(feed, renderCamera, feedIds);
            feed.recordUpdate();
        } catch (RuntimeException exception) {
            // Attach the feed ID while preserving the cause and suppressed cleanup exceptions.
            throw new IllegalStateException("Rendering surface '" + feed.id() + "'", exception);
        } finally {
            feed.recordRenderTime(System.nanoTime() - start);
        }
    }

    private static void renderWorld(SurfaceFeed feed, float partialTick, long nanos) {
        Minecraft mc = Minecraft.getInstance();
        SurfaceCameraPose spec = activeCamera;
        feed.allocateView();
        worldPass = true;
        camera.configure(spec, partialTick, feed.boneCamera());
        float aspect = (float) feed.definition().width() / feed.definition().height();
        Matrix4f projection =
                new Matrix4f()
                        .perspective(
                                (float) Math.toRadians(spec.fov()), aspect, 0.05f, spec.distance());
        currentProjection.set(projection);

        LevelRenderer levelRenderer = mc.levelRenderer;
        LevelRenderState levelState = ((IAccessorLevelRenderer) levelRenderer).taczexpands$getLevelRenderState();
        if (levelState == null) return;

        updateLight(partialTick);

        CameraRenderState cameraState = levelState.cameraRenderState;
        if (cameraState == null) {
            cameraState = new CameraRenderState();
            levelState.cameraRenderState = cameraState;
        }
        camera.extractRenderState(cameraState, mc.getDeltaTracker());
        cameraState.cameraEntityPartialTicks = partialTick;
        cameraState.initialized = true;
        cameraState.projectionMatrix = new Matrix4f(projection);
        Matrix4f viewRotation = camera.getViewRotationMatrix(new Matrix4f());
        cameraState.viewRotationMatrix = viewRotation;
        Vec3 pos = camera.position();
        Frustum frustum = new Frustum(projection, new Matrix4f(viewRotation));
        frustum.prepare(pos.x, pos.y, pos.z);
        cameraState.cullFrustum = frustum;
        cameraState.depthFar = spec.distance();
        cameraState.hudFov = spec.fov();
        cameraState.fogType = FogType.NONE;

        mc.levelExtractor.extract(mc.getDeltaTracker(), camera, partialTick);

        GpuBufferSlice projectionSlice = surfaceProjection().getBuffer(projection);
        RenderSystem.setProjectionMatrix(projectionSlice, ProjectionType.PERSPECTIVE);
        FogRenderer fog = ((IAccessorGameRenderer) mc.gameRenderer).taczexpands$getFogRenderer();
        GpuBufferSlice fogSlice = fog.getBuffer(FogRenderer.FogMode.NONE);

        IAccessorLevelRenderer accessor = (IAccessorLevelRenderer) levelRenderer;
        RenderTarget previousTarget = accessor.taczexpands$getMainTargetOverride();
        accessor.taczexpands$setMainTargetOverride(feed.viewTarget());
        Profiler.get().push("arcana_surface_camera");
        try {
            levelRenderer.render(
                    GraphicsResourceAllocator.UNPOOLED,
                    false,
                    cameraState,
                    fogSlice,
                    new Vector4f(0.0f, 0.0f, 0.0f, 1.0f),
                    false,
                    false);
            if (Flashlight.INSTANCE.hasPreparedLights()) {
                var light = feed.flashlight();
                Flashlight.INSTANCE.composite(
                        partialTick, new PoseStack(), feed.viewTarget(), light.getChain(), light.getDepthBackup());
            }
        } finally {
            Profiler.get().pop();
            accessor.taczexpands$setMainTargetOverride(previousTarget);
        }
    }

    private static void composite(SurfaceFeed feed, boolean renderCamera, Set<String> feedIds) {
        worldPass = false;
        if (renderCamera) {
            RenderHelper.INSTANCE.blitScope(
                    feed.definition().width(),
                    feed.definition().height(),
                    true,
                    feed.viewTarget(),
                    feed.target());
        }
        SurfaceHud.render(feed, feedIds);
    }

}