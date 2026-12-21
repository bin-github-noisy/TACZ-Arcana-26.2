package group.taczexpands.client.compat;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

public final class LegacyRenderSystem {
    private LegacyRenderSystem() {
    }

    public static void assertOnRenderThread() {
        RenderSystem.assertOnRenderThread();
    }

    public static Matrix4f getModelViewMatrix() {
        return RenderSystem.getModelViewMatrixCopy();
    }

    public static Matrix4fStack getModelViewStack() {
        return RenderSystem.getModelViewStack();
    }

    public static void applyModelViewMatrix() {
    }

    public static void enableScissor(int x, int y, int width, int height) {
        RenderSystem.enableScissorForRenderTypeDraws(x, y, width, height);
    }

    public static void disableScissor() {
        RenderSystem.disableScissorForRenderTypeDraws();
    }

    public static void blendFunc(SourceFactor source, DestFactor destination) {
    }

    public static void clear(int mask, boolean onOsx) {
    }

    public static void clearStencil(int value) {
    }

    public static void colorMask(boolean red, boolean green, boolean blue, boolean alpha) {
    }

    public static void defaultBlendFunc() {
    }

    public static void depthMask(boolean value) {
    }

    public static void disableDepthTest() {
    }

    public static void enableBlend() {
    }

    public static void enableDepthTest() {
    }

    public static void setShaderColor(float red, float green, float blue, float alpha) {
    }

    public static void setShaderTexture(int slot, Identifier texture) {
    }

    public static void stencilFunc(int function, int reference, int mask) {
    }

    public static void stencilMask(int mask) {
    }

    public static void stencilOp(int stencilFail, int depthFail, int depthPass) {
    }

    public enum SourceFactor {
        SRC_ALPHA
    }

    public enum DestFactor {
        ONE_MINUS_SRC_ALPHA
    }
}