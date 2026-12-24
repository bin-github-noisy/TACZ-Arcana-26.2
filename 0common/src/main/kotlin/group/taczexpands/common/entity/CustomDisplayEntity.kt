package group.taczexpands.common.entity

import group.taczexpands.common.TACZExpandsCommon
import net.minecraft.core.Holder
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.TagParser
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.*
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import net.minecraft.world.phys.Vec3


class CustomDisplayEntity(type: EntityType<CustomDisplayEntity>, level: Level) : LivingEntity(type, level) {
    companion object {
        val RENDER_DATA_ACCESSOR = SynchedEntityData.defineId(
            CustomDisplayEntity::class.java,
            EntityDataSerializers.STRING
        )

        var clientTickDelegate: ((CustomDisplayEntity) -> Unit)? = null
        var serverTickDelegate: ((CustomDisplayEntity) -> Unit)? = null

        var clientRemoveDelegate: ((CustomDisplayEntity) -> Unit)? = null
        var serverRemoveDelegate: ((CustomDisplayEntity) -> Unit)? = null

        var clientDeathDelegate: ((CustomDisplayEntity) -> Unit)? = null
        var serverDeathDelegate: ((CustomDisplayEntity) -> Unit)? = null

        var serverBroadcastToPlayerDelegates: ((CustomDisplayEntity, Player) -> Boolean?)? = null
    }

    init {
        noPhysics = true
        isNoGravity = true
        isPermanentlyInvulnerable = true
    }

    var immuneTable: List<String>? = null

    var immuneExceptPlayer = false

    constructor(
        level: Level,
        position: Vec3,
        yaw: Float,
        pitch: Float,
        modelID: String,
        textureID: String,
        animationID: String,
        animationName: String,
        animationDelay: Int,
        deathAnimationName: String?,
        immuneTable: List<String>?,
        immuneExceptPlayer: Boolean
    ) : this(TACZExpandsCommon.ENTITYTYPE_CUSTOM_DISPLAY.get(), level) {
        setPos(position)
        setRot(yaw, pitch)

        this.immuneTable = immuneTable
        this.immuneExceptPlayer = immuneExceptPlayer


        renderData = CompoundTag().apply {
            putString("modelID", modelID)
            putString("textureID", textureID)
            putString("animationID", animationID)
            putString("animationName", animationName)
            putInt("animationDelay", animationDelay)

            if (deathAnimationName != null) {
                putString("deathAnimationName", deathAnimationName)
            }
        }

        refreshDimensions()
    }


    override fun tick() {
        super.tick()

        if (this.level().isClientSide) {
            clientTickDelegate?.invoke(this)
        } else {
            serverTickDelegate?.invoke(this) ?: this.discard()
        }

    }

    override fun getDefaultDimensions(pPose: Pose): EntityDimensions {
        val data = renderData
        if (data.contains("dimensionWidth") && data.contains("dimensionHeight")) {
            return EntityDimensions.scalable(data.getFloatOr("dimensionWidth", 0f), data.getFloatOr("dimensionHeight", 0f))
        }

        return super.getDefaultDimensions(pPose)
    }

    override fun isPickable(): Boolean {
        return renderData.contains("maxHealth")
    }

    override fun isInvulnerableTo(level: ServerLevel, pSource: DamageSource): Boolean {
        if (isInvulnerable) return true
        return super.isInvulnerableTo(level, pSource)
    }

    override fun hurtServer(level: ServerLevel, pSource: DamageSource, pAmount: Float): Boolean {
        if (immuneExceptPlayer && pSource.directEntity !is Player && pSource.entity !is Player) {
            return false
        }

        if (immuneTable == null) {
            return super.hurtServer(level, pSource, pAmount)
        }

        val typeHolder = pSource.typeHolder()
        if (typeHolder !is Holder.Reference<DamageType>) {
            return super.hurtServer(level, pSource, pAmount)
        }

        if (!immuneTable!!.contains(typeHolder.key().registry().toString())) {
            return super.hurtServer(level, pSource, pAmount)
        }

        return false
    }

    override fun broadcastToPlayer(pPlayer: ServerPlayer): Boolean {
        if (this.level().isClientSide) {
            return super.broadcastToPlayer(pPlayer)
        }

        return serverBroadcastToPlayerDelegates?.invoke(this, pPlayer) ?: super.broadcastToPlayer(pPlayer)
    }

    override fun handleEntityEvent(pId: Byte) {
        if (pId == 3.toByte()) {
            this.setRemoved(RemovalReason.KILLED)
            return
        }

        super.handleEntityEvent(pId)
    }


    override fun defineSynchedData(entityData: SynchedEntityData.Builder) {
        super.defineSynchedData(entityData)
        entityData.define(RENDER_DATA_ACCESSOR, CompoundTag().toString())
    }

    var renderData: CompoundTag
        get() {
            return TagParser.parseCompoundFully(this.entityData.get(RENDER_DATA_ACCESSOR))
        }
        set(value) {
            this.entityData.set(RENDER_DATA_ACCESSOR, value.toString(), true)
        }

    override fun onSyncedDataUpdated(pKey: EntityDataAccessor<*>) {
        super.onSyncedDataUpdated(pKey)

        if (RENDER_DATA_ACCESSOR == pKey) {
            refreshDimensions()
        }
    }

    override fun readAdditionalSaveData(input: ValueInput) {
        input.read("data", CompoundTag.CODEC).ifPresent { renderData = it }
    }

    override fun addAdditionalSaveData(output: ValueOutput) {
        output.store("data", CompoundTag.CODEC, renderData)
    }

    override fun remove(reason: Entity.RemovalReason) {
        if (!this.isRemoved) {
            if (this.level().isClientSide) {
                clientRemoveDelegate?.invoke(this)
            } else {
                serverRemoveDelegate?.invoke(this)
            }
        }
        super.remove(reason)
    }

    override fun tickDeath() {
        super.tickDeath()

        if (this.level().isClientSide) {
            clientDeathDelegate?.invoke(this)
        } else {
            serverDeathDelegate?.invoke(this)
        }
    }

    override fun getItemBySlot(pSlot: EquipmentSlot): ItemStack {
        return ItemStack.EMPTY
    }

    override fun setItemSlot(pSlot: EquipmentSlot, pStack: ItemStack) {
    }

    override fun getMainArm(): HumanoidArm {
        return HumanoidArm.RIGHT
    }

    override fun isPushable(): Boolean {
        return false
    }

    override fun canBeCollidedWith(entity: Entity?): Boolean {
        return false
    }

    override fun save(pCompound: ValueOutput): Boolean {
        return false
    }

    override fun saveAsPassenger(pCompound: ValueOutput): Boolean {
        return false
    }

    override fun displayFireAnimation(): Boolean {
        return false
    }
}