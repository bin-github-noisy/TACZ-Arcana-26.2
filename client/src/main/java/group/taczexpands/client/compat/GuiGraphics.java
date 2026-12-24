package group.taczexpands.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;

public class GuiGraphics {
    private final GuiGraphicsExtractor delegate;
    private final PoseStack pose = new PoseStack();

    public GuiGraphics(GuiGraphicsExtractor delegate) {
        this.delegate = delegate;
    }

    public GuiGraphicsExtractor extractor() {
        return this.delegate;
    }

    public int guiWidth() {
        return this.delegate.guiWidth();
    }

    public int guiHeight() {
        return this.delegate.guiHeight();
    }

    public PoseStack pose() {
        return this.pose;
    }

    public void setColor(float red, float green, float blue, float alpha) {
    }

    public void fill(int x0, int y0, int x1, int y1, int color) {
        this.withPose(() -> this.delegate.fill(x0, y0, x1, y1, toOpaqueArgb(color)));
    }

    public void fillArgb(int x0, int y0, int x1, int y1, int color) {
        this.withPose(() -> this.delegate.fill(x0, y0, x1, y1, color));
    }

    public void fillGradient(int x0, int y0, int x1, int y1, int color1, int color2) {
        this.withPose(() -> this.delegate.fillGradient(x0, y0, x1, y1, toOpaqueArgb(color1), toOpaqueArgb(color2)));
    }

    public void enableScissor(int x0, int y0, int x1, int y1) {
        this.withPose(() -> this.delegate.enableScissor(x0, y0, x1, y1));
    }

    public void disableScissor() {
        this.delegate.disableScissor();
    }

    public int drawString(Font font, String text, int x, int y, int color) {
        return this.drawString(font, text, x, y, color, true);
    }

    public int drawString(Font font, String text, int x, int y, int color, boolean dropShadow) {
        this.withPose(() -> this.delegate.text(font, text, x, y, toOpaqueArgb(color), dropShadow));
        return font.width(text);
    }

    public int drawString(Font font, String text, float x, float y, int color, boolean dropShadow) {
        return this.drawString(font, text, (int) x, (int) y, color, dropShadow);
    }

    public int drawString(Font font, Component text, int x, int y, int color) {
        return this.drawString(font, text, x, y, color, true);
    }

    public int drawString(Font font, Component text, int x, int y, int color, boolean dropShadow) {
        this.withPose(() -> this.delegate.text(font, text, x, y, toOpaqueArgb(color), dropShadow));
        return font.width(text);
    }

    public int drawString(Font font, FormattedCharSequence text, int x, int y, int color, boolean dropShadow) {
        this.withPose(() -> this.delegate.text(font, text, x, y, toOpaqueArgb(color), dropShadow));
        return font.width(text);
    }

    public void drawCenteredString(Font font, String text, int x, int y, int color) {
        this.withPose(() -> this.delegate.centeredText(font, Component.literal(text), x, y, toOpaqueArgb(color)));
    }

    public void drawCenteredString(Font font, Component text, int x, int y, int color) {
        this.withPose(() -> this.delegate.centeredText(font, text, x, y, toOpaqueArgb(color)));
    }

    public void blit(Identifier texture, int x, int y, int u, int v, int width, int height) {
        this.withPose(() -> this.delegate.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, (float) u, (float) v, width, height, 256, 256));
    }

    public void blit(Identifier texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        this.withPose(() -> this.delegate.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight));
    }

    public void blit(Identifier texture, int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight) {
        this.withPose(() -> this.delegate.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, (float) u, (float) v, width, height, textureWidth, textureHeight));
    }

    public void blit(Identifier texture, int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight, int color) {
        this.withPose(() -> this.delegate.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, (float) u, (float) v, width, height, width, height, textureWidth, textureHeight, color));
    }

    public void blit(Identifier texture, int x, int y, int width, int height, int u, int v, int uWidth, int vHeight, int textureWidth, int textureHeight) {
        this.withPose(() -> this.delegate.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, (float) u, (float) v, width, height, uWidth, vHeight, textureWidth, textureHeight));
    }

    public void renderItem(ItemStack stack, int x, int y) {
        this.withPose(() -> this.delegate.item(stack, x, y));
    }

    public void renderFakeItem(ItemStack stack, int x, int y) {
        this.withPose(() -> this.delegate.fakeItem(stack, x, y));
    }

    public void submitPictureInPictureRenderState(PictureInPictureRenderState renderState) {
        this.delegate.guiRenderState.addPicturesInPictureState(renderState);
    }

    public Matrix3x2f poseCopy() {
        return new Matrix3x2f(this.currentGuiPose());
    }

    public void renderItemDecorations(Font font, ItemStack stack, int x, int y) {
        this.withPose(() -> this.delegate.itemDecorations(font, stack, x, y));
    }

    public void renderTooltip(Font font, ItemStack stack, int x, int y) {
        this.withPose(() -> this.delegate.setTooltipForNextFrame(font, stack, x, y));
    }

    public void renderComponentTooltip(Font font, List<Component> lines, int x, int y) {
        this.withPose(() -> this.delegate.setComponentTooltipForNextFrame(font, lines, x, y));
    }

    public void renderTooltipInternal(Font font, List<ClientTooltipComponent> lines, int x, int y, Identifier style) {
        this.withPose(() -> this.delegate.tooltip(font, lines, x, y, DefaultTooltipPositioner.INSTANCE, style, false));
    }

    public Minecraft minecraft() {
        return Minecraft.getInstance();
    }

    private void withPose(Runnable drawCall) {
        this.delegate.pose().pushMatrix();
        this.delegate.pose().mul(this.currentGuiPose());
        try {
            drawCall.run();
        } finally {
            this.delegate.pose().popMatrix();
        }
    }

    private Matrix3x2f currentGuiPose() {
        Matrix4f matrix = this.pose.last().pose();
        return new Matrix3x2f(matrix.m00(), matrix.m01(), matrix.m10(), matrix.m11(), matrix.m30(), matrix.m31());
    }

    private static int toOpaqueArgb(int color) {
        return color | 0xFF000000;
    }
}