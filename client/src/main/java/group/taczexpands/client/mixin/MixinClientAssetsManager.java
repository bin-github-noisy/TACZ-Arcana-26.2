package group.taczexpands.client.mixin;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.GunMod;
import com.tacz.guns.client.resource.ClientAssetsManager;
import com.tacz.guns.client.resource.pojo.model.BedrockModelPOJO;
import group.taczexpands.client.accessor.IAccessorBedrockModelPOJO;
import group.taczexpands.client.config.ClientConfig;
import group.taczexpands.client.render.model.CoplanarFaceSeparation;
import group.taczexpands.client.util.RenderHelper;
import net.minecraft.resources.Identifier;
import org.luaj.vm2.LuaTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Type;

@Mixin(value = ClientAssetsManager.class, remap = false)
public class MixinClientAssetsManager {
    @WrapOperation(method = "<clinit>", at = @At(value = "INVOKE",
            target = "Lcom/google/gson/GsonBuilder;registerTypeAdapter(Ljava/lang/reflect/Type;Ljava/lang/Object;)Lcom/google/gson/GsonBuilder;",
            ordinal = 0))
    private static GsonBuilder taczexpands$lenientIdentifier(GsonBuilder builder, Type type, Object adapter,
                                                            Operation<GsonBuilder> original) {
        return original.call(builder, type, (JsonDeserializer<Identifier>) (element, elementType, context) ->
                taczexpands$parseIdentifier(element));
    }

    private static Identifier taczexpands$parseIdentifier(JsonElement element) {
        if (element == null || element.isJsonNull()) return null;
        try {
            if (element.isJsonPrimitive()) return Identifier.parse(element.getAsString());
            if (element.isJsonObject()) {
                JsonObject object = element.getAsJsonObject();
                for (String key : new String[]{"id", "model", "texture", "name", "location"}) {
                    JsonElement candidate = object.get(key);
                    if (candidate != null && candidate.isJsonPrimitive()) {
                        return Identifier.parse(candidate.getAsString());
                    }
                }
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    // Every gun, attachment, ammo and block model is built from a POJO handed out here.
    @Inject(method = "getBedrockModelPOJO", at = @At("RETURN"))
    private void taczexpands$separateCoplanarFaces(Identifier id, CallbackInfoReturnable<BedrockModelPOJO> cir) {
        BedrockModelPOJO pojo = cir.getReturnValue();
        if (pojo == null) return;
        if (ClientConfig.INSTANCE.getCoplanarFaceSeparationNamespaces().get().contains(id.getNamespace())) {
            CoplanarFaceSeparation.separateOnce(pojo);
        }
        IAccessorBedrockModelPOJO accessor = (IAccessorBedrockModelPOJO) pojo;
        if (!accessor.taczexpands$isPatched()) {
            RenderHelper.INSTANCE.patchBedrockModel(pojo);
            accessor.taczexpands$setPatched(true);
        }
    }

    @Inject(method = "getScript", at = @At("RETURN"), cancellable = true)
    private void taczexpands$scriptAlias(Identifier id, CallbackInfoReturnable<LuaTable> cir) {
        if (cir.getReturnValue() != null) return;
        Identifier fallback = taczexpands$aliasOf(id);
        if (fallback == null) return;
        LuaTable script = ClientAssetsManager.INSTANCE.getScript(fallback);
        if (script != null) {
            GunMod.LOGGER.warn("Script {} is missing, falling back to {}", id, fallback);
            cir.setReturnValue(script);
        }
    }

    private static Identifier taczexpands$aliasOf(Identifier id) {
        if (id == null || !"lrtactical".equals(id.getNamespace())) return null;
        return switch (id.getPath()) {
            case "consumable_movement_state_machine" ->
                    Identifier.fromNamespaceAndPath("lrtactical", "consumable_state_machine");
            default -> null;
        };
    }
}