package group.taczexpands.server.compat

import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData

object VirtualOemAttachmentCompat {
    private const val TAG_KEY = "VirtualOemAttachment"

    fun isMarked(stack: ItemStack): Boolean {
        val tag = stack.get(DataComponents.CUSTOM_DATA)?.copyTag() ?: return false
        return tag.contains(TAG_KEY) && tag.getBooleanOr(TAG_KEY, false)
    }

    fun mark(stack: ItemStack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack) { it.putBoolean(TAG_KEY, true) }
    }
}