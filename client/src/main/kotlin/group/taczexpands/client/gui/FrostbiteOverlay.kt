package group.taczexpands.client.gui

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.resources.Identifier
import net.minecraftforge.client.gui.overlay.ForgeGui
import net.minecraftforge.client.gui.overlay.IGuiOverlay

object FrostbiteOverlay : IGuiOverlay {
    val POWDER_SNOW_OUTLINE_LOCATION: Identifier = Identifier.withDefaultNamespace("textures/misc/powder_snow_outline.png")

    var time = 0
    fun onClientTick() {
        if (time > 0) {
            time--
        }
    }

    override fun render(gui: ForgeGui, guiGraphics: GuiGraphicsExtractor, partialTick: Float, screenWidth: Int, screenHeight: Int) {
        val player = Minecraft.getInstance().player ?: return
        if (player.ticksFrozen > 0) return
        if (time <= 0) return
        renderTextureOverlay(guiGraphics, POWDER_SNOW_OUTLINE_LOCATION, 1.0f, screenWidth, screenHeight)
    }

    fun renderTextureOverlay(graphics: GuiGraphicsExtractor, texture: Identifier, alpha: Float, screenWidth: Int, screenHeight: Int) {
        val color = ((alpha.coerceIn(0f, 1f) * 255).toInt() shl 24) or 0xFFFFFF
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 0f, 0f,
            screenWidth, screenHeight, screenWidth, screenHeight, screenWidth, screenHeight, color)
    }
}