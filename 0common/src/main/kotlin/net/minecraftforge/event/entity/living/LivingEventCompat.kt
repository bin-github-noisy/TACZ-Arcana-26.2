package net.minecraftforge.event.entity.living

import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.LivingEntity
import group.taczexpands.common.eventbus.Event

open class LivingEvent(val entity: LivingEntity) : Event()

class LivingAttackEvent(entity: LivingEntity, val source: DamageSource, val amount: Float) : LivingEvent(entity)

class LivingHurtEvent(entity: LivingEntity, val source: DamageSource, var amount: Float) : LivingEvent(entity)

class LivingDamageEvent(entity: LivingEntity, val source: DamageSource, var amount: Float) : LivingEvent(entity)

class LivingDeathEvent(entity: LivingEntity, val source: DamageSource) : LivingEvent(entity)