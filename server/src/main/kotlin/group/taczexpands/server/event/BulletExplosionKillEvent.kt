package group.taczexpands.server.event

import com.tacz.guns.api.event.common.EntityHurtByGunEvent
import group.taczexpands.common.eventbus.Event

class BulletExplosionKillEvent(val event: EntityHurtByGunEvent.Pre): Event() {
}