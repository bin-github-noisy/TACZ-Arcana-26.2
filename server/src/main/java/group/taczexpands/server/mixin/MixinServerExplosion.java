package group.taczexpands.server.mixin;

import cn.sh1rocu.tacz.api.LogicalSide;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ServerExplosion;
import group.taczexpands.server.entity.BulletExtraData;
import group.taczexpands.server.event.BulletExplosionHurtEvent;
import group.taczexpands.server.event.BulletExplosionKillEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ServerExplosion.class, priority = 500)
public abstract class MixinServerExplosion {
    @Shadow
    public abstract Entity getDirectSourceEntity();

    @Redirect(method = "hurtEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    public boolean onHurtEntity(Entity instance, ServerLevel level, DamageSource damageSource, float v) {
        var isBulletExplosion = false;
        EntityHurtByGunEvent.Pre innerEvent = null;
        if (this.getDirectSourceEntity() instanceof EntityKineticBullet bullet) {
            isBulletExplosion = true;
            var extraData = BulletExtraData.Companion.get(bullet);
            LivingEntity owner = null;
            if (bullet.getOwner() instanceof LivingEntity livingEntity) {
                owner = livingEntity;
            }
            innerEvent = new EntityHurtByGunEvent.Pre(bullet, instance, owner, bullet.getGunId(), bullet.getGunDisplayId(), v, null, false, 1.0f, LogicalSide.SERVER);
            var eventResult = MinecraftForge.EVENT_BUS.post(new BulletExplosionHurtEvent(innerEvent));
            if (eventResult) {
                return false;
            }
            extraData.addHitEntity(innerEvent, true);
            v = innerEvent.getBaseAmount();
        }
        boolean aliveBefore = instance.isAlive();
        boolean result = instance.hurtServer(level, damageSource, v);
        boolean hurtResult = aliveBefore && !instance.isAlive();

        if (isBulletExplosion && hurtResult) {
            MinecraftForge.EVENT_BUS.post(new BulletExplosionKillEvent(innerEvent));
        }
        return result;
    }
}