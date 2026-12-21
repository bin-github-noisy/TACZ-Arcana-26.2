package group.taczexpands.common.crafting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.world.item.crafting.Recipe;

public final class LegacyRecipeSupport {
    private static final String FORGE_TAG_PREFIX = "forge:";
    private static final String COMMON_TAG_PREFIX = "c:";

    private LegacyRecipeSupport() {
    }

    public static Codec<Recipe<?>> patchCodec(Codec<Recipe<?>> delegate) {
        return new Codec<>() {
            @Override
            @SuppressWarnings("unchecked")
            public <T> DataResult<Pair<Recipe<?>, T>> decode(DynamicOps<T> ops, T input) {
                if (ops instanceof JsonOps && input instanceof JsonElement element) {
                    return delegate.decode(ops, (T) rewriteTags(element));
                }
                return delegate.decode(ops, input);
            }

            @Override
            public <T> DataResult<T> encode(Recipe<?> input, DynamicOps<T> ops, T prefix) {
                return delegate.encode(input, ops, prefix);
            }
        };
    }

    public static JsonElement rewriteTags(JsonElement element) {
        if (!element.isJsonObject()) {
            return element;
        }
        JsonObject root = element.getAsJsonObject().deepCopy();
        JsonElement materials = root.get("materials");
        if (materials == null || !materials.isJsonArray()) {
            return root;
        }
        for (JsonElement material : materials.getAsJsonArray()) {
            if (!material.isJsonObject()) {
                continue;
            }
            JsonElement item = material.getAsJsonObject().get("item");
            if (item == null || !item.isJsonObject()) {
                continue;
            }
            JsonObject itemObject = item.getAsJsonObject();
            JsonElement tag = itemObject.get("tag");
            if (tag == null || !tag.isJsonPrimitive() || !tag.getAsString().startsWith(FORGE_TAG_PREFIX)) {
                continue;
            }
            itemObject.addProperty("tag", COMMON_TAG_PREFIX
                    + tag.getAsString().substring(FORGE_TAG_PREFIX.length()));
        }
        return root;
    }
}