package net.minecraftforge.client.gui.overlay

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation

interface IGuiOverlay {
    fun render(gui: ForgeGui, guiGraphics: GuiGraphics, partialTick: Float, screenWidth: Int, screenHeight: Int)
}

class ForgeGui(val minecraft: Minecraft) {
    companion object {
        val INSTANCE: ForgeGui by lazy { ForgeGui(Minecraft.getInstance()) }
    }

    fun setupOverlayRenderState(blend: Boolean, depthTest: Boolean) {
        if (blend) {
            com.mojang.blaze3d.systems.RenderSystem.enableBlend()
            com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc()
        } else {
            com.mojang.blaze3d.systems.RenderSystem.disableBlend()
        }
        if (depthTest) {
            com.mojang.blaze3d.systems.RenderSystem.enableDepthTest()
        } else {
            com.mojang.blaze3d.systems.RenderSystem.disableDepthTest()
        }
    }
}

class VanillaGuiOverlay private constructor(private val name: String) {
    fun id(): ResourceLocation = ResourceLocation("minecraft", name)

    companion object {
        val HELMET = VanillaGuiOverlay("helmet")
        val FROSTBITE = VanillaGuiOverlay("frostbite")
        val PORTAL = VanillaGuiOverlay("portal")
        val HOTBAR = VanillaGuiOverlay("hotbar")
        val EXPERIENCE_BAR = VanillaGuiOverlay("experience_bar")
        val CROSSHAIR = VanillaGuiOverlay("crosshair")
    }
}