package group.taczexpands.client.render.paint;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import group.taczexpands.client.paint.PaintPbr;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.AbstractTexture;

/** The actual GPU texture owner tracked by the optional renderer's texture registry. */
public final class PaintResidentTexture extends DynamicTexture {
    private final PaintPbr.Sources pbr;
    private Uploaded normal, specular;
    private Runnable pbrRequest;

    PaintResidentTexture(PaintTexture.Prepared pixels, Runnable pbrRequest) {
        super(() -> "arcana paint resident", pixels.color());
        this.pbr = pixels.pbr();
        this.pbrRequest = pbrRequest;
        // DynamicTexture has uploaded the image; only the GPU texture is needed afterward.
        setPixels(null);
        boolean complete = false;
        try {
            if (pixels.normal() != null) normal = new Uploaded(pixels.normal());
            if (pixels.specular() != null) specular = new Uploaded(pixels.specular());
            complete = true;
        } finally {
            if (!complete) close();
        }
    }

    public void requestPbr() {
        if (pbrRequest != null) {
            pbrRequest.run();
            pbrRequest = null;
        }
    }

    public PaintPbr.Sources pbr() {
        return pbr;
    }

    public AbstractTexture normal() { return normal; }
    public AbstractTexture specular() { return specular; }

    public void setFilter(boolean blur, boolean mipmap) {
        applyFilter(blur, mipmap);
        if (normal != null) normal.applyFilter(blur, mipmap);
        if (specular != null) specular.applyFilter(blur, mipmap);
    }

    private void applyFilter(boolean blur, boolean mipmap) {
        FilterMode filter = blur ? FilterMode.LINEAR : FilterMode.NEAREST;
        this.sampler = RenderSystem.getSamplerCache().getSampler(AddressMode.CLAMP_TO_EDGE,
                AddressMode.CLAMP_TO_EDGE, filter, filter, mipmap);
    }

    @Override public void close() {
        if (getPixels() == null) releaseTextures();
        else super.close();
        if (normal != null) normal.close();
        if (specular != null) specular.close();
    }

    /** Generated maps share the resident's lifetime and release their upload buffers immediately. */
    private static final class Uploaded extends DynamicTexture {
        Uploaded(NativeImage image) {
            super(() -> "arcana paint map", image);
            setPixels(null);
        }
        void applyFilter(boolean blur, boolean mipmap) {
            FilterMode filter = blur ? FilterMode.LINEAR : FilterMode.NEAREST;
            this.sampler = RenderSystem.getSamplerCache().getSampler(AddressMode.CLAMP_TO_EDGE,
                    AddressMode.CLAMP_TO_EDGE, filter, filter, mipmap);
        }
        @Override public void close() {
            if (getPixels() == null) releaseTextures();
            else super.close();
        }
    }
}