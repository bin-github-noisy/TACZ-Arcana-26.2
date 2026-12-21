package group.taczexpands.common.mixin;

import com.google.gson.JsonElement;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import group.taczexpands.common.crafting.LegacyRecipeSupport;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

@Mixin(RecipeManager.class)
public class MixinRecipeManagerLegacyRecipes {
    @Unique
    private static final String TACZEXPANDS_LEGACY_PREFIX = "recipes";
    @Unique
    private static final String TACZEXPANDS_JSON_EXTENSION = ".json";

    @WrapOperation(method = "prepare", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/packs/resources/SimpleJsonResourceReloadListener;scanDirectory(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/resources/FileToIdConverter;Lcom/mojang/serialization/DynamicOps;Lcom/mojang/serialization/Codec;Ljava/util/Map;)V"))
    private static void taczexpands$scanLegacyRecipes(ResourceManager manager, FileToIdConverter lister,
            DynamicOps<JsonElement> ops, Codec<Recipe<?>> codec, Map<Identifier, Recipe<?>> output,
            Operation<Void> original) {
        Codec<Recipe<?>> patched = LegacyRecipeSupport.patchCodec(codec);
        original.call(manager, lister, ops, patched, output);
        original.call(manager, new FileToIdConverter(TACZEXPANDS_LEGACY_PREFIX, TACZEXPANDS_JSON_EXTENSION),
                ops, patched, output);
    }
}