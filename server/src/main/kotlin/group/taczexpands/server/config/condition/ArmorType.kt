package group.taczexpands.server.config.condition

import group.taczexpands.server.config.condition.base.Condition
import group.taczexpands.server.context.Context
import group.taczexpands.server.util.checkContains
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.EquipmentSlot


@Serializable
@SerialName("ArmorType")
data class ArmorType(val slot: Int, val types: List<String>, val useRegex: Boolean = false) : Condition {
    companion object {
        val EXAMPLE = ArmorType(0, listOf("minecraft:.*"), true)
    }

    override fun check(context: Context): Boolean {
        val armorSlots = listOf(
            EquipmentSlot.FEET,
            EquipmentSlot.LEGS,
            EquipmentSlot.CHEST,
            EquipmentSlot.HEAD
        )
        if (slot !in armorSlots.indices) return false
        val armorStack = context.self.getItemBySlot(armorSlots[slot])
        if (armorStack.isEmpty) return false
        val key = BuiltInRegistries.ITEM.getKey(armorStack.item)
        if (!types.checkContains(key.toString(), useRegex)) return false
        return true
    }
}