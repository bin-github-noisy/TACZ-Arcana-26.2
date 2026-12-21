package group.taczexpands.client.render.surface;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Emissive physical faces must occlude opaque geometry submitted later by the host model. */
public final class SurfaceMaterial {
    private SurfaceMaterial() {}

    public static RenderType create(Identifier texture) {
        return RenderTypes.entityTranslucentEmissive(texture);
    }
}