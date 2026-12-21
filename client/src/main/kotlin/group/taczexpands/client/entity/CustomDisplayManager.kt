package group.taczexpands.client.entity

import group.taczexpands.common.TACZExpandsCommon.Companion.LOGGER
import group.taczexpands.common.entity.CustomDisplayEntity
import net.minecraft.resources.Identifier
import java.util.*

object CustomDisplayManager {
    val cachedInstances = mutableMapOf<UUID, CustomDisplayInstance>()

    fun onReload() {
        cachedInstances.clear()
    }

    fun getInstance(entity: CustomDisplayEntity): CustomDisplayInstance? {
        if (!cachedInstances.containsKey(entity.uuid)) {
            try {
                val tag = entity.renderData
                if (tag.contains("modelID")
                    && tag.contains("textureID")
                    && tag.contains("animationID")
                    && tag.contains("animationName")
                    && tag.contains("animationDelay")) {
                    val modelID = Identifier.parse(tag.getStringOr("modelID", ""))
                    val textureID = Identifier.parse(tag.getStringOr("textureID", ""))
                    val animationID = tag.getStringOr("animationID", "").let { if (it == "") null else Identifier.parse(it) }
                    val animationName = tag.getStringOr("animationName", "").let { if (it == "") null else it }
                    val animationDelay = tag.getIntOr("animationDelay", 0)
                    cachedInstances[entity.uuid] = CustomDisplayInstance(entity,
                        modelID,
                        textureID,
                        animationID,
                        animationName,
                        animationDelay)
                } else {
                    return null
                }
            } catch (e: Exception) {
                LOGGER.error("Failed to load custom display model '{}' for entity {}", entity.renderData.getString("modelID"), entity.uuid, e)
            }
        }

        return cachedInstances[entity.uuid]
    }

    fun tryGetTextureID(entity: CustomDisplayEntity): Identifier? {
        val tag = entity.renderData
        if (tag.contains("textureID")) {
            val textureID = Identifier.parse(tag.getStringOr("textureID", ""))
            return textureID
        }
        return null
    }

    fun tickEntity(entity: CustomDisplayEntity) {
        if (cachedInstances.contains(entity.uuid)) {
            cachedInstances[entity.uuid]!!.tick()
        }
    }

    fun onRemoveEntity(entity: CustomDisplayEntity) {
        if (cachedInstances.contains(entity.uuid)) {
            cachedInstances.remove(entity.uuid)
        }
    }

    fun onDeath(entity: CustomDisplayEntity) {
        if (cachedInstances.contains(entity.uuid)) {
            cachedInstances[entity.uuid]!!.onDeath()
        }
    }

    fun init() {
        CustomDisplayEntity.clientTickDelegate = ::tickEntity
        CustomDisplayEntity.clientRemoveDelegate = ::onRemoveEntity
        CustomDisplayEntity.clientDeathDelegate = ::onDeath
    }

}