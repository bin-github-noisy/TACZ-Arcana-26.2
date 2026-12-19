package group.taczexpands.server.event

import net.minecraft.world.entity.LivingEntity
import group.taczexpands.common.eventbus.Cancelable
import group.taczexpands.common.eventbus.Event

@Cancelable
class LivingEntityZoomSetEvent(val entity: LivingEntity, val zoomNumber: Int): Event() {

}
