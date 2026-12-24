package group.taczexpands.client.compat.iris;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import group.taczexpands.client.override.BeamRendererOverride;
import org.joml.Matrix4f;

/** Iris/Oculus is not required on Fabric, so the borrowed shader state only restores the matrices. */
public final class FlashlightShaderState {
    private final Matrix4f modelView = RenderSystem.getModelViewMatrixCopy();
    private final GpuBufferSlice projection = RenderSystem.getProjectionMatrixBuffer();
    private final ProjectionType projectionType = RenderSystem.getProjectionType();

    private FlashlightShaderState() {}

    public static FlashlightShaderState begin() {
        return new FlashlightShaderState();
    }

    public void restore() {
        RenderSystem.setProjectionMatrix(projection, projectionType);
        RenderSystem.getModelViewStack().set(modelView);
    }

    public static Matrix4f handProjection() {
        return new Matrix4f(BeamRendererOverride.lastProjectionMatrix);
    }
}