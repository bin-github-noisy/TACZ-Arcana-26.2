package group.taczexpands.server.event

import com.tacz.guns.entity.EntityKineticBullet
import net.minecraft.world.phys.BlockHitResult
import group.taczexpands.common.eventbus.Cancelable
import group.taczexpands.common.eventbus.Event

@Cancelable
class BulletPenetrateEvent(val bullet: EntityKineticBullet, val hitResult: BlockHitResult): Event() {
}