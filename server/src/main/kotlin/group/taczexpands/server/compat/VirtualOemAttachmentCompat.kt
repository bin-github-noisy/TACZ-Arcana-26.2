package group.taczexpands.server.compat

import net.minecraft.world.item.ItemStack

object VirtualOemAttachmentCompat {
    private const val TAG_KEY = "VirtualOemAttachment"

    fun isMarked(stack: ItemStack): Boolean {
        val tag = stack.tag ?: return false
        return tag.contains(TAG_KEY, 1) && tag.getBoolean(TAG_KEY)
    }

    fun mark(stack: ItemStack) {
        stack.orCreateTag.putBoolean(TAG_KEY, true)
    }
}