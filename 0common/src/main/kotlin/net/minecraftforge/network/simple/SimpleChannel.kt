package net.minecraftforge.network.simple

import io.netty.buffer.Unpooled
import net.fabricmc.api.EnvType
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer
import net.minecraftforge.network.ClientNetworking
import net.minecraftforge.network.NetworkDirection
import net.minecraftforge.network.NetworkEvent
import net.minecraftforge.network.PacketTarget
import net.minecraftforge.network.RawPayload
import net.minecraftforge.network.ServerNetworking
import java.util.Optional
import java.util.concurrent.CopyOnWriteArrayList
import java.util.function.BiConsumer
import java.util.function.Function
import java.util.function.Supplier

class SimpleChannel internal constructor(
    private val channelName: Identifier,
    private val versionSupplier: Supplier<String>
) {
    private class Entry(
        val index: Int,
        val type: Class<*>,
        val encoder: (Any?, FriendlyByteBuf) -> Unit,
        val decoder: (FriendlyByteBuf) -> Any?,
        val handler: (Any?, NetworkEvent.Context) -> Unit,
        val direction: NetworkDirection
    )

    private val messages = CopyOnWriteArrayList<Entry>()
    private var receiverRegistered = false

    val networkProtocolVersion: String
        get() = versionSupplier.get()

    fun <MSG> registerMessage(
        index: Int,
        messageType: Class<MSG>,
        encoder: BiConsumer<MSG, FriendlyByteBuf>,
        decoder: Function<FriendlyByteBuf, MSG>,
        messageHandler: BiConsumer<MSG, Supplier<NetworkEvent.Context>>,
        direction: Optional<NetworkDirection>
    ) {
        val messageDirection = direction.orElse(NetworkDirection.PLAY_TO_SERVER)
        messages.add(
            Entry(
                index,
                messageType,
                { message, buf ->
                    @Suppress("UNCHECKED_CAST")
                    encoder.accept(message as MSG, buf)
                },
                { buf -> decoder.apply(buf) },
                { message, context ->
                    @Suppress("UNCHECKED_CAST")
                    messageHandler.accept(message as MSG, Supplier { context })
                },
                messageDirection
            )
        )
        ensureReceiver()
    }

    fun <MSG> messageBuilder(messageType: Class<MSG>, index: Int, direction: NetworkDirection): MessageBuilder<MSG> {
        return MessageBuilder(this, messageType, index, direction)
    }

    class MessageBuilder<MSG> internal constructor(
        private val channel: SimpleChannel,
        private val type: Class<MSG>,
        private val index: Int,
        private val direction: NetworkDirection
    ) {
        private var encoder: BiConsumer<MSG, FriendlyByteBuf>? = null
        private var decoder: Function<FriendlyByteBuf, MSG>? = null
        private var handler: BiConsumer<MSG, Supplier<NetworkEvent.Context>>? = null

        fun encoder(encoder: BiConsumer<MSG, FriendlyByteBuf>): MessageBuilder<MSG> {
            this.encoder = encoder
            return this
        }

        fun decoder(decoder: Function<FriendlyByteBuf, MSG>): MessageBuilder<MSG> {
            this.decoder = decoder
            return this
        }

        fun consumerMainThread(handler: BiConsumer<MSG, Supplier<NetworkEvent.Context>>): MessageBuilder<MSG> {
            this.handler = handler
            return this
        }

        fun consumerNetworkThread(handler: BiConsumer<MSG, Supplier<NetworkEvent.Context>>): MessageBuilder<MSG> {
            this.handler = handler
            return this
        }

        fun add() {
            val encoder = this.encoder ?: throw IllegalStateException("Missing encoder for message $index")
            val decoder = this.decoder ?: throw IllegalStateException("Missing decoder for message $index")
            val handler = this.handler ?: throw IllegalStateException("Missing handler for message $index")
            channel.registerMessage(index, type, encoder, decoder, handler, Optional.of(direction))
        }
    }

    fun <MSG> send(message: MSG) {
        val buf = encode(message) ?: return
        ClientNetworking.send(channelName, buf)
    }

    fun <MSG> sendToServer(message: MSG) {
        send(message)
    }

    fun <MSG> send(target: PacketTarget, message: MSG) {
        val buf = encode(message) ?: return
        target.send(channelName, buf)
    }

    fun <MSG> sendTo(message: MSG, player: ServerPlayer) {
        val buf = encode(message) ?: return
        ServerNetworking.send(player, channelName, buf)
    }

    fun isRemotePresent(player: ServerPlayer): Boolean = ServerPlayNetworking.canSend(player, channelName)

    fun unregisterMessage(index: Int): Boolean = messages.removeIf { it.index == index }

    private fun encode(message: Any?): FriendlyByteBuf? {
        if (message == null) return null
        val entry = messages.firstOrNull { it.type.isInstance(message) } ?: return null
        val buf = FriendlyByteBuf(Unpooled.buffer())
        buf.writeVarInt(entry.index)
        entry.encoder(message, buf)
        return buf
    }

    private fun ensureReceiver() {
        if (receiverRegistered) return
        receiverRegistered = true
        RawPayload.registerServerbound(channelName)
        RawPayload.registerClientbound(channelName)
        if (FabricLoader.getInstance().environmentType == EnvType.CLIENT) {
            ClientNetworking.registerReceiver(channelName) { buf -> dispatch(buf, null, true) }
        }
        ServerNetworking.registerReceiver(channelName) { buf, player -> dispatch(buf, player, false) }
    }

    private fun dispatch(buf: FriendlyByteBuf, player: ServerPlayer?, clientSide: Boolean) {
        val index = buf.readVarInt()
        val entry = messages.firstOrNull { it.index == index } ?: return
        if (clientSide && entry.direction != NetworkDirection.PLAY_TO_CLIENT) return
        if (!clientSide && entry.direction != NetworkDirection.PLAY_TO_SERVER) return
        val message = entry.decoder(buf)
        val context = NetworkEvent.Context()
        context.setSender(player)
        entry.handler(message, context)
        context.runWork()
    }
}