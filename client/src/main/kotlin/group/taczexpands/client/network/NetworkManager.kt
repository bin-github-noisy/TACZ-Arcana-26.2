package group.taczexpands.client.network

import group.taczexpands.common.network.NetworkCommon
import net.minecraft.client.Minecraft

object NetworkManager {
    fun init(): Boolean = NetworkCommon.init()

    fun canSendPlayPacket(): Boolean {
        val mc = Minecraft.getInstance()
        return mc.level != null && mc.player != null
    }

    fun sendToServer(packet: Any): Boolean {
        if (!canSendPlayPacket()) {
            return false
        }
        NetworkCommon.CHANNEL.sendToServer(packet)
        return true
    }
}