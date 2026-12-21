package group.taczexpands.client.mixin;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.tacz.guns.GunMod;
import com.tacz.guns.client.resource.manager.DisplayManager;
import com.tacz.guns.client.resource.pojo.display.gun.GunDisplay;
import group.taczexpands.client.render.paint.PaintResources;
import group.taczexpands.client.render.surface.ModelTargets;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(value = DisplayManager.class, remap = false)
public abstract class MixinDisplayManager {
    // Gun displays are applied after the ammo/attachment/block tables and after ClientIndexManager,
    // so publishing paint inputs here is the first moment every input exists.
    @Inject(method = "apply", at = @At("TAIL"))
    private void taczexpands$publishPaintAfterGunDisplays(Map<Identifier, JsonElement> map, ResourceManager manager,
                                                          ProfilerFiller profiler, CallbackInfo ci) {
        DisplayManager<?> self = (DisplayManager<?>) (Object) this;
        GunMod.LOGGER.info("Arcana display apply {}: parsed {} of {}", self.getDataClass().getSimpleName(),
                self.getAllData().size(), map.size());
        if (self.getDataClass() == GunDisplay.class) {
            ModelTargets.refresh();
            PaintResources.reload();
        }
    }

    @WrapOperation(method = "apply", at = @At(value = "INVOKE", target = "Lcom/google/gson/Gson;fromJson(Lcom/google/gson/JsonElement;Ljava/lang/Class;)Ljava/lang/Object;"))
    private Object taczexpands$skipInvalidDisplay(Gson gson, JsonElement element, Class<?> type, Operation<Object> original,
                                                   @Local(ordinal = 0) Identifier id) {
        try {
            return original.call(gson, element, type);
        } catch (RuntimeException error) {
            GunMod.LOGGER.warn("Skipping invalid display data {}: {}", id, error.toString());
            return null;
        }
    }
}