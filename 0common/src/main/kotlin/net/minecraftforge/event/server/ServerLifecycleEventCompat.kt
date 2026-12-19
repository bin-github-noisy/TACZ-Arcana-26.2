package net.minecraftforge.event.server

import net.minecraft.server.MinecraftServer
import group.taczexpands.common.eventbus.Event

class ServerStartedEvent(val server: MinecraftServer) : Event()

class ServerStoppingEvent(val server: MinecraftServer) : Event()