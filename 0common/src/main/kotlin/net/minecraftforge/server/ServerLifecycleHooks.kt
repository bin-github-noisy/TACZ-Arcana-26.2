package net.minecraftforge.server

import net.minecraft.server.MinecraftServer

object ServerLifecycleHooks {
    @Volatile
    private var currentServer: MinecraftServer? = null

    @JvmStatic
    fun getCurrentServerOrNull(): MinecraftServer? = currentServer

    @JvmStatic
    fun getCurrentServer(): MinecraftServer = currentServer
        ?: throw IllegalStateException("Server is not running")

    @JvmStatic
    fun handleServerStarting(server: MinecraftServer) {
        currentServer = server
    }

    @JvmStatic
    fun handleServerStopping(server: MinecraftServer) {
        if (currentServer === server) {
            currentServer = null
        }
    }
}