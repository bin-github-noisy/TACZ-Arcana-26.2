package group.taczexpands.server.compat.tacztweaks

import com.tacz.guns.entity.EntityKineticBullet
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3

object TACZTweaksCompat {
    fun initBulletRayTracer(level: Level, context: ClipContext) {
    }

    fun updatePosition(entity: EntityKineticBullet, position: Vec3) {
    }

    fun handleHitBlock(entity: EntityKineticBullet, blockHitResult: BlockHitResult?, blockState: BlockState?): BlockHitResult? {
        return blockHitResult
    }

    fun handleHitEntity(entity: EntityKineticBullet, result: EntityKineticBullet.EntityResult, pierce: Boolean, isDead: Boolean) {
    }
}