package group.taczexpands.client.render.surface;

import group.taczexpands.client.render.FlashlightComposition;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import group.taczexpands.client.compat.RendererCapabilities;
import group.taczexpands.client.compat.RendererPresence;
import group.taczexpands.client.compat.iris.IrisCompat;
import group.taczexpands.client.compat.iris.IrisSurfacePbr;
import group.taczexpands.common.network.v2.s2c.S2CAddHUD;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import org.joml.Vector4f;
import java.util.List;

/** Owns one feed's immutable definition, GPU targets and update statistics; access on the render thread. */
public final class SurfaceFeed extends AbstractTexture {
    private final String id;
    private final SurfaceDefinition definition;
    private final List<S2CAddHUD> staticHud;
    private final Identifier location;
    private final RenderType renderType;
    private final RenderType shaderRenderType;
    private final long interval, phase;
    private TextureTarget target, viewTarget;
    private FlashlightComposition flashlight;
    private String cameraFailure;
    private SurfaceCameraOverride cameraOverride;
    private SurfaceDefinition.Camera cameraSpec;
    private SurfaceCameraPose cameraPose;
    private long seenFrame = -100, lastUpdate, updates, renderNanos;

    SurfaceFeed(String id, SurfaceConfig.Feed spec, int serial, int count) {
        this.id = id;
        definition = SurfaceDefinition.fromConfig(id, spec);
        cameraSpec = definition.camera();
        interval = 1_000_000_000L / definition.fps();
        phase = interval * serial / count;
        lastUpdate = System.nanoTime() - interval + phase;
        staticHud = SurfaceHud.compile(definition.hud());
        location = Identifier.fromNamespaceAndPath("taczexpands", "surface/" + serial);
        renderType = SurfaceMaterial.create(location);
        shaderRenderType = RenderTypes.entityCutout(location);
    }

    public String id() { return id; }
    public SurfaceDefinition definition() { return definition; }
    public SurfaceDefinition.Camera cameraSpec() { return cameraSpec; }
    public SurfaceCameraPose cameraPose() { return cameraPose; }
    public boolean boneCamera() {
        var spec = cameraSpec();
        return spec != null && spec.space().equals("bone");
    }
    String boneName() { return cameraOverride == null || cameraOverride.values == null ? null : cameraOverride.values.bone(); }
    boolean hasCamera() { return cameraSpec != null; }
    void cameraOverride(SurfaceCameraOverride value) {
        cameraOverride = value;
        cameraSpec = value == null ? definition.camera() : value.enabled()
                ? value.values.settings(definition.camera()) : null;
    }
    void resolveCamera(float partialTick, long now) {
        var spec = cameraSpec();
        cameraPose = spec == null ? null : boneCamera() ? SurfaceBoneAnchor.pose(id, boneName(), spec) : SurfaceCamera.resolve(spec,
                cameraOverride == null ? null : cameraOverride.values.anchor(), partialTick);
        if (cameraOverride != null) cameraPose = cameraOverride.interpolate(cameraPose, now);
        cameraFailure = spec != null && cameraPose == null ? "Camera anchor is unavailable" : null;
    }
    public String cameraFailure() { return cameraFailure; }
    void cameraFailure(String reason) { cameraFailure = reason; }
    public long updates() { return updates; }
    public long renderNanos() { return renderNanos; }

    List<S2CAddHUD> staticHud() { return staticHud; }
    RenderType renderType() {
        return RendererPresence.OCULUS_PRESENT && IrisCompat.INSTANCE.hasShaderPackInUse()
                ? shaderRenderType : renderType;
    }
    Identifier texture() { return location; }
    TextureTarget target() { return target; }
    TextureTarget viewTarget() { return viewTarget; }
    long seenFrame() { return seenFrame; }
    void markSeen(long frame) { seenFrame = frame; }
    boolean readyCamera() { return cameraPose != null && cameraFailure == null; }
    long nextUpdate() { return lastUpdate + interval; }
    boolean due(long frame, long now) {
        return frame - seenFrame <= 2 && now >= nextUpdate();
    }
    void updated(long now) { lastUpdate = now; }
    void recordUpdate() { updates++; }
    void recordRenderTime(long nanos) { renderNanos += nanos; }

    void allocate() {
        if (target != null) return;
        target = new TextureTarget("taczexpands_surface", definition.width(), definition.height(), GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
        RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(target.getColorTexture(),
                new Vector4f(0, 0, 0, hasCamera() ? 1 : 0), target.getDepthTexture(), 1.0);
        this.texture = target.getColorTexture();
        this.textureView = target.getColorTextureView();
        this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
        Minecraft.getInstance().getTextureManager().register(location, this);
        if (RendererCapabilities.current().surfacePbr()) IrisSurfacePbr.track(this);
    }

    TextureTarget allocateView() {
        if (viewTarget == null)
            viewTarget = new TextureTarget("taczexpands_surface_view", definition.width(), definition.height(),
                    GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
        return viewTarget;
    }

    FlashlightComposition flashlight() {
        if (flashlight == null) flashlight = new FlashlightComposition(viewTarget);
        return flashlight;
    }

    void release() {
        if (target != null) Minecraft.getInstance().getTextureManager().release(location);
        else close();
        seenFrame = -100;
        lastUpdate = System.nanoTime() - interval + phase;
    }

    @Override public void close() {
        if (flashlight != null) {
            flashlight.close();
            flashlight = null;
        }
        if (viewTarget != null) {
            destroyTarget(viewTarget);
            viewTarget = null;
        }
        if (target != null) {
            destroyTarget(target);
            target = null;
            this.texture = null;
            this.textureView = null;
        }
    }
    private static void destroyTarget(TextureTarget target) {
        target.destroyBuffers();
    }
}