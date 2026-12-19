package group.taczexpands.server.event

import net.minecraft.server.level.ServerPlayer
import group.taczexpands.common.eventbus.Event

class PlayerMouseScrollEvent(val player: ServerPlayer, val delta: Int): Event() {
}