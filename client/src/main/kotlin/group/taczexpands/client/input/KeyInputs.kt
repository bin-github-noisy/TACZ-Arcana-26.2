package group.taczexpands.client.input

import com.mojang.blaze3d.platform.InputConstants
import com.tacz.guns.api.TimelessAPI
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator
import com.tacz.guns.api.entity.IGunOperator
import com.tacz.guns.api.item.IGun
import com.tacz.guns.client.gameplay.LocalPlayerReload
import com.tacz.guns.client.input.ShootKey
import com.tacz.guns.init.ModItems
import group.taczexpands.common.compat.get
import group.taczexpands.client.gui.SelectAmmoScreen
import group.taczexpands.client.mixin.accessor.IAccessorKeyMapping
import group.taczexpands.client.network.NetworkManager
import group.taczexpands.client.render.HookManager
import group.taczexpands.common.TACZExpandsCommon.Companion.LOGGER
import group.taczexpands.common.accessor.IAccessorGunData
import group.taczexpands.common.data.HookData
import group.taczexpands.common.network.c2s.C2SActionKey
import group.taczexpands.common.network.v2.c2s.C2SMouseScroll
import group.taczexpands.common.network.v2.s2c.S2CActionLockState
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.player.Input
import net.minecraftforge.client.event.ClientPlayerNetworkEvent
import net.minecraftforge.client.event.InputEvent
import net.minecraftforge.client.event.RegisterKeyMappingsEvent
import net.minecraftforge.event.TickEvent
import group.taczexpands.common.eventbus.SubscribeEvent

