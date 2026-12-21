package group.taczexpands.common.coremod

import com.tacz.guns.api.DefaultAssets
import com.tacz.guns.api.TimelessAPI
import com.tacz.guns.api.item.IAmmo
import com.tacz.guns.api.item.IAmmoBox
import com.tacz.guns.api.item.IGun
import com.tacz.guns.api.item.attachment.AttachmentType
import com.tacz.guns.api.item.nbt.AmmoBoxItemDataAccessor
import com.tacz.guns.api.item.nbt.AmmoItemDataAccessor
import com.tacz.guns.api.item.nbt.AttachmentItemDataAccessor
import com.tacz.guns.api.item.nbt.GunItemDataAccessor
import com.tacz.guns.resource.index.CommonGunIndex
import group.taczexpands.common.accessor.IAccessorGunData
import group.taczexpands.common.nbt.AttachmentExtras
import group.taczexpands.common.nbt.GunExtras
import group.taczexpands.common.nbt.customTag
import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack
import java.util.*
import kotlin.jvm.optionals.getOrNull

object PluginWrapper {
    @JvmStatic
    fun isAmmoOfGun(instance: IAmmo, gun: ItemStack, ammo: ItemStack): Boolean {
        val iGun = gun.item
        val iAmmo = ammo.item
        if (iGun is IGun && iAmmo is IAmmo) {
            val gunId: Identifier = iGun.getGunId(gun)
            val ammoId: Identifier = iAmmo.getAmmoId(ammo)
            val gunIndex = TimelessAPI.getCommonGunIndex(gunId).orElse(null)
            val gunData = gunIndex?.gunData
            val currentAmmoId = gunData?.let { IAccessorGunData.getCurrentAmmoId(it, gun) }
            return gunData != null && (
                currentAmmoId == ammoId ||
                    gunData.ammoId == ammoId ||
                    IAccessorGunData.isValidAmmoId(gunData, gun, ammoId)
                )
        }
        return false
    }

    @JvmStatic
    fun isAmmoBoxOfGun(instance: IAmmoBox, gun: ItemStack, ammoBox: ItemStack): Boolean {
        val iGun = gun.item
        val iAmmoBox = ammoBox.item
        if (iGun is IGun && iAmmoBox is IAmmoBox) {
            if (instance.isAllTypeCreative(ammoBox)) {
                return true
            }
            val ammoId: Identifier = iAmmoBox.getAmmoId(ammoBox)
            if (ammoId == DefaultAssets.EMPTY_AMMO_ID) {
                return false
            }
            val gunId: Identifier = iGun.getGunId(gun)
            return TimelessAPI.getCommonGunIndex(gunId).map { gunIndex: CommonGunIndex ->
                val gunData = gunIndex.gunData
                IAccessorGunData.getCurrentAmmoId(gunData, gun) == ammoId ||
                    IAccessorGunData.isValidAmmoId(gunData, gun, ammoId)
            }.orElse(false)
        }
        return false
    }

    @JvmStatic
    fun getGunId(instance: GunItemDataAccessor, gun: ItemStack): Identifier {
        if (GunExtras.getUsingUnderBarrel(gun)) {
            val underBarrel = GunExtras.getUnderBarrel(gun)
            if (underBarrel != null) {
                if (TimelessAPI.getCommonGunIndex(underBarrel.gunId).getOrNull() != null)
                    return underBarrel.gunId
            }
        }

        val nbt = if (GunExtras.getUsingUnderBarrel(gun)) {
            GunExtras.getUnderBarrelRootTag(gun) ?: CompoundTag()
        } else {
            gun.customTag()
        }
        if (nbt.contains(GunItemDataAccessor.GUN_ID_TAG)) {
            val gunId = Identifier.tryParse(nbt.getStringOr(GunItemDataAccessor.GUN_ID_TAG, ""))
            return Objects.requireNonNullElse(gunId, DefaultAssets.EMPTY_GUN_ID)
        }
        return DefaultAssets.EMPTY_GUN_ID
    }

    @JvmStatic
    fun getOrCreateTag(itemStack: ItemStack): CompoundTag {
        if (GunExtras.getUsingUnderBarrel(itemStack)) {
            return GunExtras.getOrCreateUnderBarrelRootTag(itemStack)
        }
        return GunExtras.getOrCreateRootTag(itemStack)
    }

    @JvmStatic
    fun getAttachmentTagPreCheck(gunAccessor: GunItemDataAccessor, gun: ItemStack, type: AttachmentType, tag: CompoundTag) {
        val key = GunItemDataAccessor.GUN_ATTACHMENT_BASE + type.name
        if (!tag.contains(key)) {
            if (gunAccessor.getBuiltInAttachmentId(gun, type) != DefaultAssets.EMPTY_ATTACHMENT_ID) {
                val components = CompoundTag()
                components.put(DataComponents.CUSTOM_DATA.toString(), CompoundTag())
                val newTag = CompoundTag()
                newTag.put("components", components)
                tag.put(key, newTag)
            }
        }

    }
}