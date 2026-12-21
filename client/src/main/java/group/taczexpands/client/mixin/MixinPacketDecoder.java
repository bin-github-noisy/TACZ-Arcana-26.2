package group.taczexpands.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.GunMod;
import net.minecraft.network.PacketDecoder;
import net.minecraft.network.codec.StreamCodec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PacketDecoder.class)
public class MixinPacketDecoder {
    @WrapOperation(method = "decode", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/codec/StreamCodec;decode(Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object taczexpands$reportDecodeFailure(StreamCodec<?, ?> codec, Object buffer, Operation<Object> original) {
        try {
            return original.call(codec, buffer);
        } catch (Throwable error) {
            GunMod.LOGGER.error("Arcana packet decode failed for codec {}", codec, error);
            throw error;
        }
    }
}