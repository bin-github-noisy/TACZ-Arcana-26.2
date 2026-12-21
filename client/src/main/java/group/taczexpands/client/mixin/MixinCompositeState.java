package group.taczexpands.client.mixin;

import group.taczexpands.client.accessor.IAccessorCompositeState;
import group.taczexpands.client.accessor.IAccessorTextureStateShard;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Map;

@Mixin(RenderSetup.class)
public class MixinCompositeState implements IAccessorCompositeState {

    @Shadow @Final private Map<String, ?> textures;

    @Override
    public Identifier taczexpands$getTexture() {
        if (this.textures == null) {
            return null;
        }
        for (Object binding : this.textures.values()) {
            Identifier location = ((IAccessorTextureStateShard) binding).taczexpands$getTexture();
            if (location != null) {
                return location;
            }
        }
        return null;
    }
}