package group.taczexpands.common.nbt

import net.minecraft.nbt.CompoundTag
import net.minecraft.world.item.ItemStack

object AttachmentExtras {
    val ROOT = "Extras"

    val IS_GENERATED = "IsGenerated"

    private val ROOT_KEY = NullableCompoundTagKey(ROOT)
    private val IS_GENERATED_KEY = BooleanKey(IS_GENERATED, { false })

    fun updateRootTag(attachment: ItemStack, block: (CompoundTag) -> Unit) {
        attachment.updateCustomTag { itemTag ->
            val root = itemTag.getOrSet(ROOT_KEY) { CompoundTag() }!!
            block(root)
            if (root.isEmpty) itemTag.unset(ROOT_KEY)
        }
    }

    fun getOrCreateRootTag(attachment: ItemStack): CompoundTag {
        var root: CompoundTag? = null
        updateRootTag(attachment) { root = it }
        return root ?: CompoundTag()
    }

    fun getRootTag(attachment: ItemStack): CompoundTag? {
        return attachment.customTag().getOrDefault(ROOT_KEY)
    }

    fun getIsGenerated(attachment: ItemStack): Boolean {
        val tag = getRootTag(attachment) ?: return false
        return tag.getOrDefault(IS_GENERATED_KEY)
    }

    fun setIsGenerated(attachment: ItemStack, value: Boolean) {
        updateRootTag(attachment) { it.set(IS_GENERATED_KEY, value) }
    }
}