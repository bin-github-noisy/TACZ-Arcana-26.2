package group.taczexpands.server.compat

import com.tacz.guns.config.common.AmmoConfig
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.state.BlockState

object AmmoBlockConfigCompat {
    @JvmStatic
    fun canPassThrough(state: BlockState): Boolean {
        val entries = try {
            AmmoConfig.PASS_THROUGH_BLOCKS.get()
        } catch (e: Throwable) {
            return false
        }
        if (entries.isEmpty()) {
            return false
        }
        val blockId = BuiltInRegistries.BLOCK.getKey(state.block)
        for (raw in entries) {
            val entry = raw.trim()
            if (entry.isEmpty()) {
                continue
            }
            if (entry.startsWith("#")) {
                val tagId = ResourceLocation.tryParse(entry.substring(1)) ?: continue
                if (state.`is`(TagKey.create(Registries.BLOCK, tagId))) {
                    return true
                }
            } else if (ResourceLocation.tryParse(entry) == blockId) {
                return true
            }
        }
        return false
    }
}