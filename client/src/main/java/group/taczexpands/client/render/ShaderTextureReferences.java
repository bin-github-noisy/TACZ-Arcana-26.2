package group.taczexpands.client.render;

/** Kept for source compatibility; the modern pipeline rebinds textures per render pass. */
public final class ShaderTextureReferences {
    private ShaderTextureReferences() {}

    /** Called on the render thread before releasing a texture owner. */
    public static void clear(int textureId) {
    }
}