package group.taczexpands.common.mixin;

import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.GunMod;
import com.tacz.guns.resource.manager.LootInjectionManager;
import com.tacz.guns.resource.pojo.data.loot.LootTableInjection;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(value = LootInjectionManager.class, remap = false)
public abstract class MixinLootInjectionManager {
    // The loader only catches JsonParseException/IllegalArgumentException, while the 26.2 loot
    // codec reports unknown loot functions through IllegalStateException and aborts the whole
    // reload. Invalid pack entries are skipped so the remaining injections still apply.
    @WrapOperation(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At(value = "INVOKE",
                    target = "Lcom/tacz/guns/resource/pojo/data/loot/LootTableInjection;fromJson(Lnet/minecraft/resources/Identifier;Lcom/google/gson/JsonElement;)Lcom/tacz/guns/resource/pojo/data/loot/LootTableInjection;"),
            require = 1)
    private LootTableInjection taczexpands$skipInvalidInjection(Identifier id, JsonElement element,
                                                               Operation<LootTableInjection> original) {
        try {
            return original.call(id, element);
        } catch (RuntimeException error) {
            GunMod.LOGGER.warn("Skipping invalid loot injection {}: {}", id, error.toString());
            return new LootTableInjection(List.of(), (LootTable) null, id);
        }
    }
}