package group.taczexpands.server.event

import com.tacz.guns.api.event.common.EntityHurtByGunEvent
import group.taczexpands.common.eventbus.Cancelable
import group.taczexpands.common.eventbus.Event

@Cancelable
class BulletExplosionHurtEvent(val event: EntityHurtByGunEvent.Pre): Event() {
}