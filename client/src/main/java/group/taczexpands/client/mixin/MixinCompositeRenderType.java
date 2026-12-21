package group.taczexpands.client.mixin;

import group.taczexpands.client.accessor.IAccessorCompositeState;
import group.taczexpands.client.accessor.IAccessorRenderType;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(RenderType.class)
public class MixinCompositeRenderType implements IAccessorRenderType {

    @Shadow @Final private RenderSetup state;

    @Override
    public Identifier taczexpands$getTexture() {
        return ((IAccessorCompositeState) (Object) this.state).taczexpands$getTexture();
    }
}