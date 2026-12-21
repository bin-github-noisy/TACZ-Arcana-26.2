package group.taczexpands.common.accessor;

import net.minecraft.world.item.ItemStack;

public interface ILuaNbtAccessorExt {
    void taczexpands$bind(ItemStack owner, String path);
}