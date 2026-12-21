package group.taczexpands.client.mixin;

import group.taczexpands.client.render.Depth;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ItemFeatureRenderer.class)
public class MixinItemRenderer {
    @Inject(method = "buildGroup", at = @At("HEAD"), cancellable = true, require = 0)
    public void buildGroup(FeatureFrameContext context,
            List<ItemFeatureRenderer.Submit> submits, CallbackInfo ci) {
        if (Depth.INSTANCE.getDepthRendering())
            ci.cancel();
    }
}