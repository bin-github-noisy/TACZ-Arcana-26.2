package group.taczexpands.client.render.paint;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.client.resource.index.ClientAttachmentIndex;
import com.tacz.guns.client.resource.index.ClientAttachmentVariantIndex;
import com.tacz.guns.client.resource.index.ClientSlotAdapterIndex;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Base-model attachment layers available in this TACZ build. */
public final class PaintAttachmentSelection {
    private PaintAttachmentSelection() {}
    record Selected(Object index, ResourceLocation original, boolean useLod) {}

    static List<Selected> installedNear(ItemStack gun, Predicate<AttachmentType> visible) {
        IGun accessor = IGun.getIGunOrNull(gun);
        if (accessor == null) return List.of();
        List<Selected> result = new ArrayList<>();
        for (AttachmentType type : AttachmentType.values()) {
            if (type == AttachmentType.NONE || !visible.test(type)) continue;
            ItemStack attachment = accessor.getAttachment(gun, type);
            if (attachment.isEmpty()) attachment = accessor.getBuiltinAttachment(gun, type);
            IAttachment item = IAttachment.getIAttachmentOrNull(attachment);
            if (item == null) continue;
            ResourceLocation id = item.getAttachmentId(attachment);
            var index = TimelessAPI.getClientAttachmentIndex(id).orElse(null);
            if (index == null) continue;
            result.addAll(layers(index));
        }
        return result;
    }

    static List<Selected> layers(ClientAttachmentIndex index) {
        List<Selected> result = new ArrayList<>();
        if (index.getAttachmentModel() != null && index.getModelTexture() != null) {
            result.add(new Selected(index, index.getModelTexture(), false));
        }
        var lod = index.getLodModel();
        if (lod != null && lod.getLeft() != null && lod.getRight() != null) {
            result.add(new Selected(index, lod.getRight(), true));
        }
        return result;
    }

    public static Object body(ClientAttachmentIndex index, ClientAttachmentVariantIndex variant, boolean useLod) {
        if (useLod) return index;
        if (variant != null && variant.isReplaceMode()) return variant;
        return index;
    }

    static List<Selected> layers(ClientAttachmentIndex index, ClientAttachmentVariantIndex variant,
                                 ClientSlotAdapterIndex adapter, ResourceLocation lodTexture) {
        List<Selected> result = new ArrayList<>();
        if (adapter != null) {
            result.add(new Selected(adapter, adapter.getModelTexture(), false));
        }
        if (variant != null) {
            result.add(new Selected(variant, variant.getModelTexture(), false));
        }
        if (index != null) {
            result.add(new Selected(index, index.getModelTexture(), false));
            if (lodTexture != null) {
                result.add(new Selected(index, lodTexture, true));
            }
        }
        return result;
    }
}