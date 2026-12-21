package group.taczexpands.client.gui

import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import com.mojang.serialization.JsonOps
import com.tacz.guns.api.TimelessAPI
import com.tacz.guns.api.item.IAmmo
import com.tacz.guns.api.item.IGun
import group.taczexpands.client.compat.GuiGraphics
import com.tacz.guns.client.gui.GunSmithTableScreen
import com.tacz.guns.client.gui.preview.GunPreviewRenderState
import group.taczexpands.common.TACZExpandsCommon
import group.taczexpands.common.accessor.IAccessorPreview
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.renderer.item.TrackingItemStackRenderState
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentSerialization
import net.minecraft.resources.Identifier
import net.minecraft.util.FormattedCharSequence
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraftforge.client.event.ScreenEvent
import group.taczexpands.common.eventbus.SubscribeEvent
import kotlin.jvm.optionals.getOrNull


object ItemPreviewManager {
    val PREVIEW_BACK_TEXTURE = Identifier.fromNamespaceAndPath(TACZExpandsCommon.MODID, "textures/gui/preview_back.png")
    val PREVIEW_FRONT_TEXTURE = Identifier.fromNamespaceAndPath(TACZExpandsCommon.MODID, "textures/gui/preview_front.png")

    @SubscribeEvent
    fun onScreenRenderPost(event: ScreenEvent.Render.Post) {
        val screen = event.screen
        if (screen is AbstractContainerScreen<*>) {
            val slot = screen.hoveredSlot ?: return
            val itemStack = slot.item

            var preview: IAccessorPreview? = null
            val iGun = IGun.getIGunOrNull(itemStack)
            if (iGun != null) {
                preview = TimelessAPI.getCommonGunIndex(iGun.getGunId(itemStack)).getOrNull()?.pojo as? IAccessorPreview
            }

            if (preview == null) {
                val iAmmo = IAmmo.getIAmmoOrNull(itemStack)
                if (iAmmo != null) {
                    preview = TimelessAPI.getCommonAmmoIndex(iAmmo.getAmmoId(itemStack)).getOrNull()?.pojo as? IAccessorPreview
                }
            }

            if (preview == null || !preview.`taczexpands$shouldPreview`()) return


            doRender(screen, event, itemStack, preview)

        }
    }

    fun doRender(screen: AbstractContainerScreen<*>, event: ScreenEvent.Render.Post, itemStack: ItemStack, preview: IAccessorPreview) {
        val panelWidth = 134
        val panelHeight = 210

        val x = screen.leftPos - panelWidth - 2
        val y = screen.topPos - 50
        val guiGraphics = GuiGraphics(event.guiGraphics)
        val poseStack = guiGraphics.pose()
        val mc = Minecraft.getInstance()
        val font = mc.font

        poseStack.pushPose()
        poseStack.translate(0.0f, 0.0f, 1000.0f)

        guiGraphics.blit(PREVIEW_BACK_TEXTURE, x, y, 0, 0, panelWidth, panelHeight)

        renderLeftModel(guiGraphics, itemStack, x, y, preview.`taczexpands$getPreviewScale`(), preview.`taczexpands$getPreviewOffset`())

        poseStack.pushPose()
        poseStack.translate(0.0f, 0.0f, 1000.0f)
        guiGraphics.blit(PREVIEW_FRONT_TEXTURE, x, y, 0, 0, panelWidth, panelHeight)
        GunSmithTableScreen.drawModCenteredString(guiGraphics.extractor(),
            font,
            Component.translatable("gui.tacz.gun_smith_table.preview"),
            x + 108,
            y + 5,
            0x555555)

        val maxPhysicalWidth = 122

        val titleScale = 0.75f
        val previewTitle = getHardLines(preview.`taczexpands$getPreviewTitle`(), titleScale, maxPhysicalWidth, font)

        val detailScale = 0.5f
        val previewDetail = getHardLines(preview.`taczexpands$getPreviewDetail`(), detailScale, maxPhysicalWidth, font)

        val startX = x + 6.0f
        val startY = y + 72.0f

        val lineSpacing = 2.0f


        poseStack.pushPose()

        poseStack.translate(startX, startY, 0.0f)
        poseStack.scale(titleScale, titleScale, 1.0f)

        var titleTotalHeight = 0.0f
        for (line in previewTitle) {
            guiGraphics.drawString(font, line, 0, titleTotalHeight.toInt(), -0x1, false)
            titleTotalHeight += font.lineHeight
        }
        poseStack.popPose()


        val detailPhysicalY = startY + (titleTotalHeight * titleScale) + lineSpacing

        poseStack.pushPose()

        poseStack.translate(startX, detailPhysicalY, 0.0f)
        poseStack.scale(detailScale, detailScale, 1.0f)

        var detailTotalHeight = 0.0f
        for (line in previewDetail) {
            guiGraphics.drawString(font, line, 0, detailTotalHeight.toInt(), -0x1, false)
            detailTotalHeight += font.lineHeight
        }
        poseStack.popPose()

        poseStack.popPose()
        poseStack.popPose()
    }

    fun getHardLines(rawText: String?, scale: Float, maxWidth: Int, font: Font): List<FormattedCharSequence> {
        val adjustedWidth = (maxWidth / scale).toInt()
        if (rawText == null) return font.split(Component.translatable("gui.tacz.gun_smith_table.error"), adjustedWidth)

        val component = try {
            ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(rawText)).result().orElse(null)
        } catch (e: JsonParseException) {
            null
        }

        if (component != null) {
            return font.split(component, adjustedWidth)
        }


        return font.split(Component.translatable(rawText), adjustedWidth)
    }


    private fun renderLeftModel(guiGraphics: GuiGraphics, stack: ItemStack, leftPos: Int, topPos: Int, scale: Float, offset: FloatArray) {
        val rotationPeriodMs = 8000f
        val startX: Int = leftPos + 3
        val startY: Int = topPos + 3
        val width = 128
        val height = 63
        val rotPitch = 15f

        val rot = (System.currentTimeMillis() % rotationPeriodMs.toInt()).toFloat() * (360f / rotationPeriodMs)

        val mc = Minecraft.getInstance()
        val itemStackRenderState = TrackingItemStackRenderState()
        mc.itemModelResolver.updateForTopItem(itemStackRenderState, stack, ItemDisplayContext.FIXED, mc.level, null, 0)

        guiGraphics.enableScissor(startX, startY, startX + width, startY + height)
        guiGraphics.submitPictureInPictureRenderState(
            GunPreviewRenderState(
                itemStackRenderState,
                startX,
                startY,
                startX + width,
                startY + height,
                scale,
                rotPitch,
                rot,
                offset[0],
                offset[1],
                null
            )
        )
        guiGraphics.disableScissor()
    }
}