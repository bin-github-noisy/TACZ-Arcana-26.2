package group.taczexpands.client.mixin;

import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Frustum.class)
public class MixinFrustum {
    private static boolean taczexpands$isDroneCamera() {
        return Minecraft.getInstance().getCameraEntity() instanceof EntityKineticBullet;
    }

    @Inject(method = "isVisible", at = @At("HEAD"), cancellable = true)
    private void taczexpands$droneVisible(AABB aabb, CallbackInfoReturnable<Boolean> cir) {
        if (taczexpands$isDroneCamera()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = "cubeInFrustum(Lnet/minecraft/world/level/levelgen/structure/BoundingBox;)I",
            at = @At("HEAD"),
            cancellable = true)
    private void taczexpands$droneOctree(BoundingBox box, CallbackInfoReturnable<Integer> cir) {
        if (taczexpands$isDroneCamera()) {
            cir.setReturnValue(-2);
        }
    }

    @Inject(method = "cubeInFrustum(DDDDDD)I", at = @At("HEAD"), cancellable = true)
    private void taczexpands$droneCube(double minX, double minY, double minZ, double maxX, double maxY,
            double maxZ, CallbackInfoReturnable<Integer> cir) {
        if (taczexpands$isDroneCamera()) {
            cir.setReturnValue(-2);
        }
    }
}