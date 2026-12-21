package group.taczexpands.common.manager

import com.google.common.collect.Maps
import com.google.gson.reflect.TypeToken
import com.tacz.guns.resource.CommonAssetsManager
import group.taczexpands.common.TACZExpandsCommon.Companion.LOGGER
import net.minecraft.resources.Identifier
import net.minecraft.server.packs.resources.Resource
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.SimplePreparableReloadListener
import net.minecraft.util.GsonHelper
import net.minecraft.util.profiling.ProfilerFiller

object PackAllowAttachmentsModifyManager : SimplePreparableReloadListener<Map<String, Map<Identifier, List<String>>>>() {
    private val PACK_ALLOW_ATTACHMENTS_NAME = "gunpack_allow_attachments.json"
    private val dataMap = Maps.newHashMap<String, Map<Identifier, List<String>>>()
    override fun prepare(manager: ResourceManager, pProfiler: ProfilerFiller): Map<String, Map<Identifier, List<String>>> {
        val output: MutableMap<String, Map<Identifier, List<String>>> = Maps.newHashMap()

        for (namespaces in manager.getNamespaces()) {
            try {
                manager.getResource(Identifier.fromNamespaceAndPath(namespaces, PACK_ALLOW_ATTACHMENTS_NAME)).ifPresent { rl: Resource ->
                    rl.openAsReader().use { reader ->
                        val packAllowAttachments = GsonHelper.fromJson(
                            CommonAssetsManager.GSON, reader,
                            object : TypeToken<Map<Identifier, List<String>>>() {}
                        )
                        output[namespaces] = packAllowAttachments
                    }
                }
            } catch (e: Exception) {
                LOGGER.error("Failed to load '{}' in namespace '{}'", PACK_ALLOW_ATTACHMENTS_NAME, namespaces, e)
            }
        }
        return output
    }

    override fun apply(p0: Map<String, Map<Identifier, List<String>>>, p1: ResourceManager, p2: ProfilerFiller) {
        dataMap.clear()
        dataMap.putAll(p0)
    }

    fun getAllowAttachments(gun: Identifier): List<String> {
        return dataMap.values.mapNotNull {
            it[gun]
        }.flatten().distinct()
    }
}