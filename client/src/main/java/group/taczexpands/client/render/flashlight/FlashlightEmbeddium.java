package group.taczexpands.client.render.flashlight;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Sodium/Embeddium is not a compile dependency on Fabric, so the accelerated chunk access
 * reports failure and lets the caller fall back to the vanilla render lists.
 */
public final class FlashlightEmbeddium {
    private FlashlightEmbeddium() {}

    public static boolean drawLayer(RenderType layer, PoseStack pose, Vec3 camera) {
        return false;
    }

    public static boolean forEachVisible(Consumer<BlockEntity> draw) {
        return false;
    }
}