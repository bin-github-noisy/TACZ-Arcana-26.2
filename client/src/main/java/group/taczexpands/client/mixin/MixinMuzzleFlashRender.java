package group.taczexpands.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.client.model.BedrockGunModel;
import com.tacz.guns.client.model.functional.MuzzleFlashRender;
import com.tacz.guns.client.particle.MuzzleAttachment;
import group.taczexpands.common.nbt.GunExtras;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MuzzleFlashRender.class, remap = false)
public class MixinMuzzleFlashRender {
    @Shadow
    @Final
    private BedrockGunModel bedrockGunModel;

    @WrapOperation(method = {"extract", "render"}, at = @At(value = "INVOKE", target = "Lcom/tacz/guns/client/particle/MuzzleAttachment;silenced()Z", remap = true))
    private boolean taczexpands$ignoreSilencer(MuzzleAttachment instance, Operation<Boolean> original) {
        if (!original.call(instance)) {
            return false;
        }
        ItemStack gunItem = bedrockGunModel.getCurrentGunItem();
        if (gunItem != null && GunExtras.INSTANCE.getUsingUnderBarrel(gunItem)) {
            var underBarrel = GunExtras.INSTANCE.getUnderBarrel(gunItem);
            if (underBarrel != null && underBarrel.ignoreSilencer) {
                return false;
            }
        }
        return true;
    }
}