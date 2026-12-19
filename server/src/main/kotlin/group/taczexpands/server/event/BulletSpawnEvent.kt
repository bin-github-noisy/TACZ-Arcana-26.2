package group.taczexpands.server.event

import com.tacz.guns.entity.EntityKineticBullet
import group.taczexpands.common.eventbus.Event

class BulletSpawnEvent(val bullet: EntityKineticBullet) : Event() {

}