package group.taczexpands.client.util

import com.mojang.blaze3d.PrimitiveTopology
import com.mojang.blaze3d.ProjectionType
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.textures.FilterMode
import com.mojang.blaze3d.vertex.*
import group.taczexpands.client.compat.LegacyRenderSystem
import com.tacz.guns.client.model.FunctionalBedrockPart
import com.tacz.guns.client.model.bedrock.BedrockModel
import com.tacz.guns.client.model.bedrock.BedrockPart
import com.tacz.guns.client.resource.pojo.model.BedrockModelPOJO
import com.tacz.guns.client.resource.pojo.model.BonesItem
import com.tacz.guns.util.RenderHelper
import group.taczexpands.client.TACZExpandsClient
import group.taczexpands.client.compat.RenderTargetStencilCompat
import group.taczexpands.client.mixin.accessor.IAccessorBedrockPart
import group.taczexpands.client.mixin.accessor.IAccessorBonesItem
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.Projection
import net.minecraft.client.renderer.ProjectionMatrixBuffer
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.client.renderer.StagedVertexBuffer
import org.joml.Matrix4f
import org.joml.Vector4fc
import org.lwjgl.opengl.GL11
import java.util.Optional
import java.util.OptionalDouble

object RenderHelper {
    private val scopeProjection by lazy { Projection() }
    private val scopeProjectionBuffer by lazy { ProjectionMatrixBuffer("taczexpands_scope") }
    private var scopeStaged: StagedVertexBuffer? = null

    fun copy(from: RenderTarget, to: RenderTarget) {
        RenderSystem.assertOnRenderThread()
        val width = minOf(from.width, to.width)
        val height = minOf(from.height, to.height)
        if (width <= 0 || height <= 0) return
        val fromTexture = from.getColorTexture() ?: return
        val toTexture = to.getColorTexture() ?: return
        RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(
            fromTexture,
            toTexture,
            0,
            0,
            0,
            0,
            0,
            width,
            height
        )
    }

    fun blitScope(width: Int, height: Int, disableBlend: Boolean, target: RenderTarget, output: RenderTarget? = null) {
        val tint = when {
            TACZExpandsClient.shouldUseThermalImaging(true) -> Triple(65, 65, 130)
            TACZExpandsClient.shouldUseNightVision(true) -> Triple(179, 255, 179)
            else -> Triple(255, 255, 255)
        }
        blitTexture(width, height, target, output ?: Minecraft.getInstance().gameRenderer.mainRenderTarget(), tint)
    }

    private fun _blitToScreen(width: Int, height: Int, disableBlend: Boolean, target: RenderTarget) {
        blitTexture(width, height, target, Minecraft.getInstance().gameRenderer.mainRenderTarget(), Triple(255, 255, 255))
    }

