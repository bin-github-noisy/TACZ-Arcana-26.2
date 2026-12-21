package group.taczexpands.client.render.flashlight;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.pipeline.TextureTarget;

/** A framebuffer whose depth is sampled directly by the flashlight composition. */
public class FlashlightDepthTarget extends TextureTarget {
    public static final int SHADOW_SIZE = 1024;

    public FlashlightDepthTarget(int width, int height) {
        super("Flashlight Depth", width, height, true, GpuFormat.RGBA8_UNORM);
    }

    public static TextureTarget backup(int width, int height) {
        return new TextureTarget("Flashlight Depth Backup", width, height, true, GpuFormat.RGBA8_UNORM);
    }
}