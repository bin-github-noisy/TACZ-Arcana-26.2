package group.taczexpands.client.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import group.taczexpands.client.render.surface.SurfaceRenderer;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GuiRenderer.class)
public abstract class MixinGuiRenderer {
    @Redirect(method = "draw", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;mainRenderTarget()Lcom/mojang/blaze3d/pipeline/RenderTarget;"),
            require = 0)
    private RenderTarget taczexpands$redirectMainRenderTarget(GameRenderer gameRenderer) {
        RenderTarget override = SurfaceRenderer.getHudTargetOverride();
        return override != null ? override : gameRenderer.mainRenderTarget();
    }
}