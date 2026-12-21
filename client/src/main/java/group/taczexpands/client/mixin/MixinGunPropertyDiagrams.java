package group.taczexpands.client.mixin;

import com.tacz.guns.client.gui.components.refit.GunPropertyDiagrams;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import group.taczexpands.common.accessor.IAccessorGunData;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = GunPropertyDiagrams.class, remap = false)
public class MixinGunPropertyDiagrams {
    @Redirect(method = "lambda$draw$0", at = @At(value = "INVOKE", target = "Lcom/tacz/guns/resource/pojo/data/gun/GunData;getAmmoAmount()I"))
    private static int hookGetAmmoAmount(GunData instance) {
        ItemStack gunItem = null;
        var player = Minecraft.getInstance().player;
        if (player != null) {
            gunItem = player.getMainHandItem();
        }
        return IAccessorGunData.getCurrentAmmoAmount(instance, gunItem);
    }
}