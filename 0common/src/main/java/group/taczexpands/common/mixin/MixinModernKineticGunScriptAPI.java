package group.taczexpands.common.mixin;

import com.tacz.guns.item.ModernKineticGunScriptAPI;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.pojo.data.gun.BulletData;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.resource.pojo.data.gun.InaccuracyType;
import group.taczexpands.common.accessor.IAccessorGunData;
import group.taczexpands.common.accessor.ILuaNbtAccessorExt;
import group.taczexpands.common.api.GunScriptAPICommon;
import group.taczexpands.common.nbt.GunExtras;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ModernKineticGunScriptAPI.class, remap = false)
public class MixinModernKineticGunScriptAPI {
    @Shadow
    private LivingEntity shooter;

    @Shadow
    private ItemStack itemStack;

    @Shadow
    private com.tacz.guns.api.util.LuaNbtAccessor nbtUtil;

    @Inject(method = "getNbt", at = @At("HEAD"), cancellable = true, remap = false)
    private void taczexpands$syncNbt(CallbackInfoReturnable<com.tacz.guns.api.util.LuaNbtAccessor> cir) {
        if (itemStack == null || itemStack.isEmpty()) {
            return;
        }
        com.tacz.guns.api.util.LuaNbtAccessor accessor = nbtUtil;
        if (accessor == null) {
            accessor = com.tacz.guns.api.util.LuaNbtAccessor.from(itemStack);
            nbtUtil = accessor;
        }
        ((ILuaNbtAccessorExt) (Object) accessor).taczexpands$bind(itemStack, "");
        net.minecraft.nbt.CompoundTag live = itemStack
                .getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                        net.minecraft.world.item.component.CustomData.EMPTY)
                .copyTag();
        net.minecraft.nbt.CompoundTag mine = accessor.nbt();
        for (String key : new java.util.ArrayList<>(mine.keySet())) {
            if (!live.contains(key)) {
                mine.remove(key);
            }
        }
        for (String key : live.keySet()) {
            net.minecraft.nbt.Tag value = live.get(key);
            if (value != null) {
                mine.put(key, value.copy());
            }
        }
        cir.setReturnValue(accessor);
    }

    @ModifyArg(method = "lambda$shootOnce$0", at = @At(value = "INVOKE", target = "Lcom/tacz/guns/api/item/gun/AbstractGunItem;doBulletSpread(Lcom/tacz/guns/entity/shooter/ShooterDataHolder;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/projectile/Projectile;IFFFF)V", remap = false), index = 6, require = 0)
    public float modifySpread(float value) {
        var inaccuracyType = InaccuracyType.getInaccuracyType(shooter);
        float modifier = GunExtras.INSTANCE.getSpreadModifier(shooter, itemStack, inaccuracyType);

        if (!shooter.onGround() && !shooter.isSwimming() && !shooter.isFallFlying() && !shooter.isPassenger() && !shooter.onClimbable()) {
            modifier *= GunExtras.INSTANCE.getJumpSpreadModifier(shooter, itemStack);
        }

        return value * modifier;
    }

    @Redirect(method = "spawnProjectiles", at = @At(value = "INVOKE", target = "Lcom/tacz/guns/resource/pojo/data/gun/GunData;getAmmoId()Lnet/minecraft/resources/Identifier;", remap = false), require = 0)
    public Identifier hookGetAmmoId(GunData instance) {
        return IAccessorGunData.getCurrentAmmoId(instance, itemStack);
    }

    @Redirect(method = "shootOnce", at = @At(value = "INVOKE", target = "Lcom/tacz/guns/resource/index/CommonGunIndex;getBulletData()Lcom/tacz/guns/resource/pojo/data/gun/BulletData;", remap = false), require = 0)
    public BulletData hookGetBulletData(CommonGunIndex instance) {
        return IAccessorGunData.getCurrentBulletData(instance.getGunData(), itemStack);
    }

    @ModifyArg(method = "scheduleCycle", at = @At(value = "INVOKE", target = "Lcom/tacz/guns/util/CycleTaskHelper;addCycleTask(Ljava/util/function/BooleanSupplier;JJI)V", remap = false), index = 1, require = 0)
    public long clampSafeAsyncDelay(long delayMs) {
        if (delayMs > 10000L) {
            return delayMs / 1000L;
        }
        return delayMs;
    }

    @Unique
    public float getReloadTimeModifier() {
        return GunExtras.INSTANCE.getReloadTimeModifier(shooter, itemStack);
    }

    @Unique
    public float getBoltTimeModifier() {
        return GunExtras.INSTANCE.getBoltTimeModifier(shooter, itemStack);
    }

    @Unique
    public int getPlayerScoreInt(String scoreName) {
        if (shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getGetPlayerScoreIntClientDelegate();
            if (delegate != null) {
                return delegate.invoke(shooter, scoreName);
            }
            return 0;
        } else {
            var delegate = GunScriptAPICommon.INSTANCE.getGetPlayerScoreIntServerDelegate();
            if (delegate != null) {
                return delegate.invoke(shooter, scoreName);
            }
            return 0;
        }
    }

    @Unique
    public float getPlayerScoreFloat(String scoreName) {
        if (shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getGetPlayerScoreFloatClientDelegate();
            if (delegate != null) {
                return delegate.invoke(shooter, scoreName);
            }
            return 0.0f;
        } else {
            var delegate = GunScriptAPICommon.INSTANCE.getGetPlayerScoreFloatServerDelegate();
            if (delegate != null) {
                return delegate.invoke(shooter, scoreName);
            }
            return 0.0f;
        }
    }

    @Unique
    public String getPlayerScoreString(String scoreName) {
        if (shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getGetPlayerScoreStringClientDelegate();
            if (delegate != null) {
                return delegate.invoke(shooter, scoreName);
            }
            return "";
        } else {
            var delegate = GunScriptAPICommon.INSTANCE.getGetPlayerScoreStringServerDelegate();
            if (delegate != null) {
                return delegate.invoke(shooter, scoreName);
            }
            return "";
        }
    }

    @Unique
    public boolean setPlayerScoreInt(String scoreName, int value) {
        if (!shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getSetPlayerScoreIntDelegate();
            if (delegate != null) {
                return delegate.invoke(shooter, scoreName, value);
            }
            return false;
        }
        return false;
    }

    @Unique
    public boolean setPlayerScoreFloat(String scoreName, float value) {
        if (!shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getSetPlayerScoreFloatDelegate();
            if (delegate != null) {
                return delegate.invoke(shooter, scoreName, value);
            }
            return false;
        }
        return false;
    }

    @Unique
    public boolean setPlayerScoreString(String scoreName, String value) {
        if (!shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getSetPlayerScoreStringDelegate();
            if (delegate != null) {
                return delegate.invoke(shooter, scoreName, value);
            }
            return false;
        }
        return false;
    }

    @Unique
    public boolean dispatchSignal(String signal, int duration) {
        if (!shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getDispatchSignalDelegate();
            if (delegate != null) {
                return delegate.invoke(shooter, signal, duration);
            }
            return false;
        }
        return false;
    }

    @Nullable
    @Unique
    public String parseExpression(String expression) {
        if (!shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getParseExpressionDelegate();
            if (delegate != null) {
                return delegate.invoke(shooter, expression);
            }
        }
        return null;
    }

    @Unique
    public void refreshVariable(String variable) {
        if (shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getRefreshVariableDelegate();
            if (delegate != null) {
                delegate.invoke(shooter, variable);
            }
        }
    }

    @Unique
    public void refreshAllVariable() {
        if (shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getRefreshAllVariableDelegate();
            if (delegate != null) {
                delegate.invoke(shooter);
            }
        }
    }

    @Unique
    public void modify(String name, String action, String expression) {
        if (!shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getModifyDelegate();
            if (delegate != null) {
                delegate.invoke(shooter, name, action, expression);
            }
        }
    }

    @Unique
    public void storeLockingTarget() {
        if (!shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getStoreLockingTarget();
            if (delegate != null) {
                delegate.invoke(shooter);
            }
        }
    }

    @Unique
    public int getWindowWidth() {
        if (shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getWindowWidthClientDelegate();
            if (delegate != null) return delegate.invoke();
        }
        return 0;
    }

    @Unique
    public int getWindowHeight() {
        if (shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getWindowHeightClientDelegate();
            if (delegate != null) return delegate.invoke();
        }
        return 0;
    }

    @Unique
    public int getGuiScaledWidth() {
        if (shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getGuiScaledWidthClientDelegate();
            if (delegate != null) return delegate.invoke();
        }
        return 0;
    }

    @Unique
    public int getGuiScaledHeight() {
        if (shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getGuiScaledHeightClientDelegate();
            if (delegate != null) return delegate.invoke();
        }
        return 0;
    }

    @Unique
    public double getGuiScale() {
        if (shooter.level().isClientSide()) {
            var delegate = GunScriptAPICommon.INSTANCE.getGuiScaleClientDelegate();
            if (delegate != null) return delegate.invoke();
        }
        return 0.0;
    }


}