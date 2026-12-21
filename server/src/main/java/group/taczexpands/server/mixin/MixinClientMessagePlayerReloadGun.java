package group.taczexpands.server.mixin;

import com.tacz.guns.network.message.ClientMessagePlayerReloadGun;
import group.taczexpands.server.listener.PlayerListener;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientMessagePlayerReloadGun.class, remap = false)
public class MixinClientMessagePlayerReloadGun {

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true, require = 0)
    private void hookHandle(ServerPlayer player, PacketSender sender, CallbackInfo ci) {
        if (player == null) {
            return;
        }
        PlayerListener.PlayerState state = PlayerListener.INSTANCE.getPlayerStates(player);
        if (state.getSuppressReloadUntil() > player.level().getLevelData().getGameTime()) {
            ci.cancel();
        }
    }
}