object KeyInputs {
    private val GUN_CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("taczexpands", "gun"))

    val SwitchAmmoKey = KeyMapping(
        "key.taczexpands.switch_ammo.desc",
        InputConstants.Type.KEYBOARD,
        InputConstants.KEY_V,
        GUN_CATEGORY
    )

    val SwitchUnderBarrelKey = KeyMapping(
        "key.taczexpands.switch_under_barrel.desc",
        InputConstants.Type.KEYBOARD,
        InputConstants.KEY_I,
        GUN_CATEGORY
    )

    val Action1Key = KeyMapping(
        "key.taczexpands.action_1.desc",
        InputConstants.Type.KEYBOARD,
        InputConstants.KEY_NUMPAD1,
        GUN_CATEGORY
    )

    val Action2Key = KeyMapping(
        "key.taczexpands.action_2.desc",
        InputConstants.Type.KEYBOARD,
        InputConstants.KEY_NUMPAD2,
        GUN_CATEGORY
    )

    val Action3Key = KeyMapping(
        "key.taczexpands.action_3.desc",
        InputConstants.Type.KEYBOARD,
        InputConstants.KEY_NUMPAD3,
        GUN_CATEGORY
    )

    val Action4Key = KeyMapping(
        "key.taczexpands.action_4.desc",
        InputConstants.Type.KEYBOARD,
        InputConstants.KEY_NUMPAD4,
        GUN_CATEGORY
    )

    val ToggleLaserKey = KeyMapping(
        "key.taczexpands.toggle_laser.desc",
        InputConstants.Type.KEYBOARD,
        InputConstants.KEY_NUMPAD5,
        GUN_CATEGORY
    )

    val ToggleFlashlightKey = KeyMapping(
        "key.taczexpands.toggle_flashlight.desc",
        InputConstants.Type.KEYBOARD,
        InputConstants.KEY_NUMPAD6,
        GUN_CATEGORY
    )

    fun init(event: RegisterKeyMappingsEvent) {
        event.register(SwitchAmmoKey)
        event.register(SwitchUnderBarrelKey)
        event.register(Action1Key)
        event.register(Action2Key)
        event.register(Action3Key)
        event.register(Action4Key)
        event.register(ToggleLaserKey)
        event.register(ToggleFlashlightKey)
    }

    fun matches(key: KeyMapping, event: InputEvent.Key): Boolean {
        return key.matches(KeyEvent(event.key, event.scanCode, event.modifiers))
    }

    fun rotate(yaw: Float, pitch: Float, relative: Boolean) {

    }


    @SubscribeEvent
    fun onKeyPress(event: InputEvent.Key) {
        if (isInGame()) {
            if (event.action == InputConstants.PRESS) {
                if (matches(SwitchAmmoKey, event)) {
                    val player = Minecraft.getInstance().player ?: return
                    val mainHand = player.mainHandItem
                    val gunItem = ModItems.MODERN_KINETIC_GUN
                    if (mainHand.item != gunItem) return
                    val gunId = gunItem.getGunId(mainHand)
                    TimelessAPI.getCommonGunIndex(gunId).ifPresent {
                        val extraList = IAccessorGunData.getExtraAmmoList(it.gunData, mainHand)
                        if (extraList != null) {
                            val ammoList = (listOf(IAccessorGunData.getCurrentBaseAmmo(it.gunData, mainHand)?.ammoId ?: it.gunData.ammoId)
                                    + extraList.filter { !it.isHide }.map { it.ammoId }).distinct()
                            if (ammoList.size > 1) {
                                Minecraft.getInstance().gui.setScreen(SelectAmmoScreen(ammoList))
                            }
                        }
                    }
                } else if (matches(SwitchUnderBarrelKey, event)) {
                    NetworkManager.sendToServer(C2SActionKey(C2SActionKey.Action.SWITCH_UNDERBARREL))

                } else if (matches(Action1Key, event)) {
                    NetworkManager.sendToServer(C2SActionKey(C2SActionKey.Action.ACTION_1))


                } else if (matches(Action2Key, event)) {
                    NetworkManager.sendToServer(C2SActionKey(C2SActionKey.Action.ACTION_2))
                } else if (matches(Action3Key, event)) {
                    NetworkManager.sendToServer(C2SActionKey(C2SActionKey.Action.ACTION_3))
                } else if (matches(Action4Key, event)) {
                    NetworkManager.sendToServer(C2SActionKey(C2SActionKey.Action.ACTION_4))
                } else if (matches(ToggleLaserKey, event)) {
                    NetworkManager.sendToServer(C2SActionKey(C2SActionKey.Action.LASER))
                } else if (matches(ToggleFlashlightKey, event)) {
                    NetworkManager.sendToServer(C2SActionKey(C2SActionKey.Action.FLASHLIGHT))
                }
                return
            }
        }
        if (event.action == InputConstants.RELEASE) {
            if (matches(SwitchAmmoKey, event)) {
                val currentScreen = Minecraft.getInstance().gui.screen()
                if (currentScreen is SelectAmmoScreen) {
                    currentScreen.onClose()
                }
            }
        }
    }

    @SubscribeEvent
    fun onMouseScroll(event: InputEvent.MouseScrollingEvent) {
        val mc = Minecraft.getInstance() ?: return
        val player = mc.player ?: return
        if (!IClientPlayerGunOperator.fromLocalPlayer(player).isAim) return

        val mainHand = player.mainHandItem
        val iGun = IGun.getIGunOrNull(mainHand) ?: return

        val gunExtra = IAccessorGunData.getExtraHolder(mainHand) ?: return

        if (gunExtra.disableScrollOnAim) {
            NetworkManager.sendToServer(C2SMouseScroll(event.scrollDelta.toInt()).create())
            event.isCanceled = true
        }
    }

    fun isInGame(): Boolean {
        val mc = Minecraft.getInstance()

        if (mc.gui.overlay() != null) {
            return false
        }

        if (mc.gui.screen() != null) {
            return false
        }

        if (!mc.mouseHandler.isMouseGrabbed) {
            return false
        }

        return mc.isWindowActive
    }

    private var synchronizedActionLocks: Set<S2CActionLockState.Action> = emptySet()
    private var actionLockRevision = -1L

    var walkCancelTicks = 0
        get() {
            if (S2CActionLockState.Action.Walk in synchronizedActionLocks || field <= 0 && (hookStatus.moveLock || CameraManager.moveLock)) {
                return 1
            }
            return field
        }

    var jumpCancelTicks = 0
        get() {
            if (S2CActionLockState.Action.Jump in synchronizedActionLocks || field <= 0 && (hookStatus.jumpLock || CameraManager.moveLock)) {
                return 1
            }
            return field
        }

    var aimCancelTicks = 0
        get() = if (S2CActionLockState.Action.Aim in synchronizedActionLocks) 1 else field

    var fireCancelTicks = 0
        get() = if (S2CActionLockState.Action.Fire in synchronizedActionLocks) 1 else field

    var missileFireCancelTicks = 0
        get() = if (S2CActionLockState.Action.MissileFire in synchronizedActionLocks) 1 else field

    var reloadCancelTicks = 0
        get() {
            if (S2CActionLockState.Action.Reload in synchronizedActionLocks || field <= 0 && hookStatus.reloadLock) {
                return 1
            }
            return field
        }

    var sprintCancelTicks = 0
        get() {
            if (S2CActionLockState.Action.Sprint in synchronizedActionLocks || field <= 0 && hookStatus.runLock) {
                return 1
            }
            return field
        }

    var rotateCancelTicks = 0
        get() {
            if (S2CActionLockState.Action.Rotate in synchronizedActionLocks || field <= 0 && CameraManager.rotateLock) {
                return 1
            }
            return field
        }


    var inventoryCancelTicks = 0
        get() {
            if (S2CActionLockState.Action.Inventory in synchronizedActionLocks || field <= 0 && hookStatus.inventoryLock) {
                return 1
            }
            return field
        }

    var inspectCancelTicks = 0
        get() {
            if (S2CActionLockState.Action.Inspect in synchronizedActionLocks || field <= 0 && hookStatus.inspectLock) {
                return 1
            }
            return field
        }


    var dropCancelTicks = 0
        get() = if (S2CActionLockState.Action.Drop in synchronizedActionLocks) 1 else field

    fun cancelWalk(duration: Int) {
        walkCancelTicks = duration

    }

    fun cancelJump(duration: Int) {
        jumpCancelTicks = duration
    }

    fun cancelAim(duration: Int) {
        aimCancelTicks = duration
    }


    fun cancelFire(duration: Int) {
        fireCancelTicks = duration
    }

    fun cancelReload(duration: Int) {
        reloadCancelTicks = duration
    }

    fun cancelSprint(duration: Int) {
        sprintCancelTicks = duration
    }

    fun cancelMissileFire(duration: Int) {
        missileFireCancelTicks = duration
    }

    fun cancelRotate(duration: Int) {
        rotateCancelTicks = duration
    }

    fun cancelInventory(duration: Int) {
        inventoryCancelTicks = duration
    }

    fun cancelInspect(duration: Int) {
        inspectCancelTicks = duration
    }

    fun applyActionLockState(packet: S2CActionLockState) {
        if (packet.revision <= actionLockRevision) return
        val aimWasLocked = S2CActionLockState.Action.Aim in synchronizedActionLocks || aimCancelTicks > 0
        val reloadWasLocked = S2CActionLockState.Action.Reload in synchronizedActionLocks || reloadCancelTicks > 0
        actionLockRevision = packet.revision
        synchronizedActionLocks = packet.actions
        walkCancelTicks = 0
        jumpCancelTicks = 0
        aimCancelTicks = 0
        fireCancelTicks = 0
        missileFireCancelTicks = 0
        reloadCancelTicks = 0
        sprintCancelTicks = 0
        rotateCancelTicks = 0
        inventoryCancelTicks = 0
        inspectCancelTicks = 0
        dropCancelTicks = 0
        val player = Minecraft.getInstance().player ?: return
        if (!aimWasLocked && S2CActionLockState.Action.Aim in synchronizedActionLocks) {
            IClientPlayerGunOperator.fromLocalPlayer(player).aim(false)
        }
        if (!reloadWasLocked && S2CActionLockState.Action.Reload in synchronizedActionLocks) {
            try {
                player.javaClass.getDeclaredField("tac\$reload").let {
                    it.isAccessible = true
                    (it.get(player) as LocalPlayerReload).cancelReload()
                }
            } catch (e: Exception) {
                LOGGER.error("Failed to access TacZ field 'tac\$reload' for action lock", e)
            }
        }
    }

    var hookStatus = HookData()

    fun updateHookStatus() {
        val finalData = HookData()
        HookManager.predicateHookData { list ->
            list.forEach { (source, data) ->
                if (data.runLock) finalData.runLock = true
                if (data.jumpLock) finalData.jumpLock = true
                if (data.reloadLock) finalData.reloadLock = true
                if (data.inspectLock) finalData.inspectLock = true
                if (data.moveLock) finalData.moveLock = true
                if (source == HookManager.Source.FROM && data.inventoryLock) finalData.inventoryLock = true
            }
        }
        hookStatus = finalData
    }

    fun onPostInputTick() {
        val mc = Minecraft.getInstance()
        val player = mc.player ?: return
        if (walkCancelTicks > 0) {
            player.input.keyPresses = Input.EMPTY
        }

        if (jumpCancelTicks > 0) {
            val keys = player.input.keyPresses
            player.input.keyPresses = Input(
                keys.forward(),
                keys.backward(),
                keys.left(),
                keys.right(),
                false,
                keys.shift(),
                keys.sprint()
            )
        }

        if (sprintCancelTicks > 0) {
            mc.options.keySprint.setDown(false)
            player.isSprinting = false
        }
    }

    @SubscribeEvent
    fun onPreClientTick(event: TickEvent.ClientTickEvent) {
        if (event.phase != TickEvent.Phase.START) return
        updateHookStatus()
    }

    @SubscribeEvent
    fun onClientTick(event: TickEvent.ClientTickEvent) {

        if (event.phase != TickEvent.Phase.END) return

        if (walkCancelTicks > 0) {
            walkCancelTicks--
        }

        if (jumpCancelTicks > 0) {
            jumpCancelTicks--
        }

        if (aimCancelTicks > 0)
            aimCancelTicks--

        if (fireCancelTicks > 0)
            fireCancelTicks--

        if (missileFireCancelTicks > 0)
            missileFireCancelTicks--

        if (reloadCancelTicks > 0)
            reloadCancelTicks--

        if (sprintCancelTicks > 0) {
            sprintCancelTicks--
        }

        if (rotateCancelTicks > 0) {
            rotateCancelTicks--
        }

        if (inventoryCancelTicks > 0) {
            inventoryCancelTicks--
        }
        if (inspectCancelTicks > 0) {
            inspectCancelTicks--
        }
        if (dropCancelTicks > 0) {
            dropCancelTicks--
        }
    }

    private var lastShootKeyDown = false

    private var lastJumpKeyDown = false

    @SubscribeEvent
    fun onClientPostTick(event: TickEvent.ClientTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        if (!isInGame()) return


        val isShootKeyDown = ShootKey.SHOOT_KEY.isDown
        if (isShootKeyDown != lastShootKeyDown) {
            val sent = if (isShootKeyDown) {
                NetworkManager.sendToServer(C2SActionKey(C2SActionKey.Action.SHOOT_DOWN))
            } else {
                NetworkManager.sendToServer(C2SActionKey(C2SActionKey.Action.SHOOT_RELEASE))
            }
            if (sent) {
                lastShootKeyDown = isShootKeyDown
            }
        }

        val mc = Minecraft.getInstance()
        val player = mc.player ?: return
        val isJumpKeyDown = player.input.keyPresses.jump()
        if (isJumpKeyDown != lastJumpKeyDown) {
            if (isJumpKeyDown) {
                HookManager.tryRelease()
            }
            lastJumpKeyDown = isJumpKeyDown
        }
    }


    @SubscribeEvent
    fun onClientLoggedOut(event: ClientPlayerNetworkEvent.LoggingOut) {
        walkCancelTicks = 0
        jumpCancelTicks = 0
        aimCancelTicks = 0
        fireCancelTicks = 0
        missileFireCancelTicks = 0
        reloadCancelTicks = 0
        sprintCancelTicks = 0
        rotateCancelTicks = 0
        inventoryCancelTicks = 0
        inspectCancelTicks = 0
        dropCancelTicks = 0
        synchronizedActionLocks = emptySet()
        actionLockRevision = -1L
        lastShootKeyDown = false
        lastJumpKeyDown = false
    }

    fun onHandleKeybinds() {
        val options = Minecraft.getInstance().options
        if (RemoteCameraSession.isActive) {
            (options.keyTogglePerspective as IAccessorKeyMapping).invokeRelease()
        }
        if (inventoryCancelTicks > 0) {
            (options.keyPickItem as IAccessorKeyMapping).invokeRelease()
            (options.keySwapOffhand as IAccessorKeyMapping).invokeRelease()
            options.keyHotbarSlots.forEach { (it as IAccessorKeyMapping).invokeRelease() }
        }
        if (dropCancelTicks > 0) {
            (options.keyDrop as IAccessorKeyMapping).invokeRelease()
        }
    }
}