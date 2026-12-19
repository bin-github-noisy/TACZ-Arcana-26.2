package group.taczexpands.server.event

import net.minecraft.world.entity.LivingEntity
import group.taczexpands.common.eventbus.Event

class LivingEntityCrawlSetEvent(val entity: LivingEntity, val isCrawling: Boolean) : Event() {
}