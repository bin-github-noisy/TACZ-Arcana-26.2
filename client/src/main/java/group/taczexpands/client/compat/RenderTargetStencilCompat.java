package group.taczexpands.client.compat;

import cn.sh1rocu.tacz.api.mixin.RenderTargetStencil;
import com.mojang.blaze3d.pipeline.RenderTarget;

public final class RenderTargetStencilCompat {
    private RenderTargetStencilCompat() {
    }

    public static boolean isStencilEnabled(RenderTarget target) {
        return ((RenderTargetStencil) (Object) target).tacz$isStencilEnabled();
    }

    public static void enableStencil(RenderTarget target) {
        ((RenderTargetStencil) (Object) target).tacz$enableStencil();
    }

    public static void disableStencil(RenderTarget target) {
        try {
            var field = RenderTarget.class.getDeclaredField("stencilEnabled");
            field.setAccessible(true);
            field.setBoolean(target, false);
        } catch (ReflectiveOperationException ignored) {
        }
    }
}