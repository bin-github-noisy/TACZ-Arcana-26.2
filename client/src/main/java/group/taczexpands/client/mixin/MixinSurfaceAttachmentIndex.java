package group.taczexpands.client.mixin;

import com.tacz.guns.client.model.BedrockAttachmentModel;
import com.tacz.guns.client.resource.index.ClientAttachmentIndex;
import com.tacz.guns.client.resource.pojo.display.attachment.AttachmentDisplay;

import group.taczexpands.client.accessor.IAccessorSurfaceDisplay;
import group.taczexpands.client.render.surface.ModelTargets;
import group.taczexpands.client.render.surface.SurfaceConfig;

import net.minecraft.resources.ResourceLocation;

import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = ClientAttachmentIndex.class, remap = false)
public class MixinSurfaceAttachmentIndex implements IAccessorSurfaceDisplay {
    @Shadow private BedrockAttachmentModel attachmentModel;
    @Shadow private Pair<BedrockAttachmentModel, ResourceLocation> lodModel;
    @Unique private List<SurfaceConfig.Face> taczexpands$surfaceFaces = List.of();

    @Inject(method = "checkTextureAndModel", at = @At("TAIL"))
    private static void taczexpands$captureFaces(AttachmentDisplay display, ClientAttachmentIndex index,
            CallbackInfo ci) {
        ((MixinSurfaceAttachmentIndex) (Object) index).taczexpands$surfaceFaces =
                ((IAccessorSurfaceDisplay) (Object) display).taczexpands$getSurfaceFaces();
    }

    // Publish fully bound main and LOD models together once both have been created.
    @Inject(method = "checkLod", at = @At("TAIL"))
    private static void taczexpands$bindSurfaces(AttachmentDisplay display, ClientAttachmentIndex index,
            CallbackInfo ci) {
        MixinSurfaceAttachmentIndex self = (MixinSurfaceAttachmentIndex) (Object) index;
        ModelTargets.bind(self.attachmentModel, self.taczexpands$surfaceFaces);
        if (self.lodModel != null) {
            ModelTargets.bind(self.lodModel.getLeft(), self.taczexpands$surfaceFaces);
        }
    }

    @Override
    public List<SurfaceConfig.Face> taczexpands$getSurfaceFaces() {
        return taczexpands$surfaceFaces;
    }
}