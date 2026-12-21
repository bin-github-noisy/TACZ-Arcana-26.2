package group.taczexpands.server.mixin.accessor;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = ChunkMap.class)
public interface IAccessorChunkMap {
    @Accessor
    Int2ObjectMap<Object> getEntityMap();

    @Invoker("updateChunkTracking")
    void invokeUpdateChunkTracking(ServerPlayer player);

    @Invoker("getPlayerViewDistance")
    int invokeGetPlayerViewDistance(ServerPlayer player);
}