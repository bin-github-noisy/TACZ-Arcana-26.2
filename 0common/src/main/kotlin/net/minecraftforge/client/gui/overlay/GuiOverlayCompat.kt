package net.minecraftforge.client.gui.overlay

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.resources.Identifier

interface IGuiOverlay {
    fun render(gui: ForgeGui, guiGraphics: GuiGraphicsExtractor, partialTick: Float, screenWidth: Int, screenHeight: Int)
}

class ForgeGui(val minecraft: Minecraft) {
    companion object {
        val INSTANCE: ForgeGui by lazy { ForgeGui(Minecraft.getInstance()) }
    }

    fun setupOverlayRenderState(blend: Boolean, depthTest: Boolean) {
    }
}

class VanillaGuiOverlay private constructor(private val name: String) {
    fun id(): Identifier = Identifier.fromNamespaceAndPath("minecraft", name)

    companion object {
        val HELMET = VanillaGuiOverlay("helmet")
        val FROSTBITE = VanillaGuiOverlay("frostbite")
        val PORTAL = VanillaGuiOverlay("portal")
        val HOTBAR = VanillaGuiOverlay("hotbar")
        val EXPERIENCE_BAR = VanillaGuiOverlay("experience_bar")
        val CROSSHAIR = VanillaGuiOverlay("crosshair")
    }
}