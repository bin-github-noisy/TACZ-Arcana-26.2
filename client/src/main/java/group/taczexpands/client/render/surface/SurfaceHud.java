package group.taczexpands.client.render.surface;

import group.taczexpands.client.gui.CustomHUDOverlay;
import group.taczexpands.common.network.v2.s2c.S2CAddHUD;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.state.WindowRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;

/** Selects a feed's elements and canvas; drawing stays in the normal Arcana HUD renderer. */
public final class SurfaceHud {
    private static boolean drawing;
    private static GuiRenderState renderState;
    private static GuiRenderer renderer;

    private SurfaceHud() {}

    public static boolean isDrawing() {
        return drawing;
    }

    static List<S2CAddHUD> compile(SurfaceDefinition.Hud definition) {
        List<S2CAddHUD> elements = new ArrayList<>();
        int index = 0;
        for (var element : definition.elements()) {
            elements.add(
                    new S2CAddHUD(
                            "surface_static_" + index++,
                            S2CAddHUD.RenderSpace.SCREEN,
                            S2CAddHUD.Alignment.LEFT,
                            element.x(),
                            element.y(),
                            0,
                            element.scale(),
                            element.text(),
                            element.image(),
                            element.width(),
                            element.height(),
                            S2CAddHUD.Anchor.valueOf(SurfaceConfig.anchor(element.anchor())),
                            S2CAddHUD.Anchor.valueOf(SurfaceConfig.anchor(element.pivot()))));
        }
        return List.copyOf(elements);
    }

    static void render(SurfaceFeed feed, Set<String> feedIds) {
        var minecraft = Minecraft.getInstance();
        var canvas = feed.definition().hud();
        var elements = new ArrayList<>(feed.staticHud());
        elements.addAll(CustomHUDOverlay.INSTANCE.forFeed(feed.id()));
        if (renderState == null) renderState = new GuiRenderState();
        if (renderer == null) {
            renderer =
                    new GuiRenderer(
                            renderState, minecraft.gameRenderer.featureRenderDispatcher(), List.of());
        }
        var extractor = new GuiGraphicsExtractor(minecraft, renderState, 0, 0);
        var fit =
                CanvasFit.of(
                        canvas.fit(), canvas.width(), canvas.height(), feed.definition().width(), feed.definition().height());
        extractor.pose().translate(fit.x(), fit.y());
        extractor.pose().scale(fit.sx(), fit.sy());
        var window = minecraft.gameRenderer.gameRenderState().windowRenderState;
        int width = window.width, height = window.height, scale = window.guiScale;
        window.width = feed.definition().width();
        window.height = feed.definition().height();
        window.guiScale = 1;
        drawing = true;
        SurfaceRenderer.setHudTargetOverride(feed.target());
        try {
            CustomHUDOverlay.INSTANCE.renderElements(
                    elements, extractor, canvas.width(), canvas.height());
            renderer.render();
            renderer.endFrame();
        } finally {
            SurfaceRenderer.setHudTargetOverride(null);
            drawing = false;
            window.width = width;
            window.height = height;
            window.guiScale = scale;
        }
    }

}