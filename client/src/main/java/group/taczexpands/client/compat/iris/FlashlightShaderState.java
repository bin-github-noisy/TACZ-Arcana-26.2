package group.taczexpands.client.compat.iris;

import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;

/** Iris/Oculus is not required on Fabric, so the borrowed shader state is a no-op. */
public final class FlashlightShaderState {
    private final Matrix4f modelView = new Matrix4f(RenderSystem.getModelViewMatrix());
    private final Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());

    private FlashlightShaderState() {}

    public static FlashlightShaderState begin() {
        return new FlashlightShaderState();
    }

    public void restore() {
        RenderSystem.setProjectionMatrix(projection, com.mojang.blaze3d.vertex.VertexSorting.ORTHOGRAPHIC_Z);
        RenderSystem.getModelViewStack().last().pose().set(modelView);
        RenderSystem.applyModelViewMatrix();
    }

    public static Matrix4f handProjection() {
        return new Matrix4f(RenderSystem.getProjectionMatrix());
    }
}