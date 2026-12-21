package group.taczexpands.client.entity

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import group.taczexpands.client.compat.MultiBufferSource
import group.taczexpands.common.entity.CustomDisplayEntity
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.state.EntityRenderState
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.util.Mth
import net.minecraft.world.item.ItemDisplayContext

class CustomDisplayEntityRenderer(context: EntityRendererProvider.Context) :
    EntityRenderer<CustomDisplayEntity, CustomDisplayEntityRenderer.CustomDisplayRenderState>(context) {

    init {
        shadowRadius = 0f
    }

    class CustomDisplayRenderState : EntityRenderState() {
        var yRot = 0f
        var xRot = 0f
        var instance: CustomDisplayInstance? = null
    }

    override fun createRenderState(): CustomDisplayRenderState {
        return CustomDisplayRenderState()
    }

    override fun extractRenderState(entity: CustomDisplayEntity, state: CustomDisplayRenderState, partialTick: Float) {
        super.extractRenderState(entity, state, partialTick)
        state.yRot = Mth.lerp(partialTick, entity.yRotO, entity.yRot)
        state.xRot = Mth.lerp(partialTick, entity.xRotO, entity.xRot)
        state.instance = CustomDisplayManager.getInstance(entity)
    }

    override fun shouldShowName(pEntity: CustomDisplayEntity, pDistanceToCameraSq: Double): Boolean {
        return false
    }

    override fun submit(
        state: CustomDisplayRenderState,
        poseStack: PoseStack,
        collector: SubmitNodeCollector,
        cameraRenderState: CameraRenderState
    ) {
        val instance = state.instance ?: return
        instance.controller?.update()
        poseStack.pushPose()
        poseStack.mulPose(Axis.YP.rotationDegrees(state.yRot - 180.0f))
        poseStack.mulPose(Axis.XP.rotationDegrees(state.xRot))
        poseStack.translate(0.0, 1.5, 0.0)
        poseStack.scale(-1f, -1f, 1f)
        MultiBufferSource.withCollector(collector, Runnable {
            instance.model.render(
                poseStack,
                ItemDisplayContext.GROUND,
                RenderTypes.entityTranslucent(instance.textureID),
                state.lightCoords,
                OverlayTexture.NO_OVERLAY
            )
        })
        poseStack.popPose()
    }
}