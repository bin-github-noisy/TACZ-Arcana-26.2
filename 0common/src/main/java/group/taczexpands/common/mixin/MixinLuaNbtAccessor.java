package group.taczexpands.common.mixin;

import com.tacz.guns.api.util.LuaNbtAccessor;
import group.taczexpands.common.accessor.ILuaNbtAccessorExt;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LuaNbtAccessor.class, remap = false)
public abstract class MixinLuaNbtAccessor implements ILuaNbtAccessorExt {
    @Unique
    private ItemStack taczexpands$owner;

    @Unique
    private String taczexpands$path;

    @Shadow
    public abstract CompoundTag nbt();

    @Override
    public void taczexpands$bind(ItemStack owner, String path) {
        this.taczexpands$owner = owner;
        this.taczexpands$path = path;
    }

    @Inject(method = "from(Lnet/minecraft/world/item/ItemStack;)Lcom/tacz/guns/api/util/LuaNbtAccessor;", at = @At("RETURN"), cancellable = true, remap = false)
    private static void taczexpands$bindRoot(ItemStack stack, CallbackInfoReturnable<LuaNbtAccessor> cir) {
        LuaNbtAccessor root = cir.getReturnValue();
        if (root == null) {
            return;
        }
        MixinLuaNbtAccessor accessor = (MixinLuaNbtAccessor) (Object) root;
        accessor.taczexpands$owner = stack;
        accessor.taczexpands$path = "";
    }

    @Inject(method = "getCompound", at = @At("RETURN"), cancellable = true, remap = false)
    private void taczexpands$bindChild(String key, CallbackInfoReturnable<LuaNbtAccessor> cir) {
        LuaNbtAccessor child = cir.getReturnValue();
        if (child == null || taczexpands$owner == null) {
            return;
        }
        String base = taczexpands$path;
        String childPath = (base == null || base.isEmpty()) ? key : base + "." + key;
        CompoundTag live = taczexpands$live();
        CompoundTag childTag = (live == null) ? null : live.getCompound(key).orElse(null);
        if (childTag != null) {
            child = LuaNbtAccessor.from(childTag);
        }
        MixinLuaNbtAccessor accessor = (MixinLuaNbtAccessor) (Object) child;
        accessor.taczexpands$owner = taczexpands$owner;
        accessor.taczexpands$path = childPath;
        cir.setReturnValue(child);
    }

    @Inject(method = "getInt", at = @At("HEAD"), cancellable = true, remap = false)
    private void taczexpands$liveGetInt(String key, CallbackInfoReturnable<Integer> cir) {
        CompoundTag live = taczexpands$live();
        if (live != null) {
            cir.setReturnValue(live.getIntOr(key, 0));
        }
    }

    @Inject(method = "getString", at = @At("HEAD"), cancellable = true, remap = false)
    private void taczexpands$liveGetString(String key, CallbackInfoReturnable<String> cir) {
        CompoundTag live = taczexpands$live();
        if (live != null) {
            cir.setReturnValue(live.getStringOr(key, ""));
        }
    }

    @Unique
    private CompoundTag taczexpands$live() {
        ItemStack owner = taczexpands$owner;
        if (owner == null) {
            return null;
        }
        CompoundTag root = owner.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        String path = taczexpands$path;
        if (path == null || path.isEmpty()) {
            return root;
        }
        CompoundTag current = root;
        for (String part : taczexpands$parts(path)) {
            if (part.isEmpty()) {
                continue;
            }
            CompoundTag next = current.getCompound(part).orElse(null);
            if (next == null) {
                return null;
            }
            current = next;
        }
        return current;
    }

    @Unique
    private static String[] taczexpands$parts(String path) {
        return path.split(java.util.regex.Pattern.quote("."));
    }

    @Inject(method = "putInt", at = @At("RETURN"), remap = false)
    private void taczexpands$afterPutInt(String key, int value, CallbackInfo ci) {
        taczexpands$flush(key);
    }

    @Inject(method = "putDouble", at = @At("RETURN"), remap = false)
    private void taczexpands$afterPutDouble(String key, double value, CallbackInfo ci) {
        taczexpands$flush(key);
    }

    @Inject(method = "putFloat", at = @At("RETURN"), remap = false)
    private void taczexpands$afterPutFloat(String key, float value, CallbackInfo ci) {
        taczexpands$flush(key);
    }

    @Inject(method = "putLong", at = @At("RETURN"), remap = false)
    private void taczexpands$afterPutLong(String key, long value, CallbackInfo ci) {
        taczexpands$flush(key);
    }

    @Inject(method = "putString", at = @At("RETURN"), remap = false)
    private void taczexpands$afterPutString(String key, String value, CallbackInfo ci) {
        taczexpands$flush(key);
    }

    @Inject(method = "putBoolean", at = @At("RETURN"), remap = false)
    private void taczexpands$afterPutBoolean(String key, boolean value, CallbackInfo ci) {
        taczexpands$flush(key);
    }

    @Inject(method = "putCompound", at = @At("RETURN"), remap = false)
    private void taczexpands$afterPutCompound(String key, LuaNbtAccessor value, CallbackInfo ci) {
        taczexpands$flush(key);
    }

    @Unique
    private void taczexpands$flush(String key) {
        ItemStack owner = taczexpands$owner;
        if (owner == null || key == null) {
            return;
        }
        Tag value = nbt().get(key);
        String path = taczexpands$path;
        CustomData.update(DataComponents.CUSTOM_DATA, owner, tag -> {
            if (path == null || path.isEmpty()) {
                if (value == null) {
                    tag.remove(key);
                } else {
                    tag.put(key, value.copy());
                }
                return;
            }
            CompoundTag parent = taczexpands$resolve(tag, path);
            if (value == null) {
                parent.remove(key);
            } else {
                parent.put(key, value.copy());
            }
        });
    }

    @Unique
    private static CompoundTag taczexpands$resolve(CompoundTag root, String path) {
        CompoundTag current = root;
        for (String part : taczexpands$parts(path)) {
            if (part.isEmpty()) {
                continue;
            }
            CompoundTag next = current.getCompound(part).orElse(null);
            if (next == null) {
                next = new CompoundTag();
                current.put(part, next);
            }
            current = next;
        }
        return current;
    }
}