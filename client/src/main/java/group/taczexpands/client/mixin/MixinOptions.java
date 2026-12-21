package group.taczexpands.client.mixin;

import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Options.class)
public class MixinOptions {
    private static final int TACZEXPANDS_DRONE_RENDER_DISTANCE = 16;

    @Inject(method = "getEffectiveRenderDistance", at = @At("RETURN"), cancellable = true)
    private void taczexpands$droneRenderDistance(CallbackInfoReturnable<Integer> cir) {
        if (Minecraft.getInstance().getCameraEntity() instanceof EntityKineticBullet) {
            cir.setReturnValue(Math.max(cir.getReturnValueI(), TACZEXPANDS_DRONE_RENDER_DISTANCE));
        }
    }
}