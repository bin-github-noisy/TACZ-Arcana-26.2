package group.taczexpands.client.render.surface;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;

/** Render-thread scope. Mandatory state is restored before optional backend work can fail. */
final class SurfaceRenderState implements AutoCloseable {
    private final Matrix4f modelView = RenderSystem.getModelViewMatrixCopy();
    private final GpuBufferSlice projection = RenderSystem.getProjectionMatrixBuffer();
    private final ProjectionType projectionType = RenderSystem.getProjectionType();
    private final boolean camera;
    private final SurfaceBackend backend;
    private final float partialTick;

    SurfaceRenderState(boolean camera, float partialTick, SurfaceBackend backend) {
        this.camera = camera;
        this.backend = backend;
        this.partialTick = partialTick;
    }

    @Override
    public void close() {
        SurfaceRenderer.endView();
        RenderSystem.setProjectionMatrix(projection, projectionType);
        RenderSystem.getModelViewStack().set(modelView);
        try {
            if (camera) {
                SurfaceRenderer.updateLight(partialTick);
            }
        } finally {
            try {
                backend.endView();
                backend.restoreMain();
            } finally {
            }
        }
    }
}