package group.taczexpands.client.mixin;

import group.taczexpands.client.input.KeyInputs;

import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Minecraft.class)
public class MixinMinecraft {
    @Inject(
            method = "handleKeybinds",
            at = @At(value = "HEAD"))
    private void hookHandleKeybinds(CallbackInfo ci) {
        KeyInputs.INSTANCE.onHandleKeybinds();
    }
}