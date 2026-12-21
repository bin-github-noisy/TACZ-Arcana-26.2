package group.taczexpands.client.event

import cn.sh1rocu.simplebedrockmodel.api.event.ViewportEvent as SbmViewportEvent
import cn.sh1rocu.tacz.api.event.InputEvent as TaczInputEvent
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents
import net.minecraft.client.Minecraft
import net.minecraftforge.client.event.ClientPlayerNetworkEvent
import net.minecraftforge.client.event.InputEvent
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.client.event.ViewportEvent
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.TickEvent

object ClientFabricEventBridge {
    private var registered = false

    fun init() {
        if (registered) return
        registered = true

        ClientTickEvents.START_CLIENT_TICK.register(ClientTickEvents.StartTick {
            post(TickEvent.ClientTickEvent(TickEvent.Phase.START))
        })

        ClientTickEvents.END_CLIENT_TICK.register(ClientTickEvents.EndTick {
            post(TickEvent.ClientTickEvent(TickEvent.Phase.END))
        })

        ClientPlayConnectionEvents.JOIN.register(ClientPlayConnectionEvents.Join { _, _, client ->
            val player = client.player ?: return@Join
            post(ClientPlayerNetworkEvent.LoggingIn(player))
        })

        ClientPlayConnectionEvents.DISCONNECT.register(ClientPlayConnectionEvents.Disconnect { _, client ->
            post(ClientPlayerNetworkEvent.LoggingOut(client.player))
        })

        TaczInputEvent.Key.EVENT.register(TaczInputEvent.KeyCallback { event ->
            post(InputEvent.Key(event.key, event.scanCode, event.action, event.modifiers))
        })

        SbmViewportEvent.CAMERA.register(SbmViewportEvent.CameraCallback { event ->
            post(ViewportEvent.ComputeCameraAngles(event))
        })

        LevelRenderEvents.START_MAIN.register(LevelRenderEvents.StartMain {
            post(TickEvent.RenderTickEvent(TickEvent.Phase.START))
        })

        LevelRenderEvents.END_MAIN.register(LevelRenderEvents.EndMain {
            post(TickEvent.RenderTickEvent(TickEvent.Phase.END))
        })

        LevelRenderEvents.AFTER_SOLID_FEATURES.register(LevelRenderEvents.AfterSolidFeatures { context ->
            val mc = Minecraft.getInstance()
            post(
                RenderLevelStageEvent(
                    RenderLevelStageEvent.Stage.AFTER_ENTITIES,
                    mc.deltaTracker.getGameTimeDeltaPartialTick(false),
                    mc.gameRenderer.mainCamera(),
                    context.poseStack(),
                    context.submitNodeCollector()
                )
            )
        })
    }

    private fun post(event: Any): Boolean = MinecraftForge.EVENT_BUS.post(event)
}