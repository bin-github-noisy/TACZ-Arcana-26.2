package group.taczexpands.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.BedrockAnimatedModel;
import com.tacz.guns.client.model.BedrockAttachmentModel;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import com.tacz.guns.client.model.functional.BeamRenderer;
import com.tacz.guns.client.resource.pojo.model.BedrockModelPOJO;
import com.tacz.guns.client.resource.pojo.model.BedrockVersion;
import group.taczexpands.client.config.ClientConfig;
import group.taczexpands.client.gui.ScopeManager;
import group.taczexpands.client.override.BeamRendererOverride;
import group.taczexpands.client.render.Flashlight;
import group.taczexpands.client.render.flashlight.FlashlightEmitterRenderer;
import group.taczexpands.client.render.flashlight.FlashlightLodRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import group.taczexpands.client.compat.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.List;

@Mixin(value = BedrockAttachmentModel.class, remap = false)
public abstract class MixinBedrockAttachmentModel extends BedrockAnimatedModel {
    @Unique
    private static final String TACZEXPANDS_RENDER =
            "submit(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/resources/Identifier;II)V";

    @Unique
    private static final String TACZEXPANDS_LASER_BEAM =
            "Lcom/tacz/guns/client/model/functional/BeamRenderer;renderLaserBeam(Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Ljava/util/List;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V";

    @Shadow
    private boolean isScope;

    @Shadow
    @Nullable
    private ItemStack currentGunItem;

    @Shadow
    @Nullable
    private ItemStack attachmentItem;

    @Unique
    private @Nullable List<BedrockPart> taczexpands$flashlightPaths;

    public MixinBedrockAttachmentModel(BedrockModelPOJO pojo, BedrockVersion version) {
        super(pojo, version);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    public void postInit(BedrockModelPOJO pojo, BedrockVersion version, CallbackInfo ci) {
        taczexpands$flashlightPaths = getPath(modelMap.get("flashlight"));
    }

    @Inject(method = TACZEXPANDS_RENDER, at = @At("HEAD"), remap = true)
    public void taczexpands$beginRender(ItemStack attachmentItem, ItemStack currentGunItem, PoseStack matrixStack,
            ItemDisplayContext transformType, SubmitNodeCollector collector, RenderType renderType,
            Identifier texture, int light, int overlay, CallbackInfo ci) {
        if (this.isScope) {
            ScopeManager.INSTANCE.setLastScopeModel((BedrockAttachmentModel) (Object) this);
        }
        this.currentGunItem = currentGunItem;
        this.attachmentItem = attachmentItem;
    }

    @Inject(method = TACZEXPANDS_RENDER, at = @At("TAIL"), remap = true)
    public void taczexpands$renderFlashlight(ItemStack attachmentItem, ItemStack currentGunItem, PoseStack matrixStack,
            ItemDisplayContext transformType, SubmitNodeCollector collector, RenderType renderType,
            Identifier texture, int light, int overlay, CallbackInfo ci) {
        if (taczexpands$flashlightPaths == null) return;
        if (currentGunItem == null || attachmentItem == null) return;
        MultiBufferSource.BufferSource bufferSource = MultiBufferSource.activeOrNull();
        if (bufferSource == null) bufferSource = new MultiBufferSource.BufferSource(collector);
        Flashlight.INSTANCE.renderHand(currentGunItem, attachmentItem, matrixStack, transformType, taczexpands$flashlightPaths);
        FlashlightEmitterRenderer.render(currentGunItem, matrixStack, transformType, taczexpands$flashlightPaths, bufferSource, 1.0f);
        FlashlightLodRenderer.mark(currentGunItem, attachmentItem);
    }

    @WrapOperation(method = TACZEXPANDS_RENDER, at = @At(value = "INVOKE", target = TACZEXPANDS_LASER_BEAM), remap = true)
    private void taczexpands$renderLaserBeam(ItemStack item, PoseStack poseStack, ItemDisplayContext context,
            List<BedrockPart> path, SubmitNodeCollector collector, Operation<Void> original) {
        if (ClientConfig.INSTANCE.getEnableAdvancedBeamRendering().get()
                && this.currentGunItem != null && this.attachmentItem != null) {
            MultiBufferSource.BufferSource buffers = MultiBufferSource.activeOrNull();
            if (buffers == null) buffers = new MultiBufferSource.BufferSource(collector);
            BeamRendererOverride.renderLaserBeam(this.currentGunItem, this.attachmentItem, poseStack, context, path, buffers);
        } else {
            original.call(item, poseStack, context, path, collector);
        }
    }
}