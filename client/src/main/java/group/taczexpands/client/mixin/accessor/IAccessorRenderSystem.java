package group.taczexpands.client.mixin.accessor;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = RenderSystem.class, remap = false)
public interface IAccessorRenderSystem {
    @Accessor("shaderLightDirections")
    static GpuBufferSlice getShaderLightDirections() {
        return null;
    }
}