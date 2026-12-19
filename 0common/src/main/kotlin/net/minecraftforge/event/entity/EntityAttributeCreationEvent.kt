package net.minecraftforge.event.entity

import net.fabricmc.fabric.api.`object`.builder.v1.entity.FabricDefaultAttributeRegistry
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import group.taczexpands.common.eventbus.Event

class EntityAttributeCreationEvent : Event() {
    fun put(entityType: EntityType<out LivingEntity>, supplier: AttributeSupplier) {
        FabricDefaultAttributeRegistry.register(entityType, supplier)
    }
}