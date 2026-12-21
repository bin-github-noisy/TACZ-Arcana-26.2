package group.taczexpands.common.mixin;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.resource.CommonAssetsManager;
import com.tacz.guns.resource.manager.CommonDataManager;
import com.tacz.guns.resource.manager.INetworkCacheReloadListener;
import com.tacz.guns.resource.network.DataType;
import group.taczexpands.common.accessor.IAccessorCommonDataManager;
import group.taczexpands.common.data.AttachmentTypeAdapter;
import group.taczexpands.common.data.GunExtraAmmo;
import group.taczexpands.common.data.ResistanceTable;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Type;

@Mixin(value = CommonAssetsManager.class, remap = false)
public abstract class MixinCommonAssetsManager implements IAccessorCommonDataManager {
    @WrapOperation(method = "<clinit>", at = @At(value = "INVOKE",
            target = "Lcom/google/gson/GsonBuilder;registerTypeAdapter(Ljava/lang/reflect/Type;Ljava/lang/Object;)Lcom/google/gson/GsonBuilder;",
            ordinal = 0), require = 1)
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
    @Shadow
    protected abstract <T extends INetworkCacheReloadListener> T register(T listener);

    @Shadow
    @Final
    @Mutable
    public static Gson GSON;

    @Unique
    private CommonDataManager<GunExtraAmmo> taczexpands$ammoData;

    @Unique
    private CommonDataManager<ResistanceTable> taczexpands$resistanceTable;

    @Unique
    private static boolean taczexpands$attachmentTypeAdapterRegistered;

    @Inject(method = "reloadAndRegister", at = @At(value = "HEAD"))
    private void injectCustomManager(CallbackInfo ci) {
        if (!taczexpands$attachmentTypeAdapterRegistered) {
            taczexpands$attachmentTypeAdapterRegistered = true;
            GSON = GSON.newBuilder()
                    .registerTypeAdapter(AttachmentType.class, new AttachmentTypeAdapter<>(AttachmentType.class))
                    .create();
        }
        taczexpands$ammoData = register(new CommonDataManager<>(DataType.valueOf("AMMO_DATA"), GunExtraAmmo.class, GSON, "data/ammo", "AmmoDataLoader"));
        taczexpands$resistanceTable = register(new CommonDataManager<>(DataType.valueOf("RESISTANCE_TABLE_DATA"), ResistanceTable.class, GSON, "data/resistance_tables", "ResistanceTableDataLoader"));
    }

    @Override
    public GunExtraAmmo taczexpands$getAmmoData(Identifier id) {
        return taczexpands$ammoData.getData(id);
    }

    @Override
    public ResistanceTable taczexpands$getResistanceTableData(Identifier id) {
        return taczexpands$resistanceTable.getData(id);
    }

}