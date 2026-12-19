package net.minecraftforge.common

import group.taczexpands.common.eventbus.SimpleEventBus

object MinecraftForge {
    @JvmField
    val EVENT_BUS: SimpleEventBus = SimpleEventBus()
}