package group.taczexpands.client.render.flashlight;

import group.taczexpands.client.accessor.IAccessorGameRenderer;
import group.taczexpands.client.accessor.IAccessorLevelRenderer;
import group.taczexpands.client.compat.RendererPresence;
import group.taczexpands.client.compat.iris.FlashlightShaderState;
import group.taczexpands.client.override.BeamRendererOverride;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import org.joml.Matrix4f;

/** Render state borrowed by the flashlight's depth view. */
public final class FlashlightDepthState {
    /** Keep post-effect mode caching and the separate alpha factors in agreement. */
    public static void prepareOutlineBlend() {
    }

    private final Minecraft minecraft = Minecraft.getInstance();
    private final Camera entityCamera = minecraft.getEntityRenderDispatcher().camera;
    private final boolean renderHand =
            ((IAccessorGameRenderer) minecraft.gameRenderer).taczexpands$getRenderHand();
    private final Matrix4f beamProjection = new Matrix4f(BeamRendererOverride.lastProjectionMatrix);
    private final Matrix4f beamView = new Matrix4f(BeamRendererOverride.lastViewMatrix);
    private final IAccessorLevelRenderer levelRenderer = (IAccessorLevelRenderer) minecraft.levelRenderer;
    private final Frustum cullingFrustum = levelRenderer.taczexpands$getCullingFrustum();
    private final Frustum capturedFrustum = levelRenderer.taczexpands$getCapturedFrustum();
    private final boolean captureFrustum = levelRenderer.taczexpands$getCaptureFrustum();
    private final FlashlightShaderState shaderState =
            RendererPresence.OCULUS_PRESENT ? FlashlightShaderState.begin() : null;

    private FlashlightDepthState() {
    }

    public static FlashlightDepthState begin() {
        return new FlashlightDepthState();
    }

    public static Matrix4f handProjection() {
        return RendererPresence.OCULUS_PRESENT
                ? FlashlightShaderState.handProjection()
                : new Matrix4f(BeamRendererOverride.lastProjectionMatrix);
    }

    public void restore() {
        try {
            if (shaderState != null) shaderState.restore();
        } finally {
            levelRenderer.taczexpands$setCaptureFrustum(captureFrustum);
            levelRenderer.taczexpands$setCapturedFrustum(capturedFrustum);
            levelRenderer.taczexpands$setCullingFrustum(cullingFrustum);
            BeamRendererOverride.lastViewMatrix = beamView;
            BeamRendererOverride.lastProjectionMatrix = beamProjection;
            ((IAccessorGameRenderer) minecraft.gameRenderer)
                    .taczexpands$setRenderHand(renderHand);
            minecraft.getEntityRenderDispatcher().camera = entityCamera;
        }
    }
}