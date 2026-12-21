package group.taczexpands.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.client.particle.bedrock.particle.resource.ParticleDefinitionLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.HashMap;

@Mixin(value = ParticleDefinitionLoader.class, remap = false)
public class MixinParticleDefinitionLoader {

    @WrapOperation(method = "lambda$apply$0(Ljava/util/HashMap;Ljava/util/Map$Entry;)V", at = @At(value = "INVOKE",
            target = "Ljava/util/HashMap;putIfAbsent(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private static Object taczexpands$skipDuplicate(HashMap<Object, Object> map, Object key, Object value,
            Operation<Object> original) {
        if (map.containsKey(key)) {
            return null;
        }
        return original.call(map, key, value);
    }
}