package group.taczexpands.common.mixin;

import com.tacz.guns.api.item.IAmmoBox;
import com.tacz.guns.item.AmmoBoxItem;
import group.taczexpands.common.coremod.PluginWrapper;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = AmmoBoxItem.class, remap = false)
public class MixinAmmoBoxItem {
    public boolean isAmmoBoxOfGun(ItemStack gun, ItemStack ammoBox) {
        return PluginWrapper.isAmmoBoxOfGun((IAmmoBox) (Object) this, gun, ammoBox);
    }
}