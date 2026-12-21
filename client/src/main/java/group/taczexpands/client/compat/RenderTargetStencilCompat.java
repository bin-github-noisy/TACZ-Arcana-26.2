package group.taczexpands.client.compat;

import com.mojang.blaze3d.pipeline.RenderTarget;

public final class RenderTargetStencilCompat {
    private RenderTargetStencilCompat() {
    }

    public static boolean isStencilEnabled(RenderTarget target) {
        return false;
    }

    public static void enableStencil(RenderTarget target) {
    }

    public static void disableStencil(RenderTarget target) {
    }
}