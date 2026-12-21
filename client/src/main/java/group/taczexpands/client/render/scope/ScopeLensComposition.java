package group.taczexpands.client.render.scope;

import com.mojang.blaze3d.vertex.VertexConsumer;
import group.taczexpands.client.compat.MultiBufferSource;
import group.taczexpands.client.TACZExpandsClient;

/** Tracks whether the upstream scope compositor is currently running. */
public final class ScopeLensComposition {
    private static boolean composing;

    private ScopeLensComposition() {}

    public static boolean isComposing() {
        return composing;
    }

    public static VertexConsumer trackingConsumer(VertexConsumer original, MultiBufferSource buffers) {
        return original;
    }

    public static boolean preserveThermalMask() {
        return !TACZExpandsClient.Companion.getPatchMainTargetDraw()
                && ScopeVisibility.gate(TACZExpandsClient.Companion.isAdvancedRendering());
    }

    public static boolean usesArcanaVision() {
        return ScopeVisibility.gate(TACZExpandsClient.Companion.isAdvancedRendering())
                && (TACZExpandsClient.Companion.shouldUseThermalImaging(true)
                        || TACZExpandsClient.Companion.shouldUseNightVision(true));
    }

    public static void finish() {
        composing = true;
        composing = false;
    }
}