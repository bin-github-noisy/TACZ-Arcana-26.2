package group.taczexpands.client.render.flashlight;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import group.taczexpands.client.mixin.accessor.IAccessorGuiGraphicsExtractor;
import group.taczexpands.common.TACZExpandsCommon;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** Local lens glare through the Fabric HUD element registry, after world composition. */
public final class FlashlightGlareOverlay {
    private record Flare(float x, float y, float radius, float alpha) {}

    private record GlareVertex(float x, float y, int color) {}

    private record GlareRenderState(RenderPipeline pipeline, TextureSetup textureSetup, Matrix3x2fc pose,
            List<GlareVertex> vertices, ScreenRectangle bounds) implements GuiElementRenderState {
        @Override
        public void buildVertices(VertexConsumer consumer) {
            for (GlareVertex v : vertices) {
                consumer.addVertexWith2DPose(pose, v.x(), v.y()).setColor(v.color());
            }
        }

        @Override
        public ScreenRectangle scissorArea() {
            return null;
        }
    }

    private static final List<Flare> QUEUE = new ArrayList<>(8);
    private static final float[] RADII = {0, .16f, .30f, .48f, .72f, 1};
    private static final float[] OPACITY = {1, 1, .91f, .46f, .12f, 0};
    private static final float[] COS = new float[33], SIN = new float[33];
    private static final float[] EDGE = new float[33];

    static {
        for (int i = 0; i <= 32; i++) {
            double a = i * Math.PI / 16;
            COS[i] = (float) Math.cos(a);
            SIN[i] = (float) Math.sin(a);
            EDGE[i] = (float) (1 + .10 * Math.sin(3 * a + .4) + .055 * Math.cos(5 * a - .8));
        }
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.MISC_OVERLAYS,
                Identifier.fromNamespaceAndPath(TACZExpandsCommon.MODID, "flashlight_glare"),
                FlashlightGlareOverlay::hud);
    }

    public static void submit(Vector3f center, Matrix4f projection, float radius, float alpha) {
        if (QUEUE.size() >= 8) return;
        Vector4f p = projection.transform(new Vector4f(center, 1));
        if (!Float.isFinite(p.w) || p.w <= 0) return;
        float x = p.x / p.w, y = p.y / p.w, r = radius * Math.abs(projection.m11()) / p.w;
        if (!Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(r) || r <= 0) return;
        QUEUE.add(new Flare(x, y, r, Math.min(1, alpha)));
    }

    private static void hud(GuiGraphicsExtractor gui, DeltaTracker deltaTracker) {
        if (QUEUE.isEmpty()) return;
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.gui.screen() != null) return;
            int width = gui.guiWidth(), height = gui.guiHeight();
            Matrix3x2f pose = new Matrix3x2f(gui.pose());
            List<GlareVertex> vertices = new ArrayList<>(QUEUE.size() * 3 * 5 * 32 * 4);
            for (Flare f : QUEUE) {
                float x = (f.x + 1) * width * .5f, y = (1 - f.y) * height * .5f;
                float r = Math.min(height * .7f, f.radius * height * .5f);
                // Broad veiling bloom, a soft horizontal lens smear, then the overexposed core.
                // Stable low-frequency contours give the glare a softly irregular outline.
                lobe(vertices, x - r * .035f, y + r * .025f, r * 1.22f, r * .88f, f.alpha * .32f);
                lobe(vertices, x, y, r * 2.1f, r * .16f, f.alpha * .70f);
                lobe(vertices, x, y, r * .82f, r * .69f, f.alpha);
            }
            if (vertices.isEmpty()) return;
            GuiRenderState state = ((IAccessorGuiGraphicsExtractor) gui).taczexpands$getGuiRenderState();
            state.addGuiElement(new GlareRenderState(RenderPipelines.GUI, TextureSetup.noTexture(), pose, vertices,
                    boundsOf(vertices, pose)));
        } finally {
            QUEUE.clear();
        }
    }

    private static void lobe(List<GlareVertex> out, float x, float y, float rx, float ry, float alpha) {
        for (int ring = 0; ring < RADII.length - 1; ring++) {
            for (int i = 0; i < 32; i++) {
                out.add(point(x, y, rx, ry, ring, i, alpha));
                out.add(point(x, y, rx, ry, ring, i + 1, alpha));
                out.add(point(x, y, rx, ry, ring + 1, i + 1, alpha));
                out.add(point(x, y, rx, ry, ring + 1, i, alpha));
            }
        }
    }

    private static GlareVertex point(float x, float y, float rx, float ry, int ring, int i, float alpha) {
        float d = RADII[ring] * EDGE[i];
        return new GlareVertex(x + rx * d * COS[i], y + ry * d * SIN[i], color(alpha * OPACITY[ring]));
    }

    private static int color(float a) {
        int alpha = (int) (Math.max(0, Math.min(1, a)) * 255);
        return alpha << 24 | 0xFFFBF3;
    }

    private static ScreenRectangle boundsOf(List<GlareVertex> vertices, Matrix3x2fc pose) {
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (GlareVertex v : vertices) {
            minX = Math.min(minX, v.x());
            minY = Math.min(minY, v.y());
            maxX = Math.max(maxX, v.x());
            maxY = Math.max(maxY, v.y());
        }
        int x0 = (int) Math.floor(minX), y0 = (int) Math.floor(minY);
        int x1 = (int) Math.ceil(maxX), y1 = (int) Math.ceil(maxY);
        return new ScreenRectangle(x0, y0, Math.max(1, x1 - x0), Math.max(1, y1 - y0)).transformMaxBounds(pose);
    }
}