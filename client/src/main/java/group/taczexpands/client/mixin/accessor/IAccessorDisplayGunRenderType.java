package group.taczexpands.client.mixin.accessor;

import com.tacz.guns.client.renderer.block.DisplayGunRenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.Map;

@Mixin(value = DisplayGunRenderType.class, remap = false)
public interface IAccessorDisplayGunRenderType {
    @Accessor("CACHE") static Map<Identifier, RenderType> taczexpands$getCache() { throw new AssertionError(); }
}
