package group.taczexpands.server.config.condition

import group.taczexpands.server.config.condition.base.Condition
import group.taczexpands.server.context.Context
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.tags.TagKey
import net.minecraft.core.registries.BuiltInRegistries

@Serializable
@SerialName("SelfStandsOn")
data class SelfStandsOn(val blocks: List<String>) : Condition {
    companion object {
        val EXAMPLE = SelfStandsOn(listOf("minecraft:dirt", "#minecraft:door"))
    }

    @Transient
    val blockTagsList = blocks.filter { it.startsWith("#") }

    val blockList by lazy {
        blocks.filter { !it.startsWith("#") }.map { key ->
            val location = Identifier.parse(key)
            val registry = BuiltInRegistries.BLOCK


            if (!registry.containsKey(location)) {
                throw Exception("Unknown self stands on block type $location. ")
            }
            registry.getValue(location)!!
        }
    }

    override fun check(context: Context): Boolean {
        val blockState = context.self.level().getBlockState(context.self.blockPosition().below())
        val blockType = blockState.block

        if (blockList.contains(blockType)) return true
        blockTagsList.forEach {
            val tagKey = TagKey.create(Registries.BLOCK, Identifier.parse(it.removePrefix("#")))
            if (blockState.`is`(tagKey)) return true
        }
        return false
    }

}