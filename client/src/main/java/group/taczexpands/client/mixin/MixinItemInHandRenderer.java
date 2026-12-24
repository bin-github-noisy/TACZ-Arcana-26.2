package group.taczexpands.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class MixinItemInHandRenderer {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "submitHandsWithItems", at = @At("HEAD"), cancellable = true)
    public void onPreRenderHandsWithItems(float partialTick, PoseStack pose, SubmitNodeCollector collector, PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState renderState, CallbackInfo ci) {
        if (minecraft.getCameraEntity() != null && minecraft.getCameraEntity() instanceof EntityKineticBullet) {
            ci.cancel();
        }
    }
}