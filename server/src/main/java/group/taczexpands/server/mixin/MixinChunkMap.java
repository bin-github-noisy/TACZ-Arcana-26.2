package group.taczexpands.server.mixin;

import group.taczexpands.server.bullet.MissileManager;
import group.taczexpands.server.mixin.accessor.IAccessorChunkMap;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ChunkMap.class)
public class MixinChunkMap {
    @Redirect(method = "updateChunkTracking(Lnet/minecraft/server/level/ServerPlayer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;chunkPosition()Lnet/minecraft/world/level/ChunkPos;"))
    private ChunkPos taczexpands$cameraChunkCenter(ServerPlayer player) {
        ChunkPos center = MissileManager.INSTANCE.getCameraChunkCenter(player);
        return center != null ? center : player.chunkPosition();
    }

    @Redirect(method = "updateChunkTracking(Lnet/minecraft/server/level/ServerPlayer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ChunkMap;getPlayerViewDistance(Lnet/minecraft/server/level/ServerPlayer;)I"))
    private int taczexpands$cameraViewDistance(ChunkMap chunkMap, ServerPlayer player) {
        int base = ((IAccessorChunkMap) chunkMap).invokeGetPlayerViewDistance(player);
        if (MissileManager.INSTANCE.getCameraChunkCenter(player) != null) {
            return Math.max(base, MissileManager.DRONE_VIEW_DISTANCE);
        }
        return base;
    }
}