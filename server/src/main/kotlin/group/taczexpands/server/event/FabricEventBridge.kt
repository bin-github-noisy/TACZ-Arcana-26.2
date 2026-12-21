package group.taczexpands.server.event

import cn.sh1rocu.tacz.api.event.PlayerEvent as TaczPlayerEvent
import cn.sh1rocu.tacz.api.event.PlayerTickEvent as TaczPlayerTickEvent
import com.tacz.guns.api.event.common.EntityHurtByGunEvent
import com.tacz.guns.api.event.common.EntityKillByGunEvent
import com.tacz.guns.api.event.common.GunFireEvent
import com.tacz.guns.api.event.common.GunFireSelectEvent
import com.tacz.guns.api.event.common.GunMeleeEvent
import com.tacz.guns.api.event.common.GunReloadEvent
import com.tacz.guns.api.event.common.GunShootEvent
import com.tacz.guns.api.event.server.AmmoHitBlockEvent
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.event.RegisterCommandsEvent
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.entity.living.LivingAttackEvent
import net.minecraftforge.event.entity.living.LivingDeathEvent
import net.minecraftforge.event.entity.player.PlayerEvent
import net.minecraftforge.event.server.ServerStartedEvent
import net.minecraftforge.server.ServerLifecycleHooks

object FabricEventBridge {
    private var registered = false

    fun init() {
        if (registered) return
        registered = true

        bridgeLifecycle()
        bridgePlayer()
        bridgeLiving()
        bridgeTaczGunEvents()
    }

    private fun post(event: Any): Boolean = MinecraftForge.EVENT_BUS.post(event)

    private fun bridgeLifecycle() {
        ServerLifecycleEvents.SERVER_STARTED.register(ServerLifecycleEvents.ServerStarted { server ->
            ServerLifecycleHooks.handleServerStarting(server)
            post(ServerStartedEvent(server))
        })

        ServerLifecycleEvents.SERVER_STOPPING.register(ServerLifecycleEvents.ServerStopping { server ->
            ServerLifecycleHooks.handleServerStopping(server)
        })

        CommandRegistrationCallback.EVENT.register(CommandRegistrationCallback { dispatcher, _, _ ->
            post(RegisterCommandsEvent(dispatcher))
        })

        ServerTickEvents.START_SERVER_TICK.register(ServerTickEvents.StartTick {
            post(TickEvent.ServerTickEvent(TickEvent.Phase.START))
        })

        ServerTickEvents.END_SERVER_TICK.register(ServerTickEvents.EndTick {
            post(TickEvent.ServerTickEvent(TickEvent.Phase.END))
        })
    }

    private fun bridgePlayer() {
        TaczPlayerEvent.LOGGED_IN.register(TaczPlayerEvent.PlayerLoggedInCallback { event ->
            post(PlayerEvent.PlayerLoggedInEvent(event.entity))
        })

        TaczPlayerEvent.LOGGED_OUT.register(TaczPlayerEvent.PlayerLoggedOutCallback { event ->
            post(PlayerEvent.PlayerLoggedOutEvent(event.entity))
        })

        TaczPlayerTickEvent.START.register(TaczPlayerTickEvent.Pre.Callback { event ->
            post(TickEvent.PlayerTickEvent(event.entity, TickEvent.Phase.START))
        })

        TaczPlayerTickEvent.END.register(TaczPlayerTickEvent.Post.Callback { event ->
            post(TickEvent.PlayerTickEvent(event.entity, TickEvent.Phase.END))
        })

        ServerPlayerEvents.COPY_FROM.register(ServerPlayerEvents.CopyFrom { oldPlayer, newPlayer, alive ->
            post(PlayerEvent.Clone(oldPlayer, newPlayer, !alive))
        })

        ServerPlayerEvents.AFTER_RESPAWN.register(ServerPlayerEvents.AfterRespawn { oldPlayer, newPlayer, alive ->
            post(PlayerEvent.PlayerRespawnEvent(newPlayer, !alive))
        })

        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register(
            ServerEntityLevelChangeEvents.AfterPlayerChange { player, origin, destination ->
                post(PlayerEvent.PlayerChangedDimensionEvent(player, origin.dimension(), destination.dimension()))
            }
        )

        EntityTrackingEvents.STOP_TRACKING.register(EntityTrackingEvents.StopTracking { entity, player ->
            post(PlayerEvent.StopTracking(player, entity))
        })
    }

    private fun bridgeLiving() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(ServerLivingEntityEvents.AllowDamage { entity, source, amount ->
            !post(LivingAttackEvent(entity, source, amount))
        })

        ServerLivingEntityEvents.AFTER_DEATH.register(ServerLivingEntityEvents.AfterDeath { entity, source ->
            post(LivingDeathEvent(entity, source))
        })
    }

    private fun bridgeTaczGunEvents() {
        GunShootEvent.CALLBACK.register(GunShootEvent.Callback { event ->
            post(event)
        })

        GunReloadEvent.CALLBACK.register(GunReloadEvent.Callback { event ->
            post(event)
        })

        GunMeleeEvent.CALLBACK.register(GunMeleeEvent.Callback { event ->
            post(event)
        })

        GunFireSelectEvent.CALLBACK.register(GunFireSelectEvent.Callback { event ->
            post(event)
        })

        GunFireEvent.CALLBACK.register(GunFireEvent.Callback { event ->
            post(event)
        })

        AmmoHitBlockEvent.CALLBACK.register(AmmoHitBlockEvent.Callback { event ->
            post(event)
        })

        EntityHurtByGunEvent.PRE.register(EntityHurtByGunEvent.PreCallBack { event ->
            post(event)
        })

        EntityHurtByGunEvent.POST.register(EntityHurtByGunEvent.PostCallBack { event ->
            post(event)
        })

        EntityKillByGunEvent.CALLBACK.register(EntityKillByGunEvent.Callback { event ->
            post(event)
        })
    }
}