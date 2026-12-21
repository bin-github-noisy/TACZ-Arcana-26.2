package group.taczexpands.client.mixin;

import group.taczexpands.client.accessor.IAccessorTextureStateShard;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(targets = "net.minecraft.client.renderer.rendertype.RenderSetup$TextureBinding")
public class MixinTextureStateShard implements IAccessorTextureStateShard {
    @Shadow @Final private Identifier location;

    @Override
    public Identifier taczexpands$getTexture() {
        return this.location;
    }
}