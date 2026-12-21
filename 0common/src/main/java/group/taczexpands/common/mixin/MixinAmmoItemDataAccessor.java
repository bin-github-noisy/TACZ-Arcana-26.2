package group.taczexpands.common.mixin;

import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.nbt.AmmoItemDataAccessor;
import group.taczexpands.common.coremod.PluginWrapper;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AmmoItemDataAccessor.class, remap = false)
public interface MixinAmmoItemDataAccessor {
    @Inject(method = "isAmmoOfGun", at = @At("HEAD"), cancellable = true)
    default void taczexpands$isAmmoOfGun(ItemStack gun, ItemStack ammo, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(PluginWrapper.isAmmoOfGun((IAmmo) this, gun, ammo));
    }
}