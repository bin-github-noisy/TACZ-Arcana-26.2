package group.taczexpands.server.compat.superbwarfare

import net.minecraft.world.entity.Entity

object SuperbWarfareCompat {
    private const val VEHICLE_ENTITY = "com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity"

    private val vehicleClass: Class<*>? by lazy {
        try {
            Class.forName(VEHICLE_ENTITY)
        } catch (e: Throwable) {
            null
        }
    }

    private fun isVehicle(entity: Entity): Boolean {
        val type = vehicleClass ?: return false
        return type.isInstance(entity)
    }

    fun getHealth(entity: Entity): Float? {
        if (!isVehicle(entity)) return null
        return readNumber(entity, "health", "getHealth")
    }

    fun getMaxHealth(entity: Entity): Float? {
        if (!isVehicle(entity)) return null
        return readNumber(entity, "maxHealth", "getMaxHealth")
    }

    fun setHealth(entity: Entity, newHealth: Float) {
        if (!isVehicle(entity)) return
        var type: Class<*>? = entity.javaClass
        while (type != null) {
            try {
                val field = type.getDeclaredField("health")
                field.isAccessible = true
                field.setFloat(entity, newHealth)
                return
            } catch (e: Throwable) {
            }
            try {
                type.getDeclaredMethod("setHealth", Float::class.javaPrimitiveType).apply {
                    isAccessible = true
                }.invoke(entity, newHealth)
                return
            } catch (e: Throwable) {
            }
            type = type.superclass
        }
    }

    private fun readNumber(entity: Entity, vararg names: String): Float? {
        var type: Class<*>? = entity.javaClass
        while (type != null) {
            for (name in names) {
                try {
                    val field = type.getDeclaredField(name)
                    field.isAccessible = true
                    return field.getFloat(entity)
                } catch (e: Throwable) {
                }
                try {
                    val method = type.getDeclaredMethod(name)
                    method.isAccessible = true
                    return (method.invoke(entity) as? Number)?.toFloat()
                } catch (e: Throwable) {
                }
            }
            type = type.superclass
        }
        return null
    }
}