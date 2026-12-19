package group.taczexpands.client.mixin;

import group.taczexpands.client.input.InputManager;
import group.taczexpands.client.input.RemoteCameraSession;

import net.minecraft.client.MouseHandler;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.common.MinecraftForge;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MouseHandler.class)
public class MixinMouseHandler {
    @Shadow
    private double accumulatedDX;

    @Shadow
    private double accumulatedDY;

    @Inject(
            method = "turnPlayer",
            at = @At(value = "HEAD"),
            cancellable = true)
    private void hookTurnPlayer(CallbackInfo ci) {
        if (!RemoteCameraSession.INSTANCE.isActive()) {
            return;
        }
        InputManager.INSTANCE.turn(accumulatedDX, accumulatedDY);
        accumulatedDX = 0.0D;
        accumulatedDY = 0.0D;
        ci.cancel();
    }

    @Inject(
            method = "onScroll",
            at = @At(value = "HEAD"),
            cancellable = true)
    private void hookOnScroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
        InputEvent.MouseScrollingEvent event = new InputEvent.MouseScrollingEvent(yOffset);
        MinecraftForge.EVENT_BUS.post(event);
        if (event.isCanceled()) {
            ci.cancel();
        }
    }
}
