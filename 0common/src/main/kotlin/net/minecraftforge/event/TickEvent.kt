package net.minecraftforge.event

import net.minecraft.world.entity.player.Player
import group.taczexpands.common.eventbus.Event
import net.minecraftforge.fml.LogicalSide

open class TickEvent(
    @JvmField val type: Type,
    @JvmField val side: LogicalSide,
    @JvmField val phase: Phase
) : Event() {
    enum class Type {
        CLIENT,
        SERVER,
        PLAYER,
        LEVEL,
        RENDER
    }

    enum class Phase {
        START,
        END
    }

    class ClientTickEvent(phase: Phase) : TickEvent(Type.CLIENT, LogicalSide.CLIENT, phase)

    class ServerTickEvent(phase: Phase) : TickEvent(Type.SERVER, LogicalSide.SERVER, phase)

    class RenderTickEvent(phase: Phase) : TickEvent(Type.RENDER, LogicalSide.CLIENT, phase)

    class PlayerTickEvent(val player: Player, phase: Phase) :
        TickEvent(Type.PLAYER, if (player.level().isClientSide) LogicalSide.CLIENT else LogicalSide.SERVER, phase)
}