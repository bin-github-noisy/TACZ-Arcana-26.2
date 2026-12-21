package net.minecraftforge.client.event

import com.mojang.blaze3d.vertex.PoseStack
import cn.sh1rocu.simplebedrockmodel.api.event.ViewportEvent as TaczViewportEvent
import net.minecraft.client.Camera
import net.minecraft.client.KeyMapping
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.network.Connection
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.world.entity.LivingEntity
import net.minecraftforge.client.gui.overlay.IGuiOverlay
import group.taczexpands.common.eventbus.Event

open class ViewportEvent(val camera: Camera) : Event() {
    class ComputeCameraAngles(
        private val source: TaczViewportEvent.ComputeCameraAngles
    ) : ViewportEvent(source.camera) {
        var yaw: Float
            get() = source.yaw
            set(value) {
                source.yaw = value
            }

        var pitch: Float
            get() = source.pitch
            set(value) {
                source.pitch = value
            }

        var roll: Float
            get() = source.roll
            set(value) {
                source.roll = value
            }
    }
}

open class RenderLivingEvent : Event() {
    class Post(
        val entity: LivingEntity,
        val partialTick: Float,
        val poseStack: PoseStack,
        val multiBufferSource: SubmitNodeCollector
    ) : RenderLivingEvent()
}

class RenderLevelStageEvent(
    val stage: Stage,
    val partialTick: Float,
    val camera: Camera,
    val poseStack: PoseStack,
    val submitNodeCollector: SubmitNodeCollector
) : Event() {
    enum class Stage {
        AFTER_SKY,
        AFTER_SOLID_BLOCKS,
        AFTER_ENTITIES,
        AFTER_TRANSLUCENT_BLOCKS,
        AFTER_TRANSLUCENT_ENTITIES,
        AFTER_PARTICLES,
        AFTER_WEATHER,
        AFTER_LEVEL
    }
}

open class ClientPlayerNetworkEvent : Event() {
    class LoggingIn @JvmOverloads constructor(
        private val player: LocalPlayer?,
        private val connection: Connection? = null
    ) : ClientPlayerNetworkEvent() {
        fun getConnection(): Connection? = connection

        fun getPlayer(): LocalPlayer? = player
    }

    class LoggingOut(private val player: LocalPlayer?) : ClientPlayerNetworkEvent() {
        fun getPlayer(): LocalPlayer? = player
    }
}

open class InputEvent(cancelable: Boolean = false) : Event(cancelable) {
    class Key(val key: Int, val scanCode: Int, val action: Int, val modifiers: Int) : InputEvent()

    class MouseScrollingEvent(val scrollDelta: Double) : InputEvent(true)
}

open class ScreenEvent(val screen: Screen?) : Event(true) {
    class Opening(screen: Screen?) : ScreenEvent(screen)

    open class Render(
        screen: Screen,
        val guiGraphics: GuiGraphicsExtractor,
        val mouseX: Int,
        val mouseY: Int
    ) : ScreenEvent(screen) {
        class Pre(screen: Screen, guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) :
            Render(screen, guiGraphics, mouseX, mouseY)

        class Post(screen: Screen, guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) :
            Render(screen, guiGraphics, mouseX, mouseY)
    }
}

class RegisterKeyMappingsEvent : Event() {
    private val registered = mutableListOf<KeyMapping>()

    fun register(keyMapping: KeyMapping) {
        registered.add(keyMapping)
    }

    fun getKeyMappings(): List<KeyMapping> = registered
}

class RegisterClientReloadListenersEvent : Event() {
    private val listeners = mutableListOf<PreparableReloadListener>()

    fun registerReloadListener(listener: PreparableReloadListener) {
        listeners.add(listener)
    }

    fun getListeners(): List<PreparableReloadListener> = listeners
}

class RegisterGuiOverlaysEvent : Event() {
    private val overlays = mutableListOf<IGuiOverlay>()

    fun registerAbove(after: Any?, id: String, overlay: IGuiOverlay) {
        overlays.add(overlay)
    }

    fun registerBelow(before: Any?, id: String, overlay: IGuiOverlay) {
        overlays.add(overlay)
    }

    fun registerAboveFirst(after: Any?, id: String, overlay: IGuiOverlay) {
        overlays.add(0, overlay)
    }

    fun getOverlays(): List<IGuiOverlay> = overlays
}