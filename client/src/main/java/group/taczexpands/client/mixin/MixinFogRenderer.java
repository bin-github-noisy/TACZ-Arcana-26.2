package group.taczexpands.client.mixin;

import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class MixinFogRenderer {
    private static final float TACZEXPANDS_DRONE_FOG_START = 2048.0f;
    private static final float TACZEXPANDS_DRONE_FOG_END = 3072.0f;

    @Inject(method = "setupFog", at = @At("RETURN"))
    private void taczexpands$droneAtmosphericFog(Camera camera, int renderDistance, DeltaTracker deltaTracker,
            float partialTick, ClientLevel level, CallbackInfoReturnable<FogData> cir) {
        if (!(Minecraft.getInstance().getCameraEntity() instanceof EntityKineticBullet)) {
            return;
        }
        FogData data = cir.getReturnValue();
        if (data == null) {
            return;
        }
        data.environmentalStart = TACZEXPANDS_DRONE_FOG_START;
        data.environmentalEnd = TACZEXPANDS_DRONE_FOG_END;
        data.skyEnd = TACZEXPANDS_DRONE_FOG_END;
        data.cloudEnd = TACZEXPANDS_DRONE_FOG_END;
    }
}