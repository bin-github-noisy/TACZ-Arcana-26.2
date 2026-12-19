package net.minecraftforge.network

import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraftforge.fml.LogicalSide
import net.minecraftforge.server.ServerLifecycleHooks
import java.util.function.Supplier

enum class NetworkDirection {
    PLAY_TO_SERVER,
    PLAY_TO_CLIENT,
    HANDSHAKING,
    LOGIN_TO_SERVER,
    LOGIN_TO_CLIENT;

    fun getOriginationSide(): LogicalSide {
        return if (this == PLAY_TO_SERVER || this == LOGIN_TO_SERVER) LogicalSide.CLIENT else LogicalSide.SERVER
    }

    fun getReceptionSide(): LogicalSide {
        return if (this == PLAY_TO_SERVER || this == LOGIN_TO_SERVER) LogicalSide.SERVER else LogicalSide.CLIENT
    }
}

class NetworkEvent {
    class Context {
        var packetHandled: Boolean = false

        var sender: ServerPlayer? = null
            private set
        private val work = ArrayList<Runnable>()
        private var workRan = false

        fun enqueueWork(runnable: Runnable) {
            work.add(runnable)
        }

        internal fun setSender(player: ServerPlayer?) {
            sender = player
        }

        internal fun runWork() {
            if (workRan) return
            workRan = true
            for (runnable in work) {
                runnable.run()
            }
        }
    }
}

class PacketTarget internal constructor(
    private val action: (ResourceLocation, FriendlyByteBuf) -> Unit
) {
    internal fun send(channel: ResourceLocation, buf: FriendlyByteBuf) {
        action(channel, buf)
    }
}

class PacketDistributor<T> internal constructor(
    private val action: (ResourceLocation, FriendlyByteBuf, T) -> Unit
) {
    fun with(input: Supplier<T>): PacketTarget {
        return PacketTarget { channel, buf -> action(channel, buf, input.get()) }
    }

    class TargetPoint(
        val dimension: ResourceKey<Level>,
        val x: Double,
        val y: Double,
        val z: Double,
        val radius: Double
    )

    companion object {
        @JvmField
        val PLAYER: PacketDistributor<ServerPlayer> = PacketDistributor { channel, buf, player ->
            ServerNetworking.send(player, channel, buf)
        }

        @JvmField
        val ALL: PacketDistributor<MinecraftServer> = PacketDistributor { channel, buf, server ->
            for (player in server.playerList.players) {
                ServerNetworking.send(player, channel, buf)
            }
        }

        @JvmField
        val TRACKING_ENTITY: PacketDistributor<Entity> = PacketDistributor { channel, buf, entity ->
            sendToTracking(channel, buf, entity, false)
        }

        @JvmField
        val TRACKING_ENTITY_AND_SELF: PacketDistributor<Entity> = PacketDistributor { channel, buf, entity ->
            sendToTracking(channel, buf, entity, true)
        }

        @JvmField
        val DIMENSION: PacketDistributor<Entity> = PacketDistributor { channel, buf, entity ->
            val server = ServerLifecycleHooks.getCurrentServerOrNull()
            if (server != null) {
                for (player in server.playerList.players) {
                    if (player.level() !== entity.level()) continue
                    ServerNetworking.send(player, channel, buf)
                }
            }
        }

        @JvmField
        val ALL_AROUND: PacketDistributor<TargetPoint> = PacketDistributor { channel, buf, point ->
            val server = ServerLifecycleHooks.getCurrentServerOrNull()
            if (server != null) {
                val radiusSqr = point.radius * point.radius
                for (player in server.playerList.players) {
                    if (player.level().dimension() != point.dimension) continue
                    if (player.distanceToSqr(point.x, point.y, point.z) > radiusSqr) continue
                    ServerNetworking.send(player, channel, buf)
                }
            }
        }

        private fun sendToTracking(channel: ResourceLocation, buf: FriendlyByteBuf, entity: Entity, includeSelf: Boolean) {
            val server = ServerLifecycleHooks.getCurrentServerOrNull() ?: return
            if (includeSelf && entity is ServerPlayer) {
                ServerNetworking.send(entity, channel, buf)
            }
            for (player in server.playerList.players) {
                if (player === entity) continue
                if (player.level() !== entity.level()) continue
                if (player.distanceToSqr(entity) > 128.0 * 128.0) continue
                ServerNetworking.send(player, channel, buf)
            }
        }
    }
}

object NetworkRegistry {
    const val ABSENT = "ABSENT"
    const val ACCEPTVERSION = "ACCEPTVERSION"
    const val VANILLA = "VANILLA"

    @JvmStatic
    fun newSimpleChannel(
        name: ResourceLocation,
        networkProtocolVersion: Supplier<String>,
        clientAcceptedVersions: java.util.function.Predicate<String>,
        serverAcceptedVersions: java.util.function.Predicate<String>
    ): net.minecraftforge.network.simple.SimpleChannel {
        return net.minecraftforge.network.simple.SimpleChannel(name, networkProtocolVersion)
    }
}