    private fun blitTexture(width: Int, height: Int, source: RenderTarget, output: RenderTarget, tint: Triple<Int, Int, Int>) {
        RenderSystem.assertOnRenderThread()
        if (width <= 0 || height <= 0) return
        val sourceView = source.getColorTextureView() ?: return
        val outputView = output.getColorTextureView() ?: return
        val staged = scopeStaged ?: StagedVertexBuffer({ "taczexpands_scope_blit" }, 256).also { scopeStaged = it }
        staged.endDraw()
        val draw = staged.appendDraw(DefaultVertexFormat.POSITION_TEX_COLOR, PrimitiveTopology.QUADS)
        val builder = staged.getVertexBuilder(draw)
        val (r, g, b) = tint
        val u = source.width.toFloat()
        val v = source.height.toFloat()
        builder.addVertex(0.0f, height.toFloat(), 0.0f).setUv(0.0f, 0.0f).setColor(r, g, b, 255)
        builder.addVertex(width.toFloat(), height.toFloat(), 0.0f).setUv(u, 0.0f).setColor(r, g, b, 255)
        builder.addVertex(width.toFloat(), 0.0f, 0.0f).setUv(u, v).setColor(r, g, b, 255)
        builder.addVertex(0.0f, 0.0f, 0.0f).setUv(0.0f, v).setColor(r, g, b, 255)
        staged.endDraw()
        staged.upload()
        val info = staged.getExecuteInfo(draw) ?: return
        scopeProjection.setupOrtho(1000.0f, 11000.0f, width.toFloat(), height.toFloat(), true)
        val projectionSlice = scopeProjectionBuffer.getBuffer(scopeProjection)
        RenderSystem.backupProjectionMatrix()
        RenderSystem.setProjectionMatrix(projectionSlice, ProjectionType.ORTHOGRAPHIC)
        val transforms = RenderSystem.getDynamicUniforms().writeTransform(Matrix4f().setTranslation(0.0f, 0.0f, -2000.0f))
        val pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
            { "taczexpands_scope_blit" },
            outputView,
            Optional.empty<Vector4fc>(),
            if (output.useDepth) output.getDepthTextureView() else null,
            OptionalDouble.empty()
        )
        try {
            RenderSystem.bindDefaultUniforms(pass)
            pass.setUniform("DynamicTransforms", transforms)
            pass.setPipeline(RenderPipelines.GUI_TEXTURED)
            pass.setVertexBuffer(0, info.vertexBuffer().slice())
            pass.bindTexture("Sampler0", sourceView, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST))
            pass.setIndexBuffer(info.indexBuffer(), info.indexType())
            pass.drawIndexed(info.indexCount(), 1, info.firstIndex(), info.baseVertex(), 0)
        } finally {
            pass.close()
            RenderSystem.restoreProjectionMatrix()
        }
    }

    fun doEntityOutline(levelRenderer: LevelRenderer) {
        val target = levelRenderer.entityOutlineTarget() ?: return
        val window = Minecraft.getInstance().window
        val shouldEnableStencil = TACZExpandsClient.isAdvancedRendering() && !TACZExpandsClient.patchMainTargetDraw
        if (shouldEnableStencil) {
            LegacyRenderSystem.stencilFunc(GL11.GL_EQUAL, 0, 0xff)
            LegacyRenderSystem.stencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP)
        }
        _blitToScreen(window.width, window.height, false, target)
        if (shouldEnableStencil) {
            LegacyRenderSystem.stencilFunc(GL11.GL_ALWAYS, 0, 0xff)
        }
    }

    fun fitStencil(source: RenderTarget, sample: RenderTarget) {
        if (RenderTargetStencilCompat.isStencilEnabled(source) != RenderTargetStencilCompat.isStencilEnabled(sample)) {
            if (RenderTargetStencilCompat.isStencilEnabled(sample)) {
                RenderTargetStencilCompat.enableStencil(source)
            } else {
                RenderTargetStencilCompat.disableStencil(source)
                source.resize(source.width, source.height)
            }
        }
    }

    fun patchBedrockModel(pojo: BedrockModelPOJO) {

        pojo.geometryModelNew?.bones?.let {
            patchBones(it)
        }

        pojo.geometryModelLegacy?.bones?.let {
            patchBones(it)
        }
    }

    fun patchBones(list: MutableList<BonesItem>) {
        mirror(list, "laser_pos", "module_pos")
        mirror(list, "laser_default", "module_default")
        copy(list, "refit_view", "refit_module_view")
    }

    fun copy(list: MutableList<BonesItem>, old: String, new: String) {
        list.firstOrNull { it.name == old }?.let { oldBones ->
            if (list.firstOrNull { it.name == new } != null) return@let

            val newBones = BonesItem()

            newBones as IAccessorBonesItem

            newBones.cubes = oldBones.cubes
            newBones.name = new
            newBones.pivot = cloneList(oldBones.pivot)
            newBones.rotation = cloneList(oldBones.rotation)
            newBones.parent = oldBones.parent
            newBones.isMirror = oldBones.isMirror

            list.add(newBones)
        }
    }

    fun mirror(list: MutableList<BonesItem>, old: String, new: String) {
        list.firstOrNull { it.name == old }?.let { oldBones ->
            if (list.firstOrNull { it.name == new } != null) return@let

            val newBones = BonesItem()

            newBones as IAccessorBonesItem

            newBones.cubes = oldBones.cubes
            newBones.name = new
            newBones.pivot = cloneList(oldBones.pivot)
            newBones.rotation = cloneList(oldBones.rotation)
            newBones.parent = oldBones.parent
            newBones.isMirror = oldBones.isMirror

            if (newBones.pivot != null && newBones.pivot.size > 0) {
                newBones.pivot[0] = -newBones.pivot[0]
            }

            if (newBones.rotation != null && newBones.rotation.size >= 3) {
                newBones.rotation[1] = -newBones.rotation[1]
                newBones.rotation[2] = -newBones.rotation[2]
            }

            list.add(newBones)
        }
    }

    fun <T> cloneList(old: MutableList<T>?): MutableList<T>? {
        if (old == null) return null
        return old.toMutableList()
    }

}