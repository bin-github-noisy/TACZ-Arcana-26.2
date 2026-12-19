package group.taczexpands.common.compat

import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.ItemStack

fun CreativeModeTab.Output.acceptAll(stacks: Collection<ItemStack>) {
    for (stack in stacks) {
        accept(stack)
    }
}