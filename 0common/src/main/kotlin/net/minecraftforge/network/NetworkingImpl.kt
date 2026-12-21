package net.minecraftforge.network

import io.netty.buffer.Unpooled
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer
import java.util.concurrent.ConcurrentHashMap

class RawPayload private constructor(
    private val payloadType: CustomPacketPayload.Type<RawPayload>,
    val data: ByteArray
) : CustomPacketPayload {
    override fun type(): CustomPacketPayload.Type<RawPayload> = payloadType

    companion object {
        private val types = ConcurrentHashMap<Identifier, CustomPacketPayload.Type<RawPayload>>()
        private val codecs = ConcurrentHashMap<Identifier, StreamCodec<RegistryFriendlyByteBuf, RawPayload>>()
        private val registeredServerbound = ConcurrentHashMap.newKeySet<Identifier>()
        private val registeredClientbound = ConcurrentHashMap.newKeySet<Identifier>()

        fun typeOf(id: Identifier): CustomPacketPayload.Type<RawPayload> =
            types.computeIfAbsent(id) { CustomPacketPayload.Type(it) }

        fun codecOf(id: Identifier): StreamCodec<RegistryFriendlyByteBuf, RawPayload> =
            codecs.computeIfAbsent(id) { channel ->
                StreamCodec.of(
                    { buf, payload -> buf.writeBytes(payload.data) },
                    { buf ->
                        val bytes = ByteArray(buf.readableBytes())
                        buf.readBytes(bytes)
                        RawPayload(typeOf(channel), bytes)
                    }
                )
            }

        fun registerServerbound(id: Identifier) {
            if (registeredServerbound.add(id)) {
                PayloadTypeRegistry.serverboundPlay().register(typeOf(id), codecOf(id))
            }
        }

        fun registerClientbound(id: Identifier) {
            if (registeredClientbound.add(id)) {
                PayloadTypeRegistry.clientboundPlay().register(typeOf(id), codecOf(id))
            }
        }

        fun create(id: Identifier, data: ByteArray): RawPayload = RawPayload(typeOf(id), data)

        fun toBytes(buf: FriendlyByteBuf): ByteArray {
            val bytes = ByteArray(buf.readableBytes())
            buf.readBytes(bytes)
            return bytes
        }
    }
}

internal object ServerNetworking {
    fun registerReceiver(channel: Identifier, handler: (FriendlyByteBuf, ServerPlayer) -> Unit) {
        RawPayload.registerServerbound(channel)
        ServerPlayNetworking.registerGlobalReceiver(RawPayload.typeOf(channel)) { payload, context ->
            handler(FriendlyByteBuf(Unpooled.wrappedBuffer(payload.data)), context.player())
        }
    }

    fun send(player: ServerPlayer, channel: Identifier, buf: FriendlyByteBuf) {
        RawPayload.registerClientbound(channel)
        ServerPlayNetworking.send(player, RawPayload.create(channel, RawPayload.toBytes(buf)))
    }
}

internal object ClientNetworking {
    fun registerReceiver(channel: Identifier, handler: (FriendlyByteBuf) -> Unit) {
        RawPayload.registerClientbound(channel)
        ClientPlayNetworking.registerGlobalReceiver(RawPayload.typeOf(channel)) { payload, _ ->
            handler(FriendlyByteBuf(Unpooled.wrappedBuffer(payload.data)))
        }
    }

    fun send(channel: Identifier, buf: FriendlyByteBuf) {
        RawPayload.registerServerbound(channel)
        ClientPlayNetworking.send(RawPayload.create(channel, RawPayload.toBytes(buf)))
    }
}