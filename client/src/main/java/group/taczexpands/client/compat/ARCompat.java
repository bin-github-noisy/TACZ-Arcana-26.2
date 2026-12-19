package group.taczexpands.client.compat;

import com.mojang.blaze3d.vertex.VertexConsumer;

/** Accelerated Rendering is not available on Fabric, so every hook is a no-op. */
public final class ARCompat {
    private ARCompat() {}

    public static boolean isAccelerated(VertexConsumer consumer) {
        return false;
    }

    public static void setRenderLayer(int layer) {
    }

    public static void resetRenderLayer() {
    }

    public static void setRenderBeforeFunction(Runnable function) {
    }

    public static void resetRenderBeforeFunction() {
    }

    public static void setRenderAfterFunction(Runnable function) {
    }

    public static void resetRenderAfterFunction() {
    }

    public static void disableAcceleration() {
    }

    public static void resetAcceleration() {
    }
}