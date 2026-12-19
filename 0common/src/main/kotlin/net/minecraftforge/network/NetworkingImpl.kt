package net.minecraftforge.network

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer

internal object ServerNetworking {
    fun registerReceiver(channel: ResourceLocation, handler: (FriendlyByteBuf, ServerPlayer) -> Unit) {
        ServerPlayNetworking.registerGlobalReceiver(channel) { _, player, _, buf, _ ->
            handler(buf, player)
        }
    }

    fun send(player: ServerPlayer, channel: ResourceLocation, buf: FriendlyByteBuf) {
        ServerPlayNetworking.send(player, channel, buf)
    }
}

internal object ClientNetworking {
    fun registerReceiver(channel: ResourceLocation, handler: (FriendlyByteBuf) -> Unit) {
        ClientPlayNetworking.registerGlobalReceiver(channel) { _, _, buf, _ ->
            handler(buf)
        }
    }

    fun send(channel: ResourceLocation, buf: FriendlyByteBuf) {
        ClientPlayNetworking.send(channel, buf)
    }
}