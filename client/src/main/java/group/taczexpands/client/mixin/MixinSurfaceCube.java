package group.taczexpands.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.client.model.bedrock.BedrockCubeBox;
import com.tacz.guns.client.model.bedrock.BedrockCubePerFace;
import com.tacz.guns.client.model.bedrock.BedrockPolygon;
import com.tacz.guns.client.model.bedrock.BedrockVertex;

import group.taczexpands.client.accessor.IAccessorSurfaceCube;
import group.taczexpands.client.render.surface.FaceRenderer;
import group.taczexpands.client.render.surface.SurfaceConfig;
import group.taczexpands.client.render.surface.SurfaceFace;
import group.taczexpands.client.render.surface.SurfaceNullConsumer;

import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Substitutes the bound vertex output inside the compile methods. */
@Mixin(
        value = {BedrockCubeBox.class, BedrockCubePerFace.class},
        remap = false)
public class MixinSurfaceCube implements IAccessorSurfaceCube {
    @Shadow(remap = false)
    @Final
    private BedrockPolygon[] polygons;

    @Unique private Map<BedrockPolygon, SurfaceFace> taczexpands$surfaceFaces;

    @Override
    public void taczexpands$bindSurfaceFaces(List<SurfaceConfig.Face> faces) {
        if (faces.isEmpty()) {
            taczexpands$surfaceFaces = null;
            return;
        }
        var bindings = new IdentityHashMap<BedrockPolygon, SurfaceFace>();
        for (var definition : faces) {
            var polygon = polygons[SurfaceConfig.faceIndex(definition.face)];
            bindings.put(polygon, new SurfaceFace(definition, polygon));
        }
        taczexpands$surfaceFaces = bindings;
    }

    @Redirect(
            method = "compile",
            at =
                    @At(
                            value = "INVOKE",
                            remap = true,
                            target =
                                    "Lcom/mojang/blaze3d/vertex/VertexConsumer;addVertex(FFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private VertexConsumer taczexpands$surfaceVertex(
            VertexConsumer consumer,
            float x,
            float y,
            float z,
            @Local(argsOnly = true) PoseStack.Pose pose,
            @Local(argsOnly = true, ordinal = 0) int light,
            @Local(argsOnly = true, ordinal = 1) int overlay,
            @Local(argsOnly = true, ordinal = 3) float alpha,
            @Local BedrockPolygon polygon,
            @Local BedrockVertex vertex) {
        if (taczexpands$surfaceFaces != null) {
            var face = taczexpands$surfaceFaces.get(polygon);
            if (face != null) {
                var normal = new Vector3f(polygon.normal).mul(pose.normal());
                if (FaceRenderer.drawVertex(
                        face, polygon, pose, x, y, z, alpha, vertex.u, vertex.v, overlay,
                        normal.x, normal.y, normal.z)) {
                    // Hand back a sink so the remaining chain writes nothing to the real buffer.
                    return SurfaceNullConsumer.INSTANCE;
                }
            }
        }
        return consumer.addVertex(x, y, z);
    }

    @Inject(method = "compile", at = @At("TAIL"))
    private void taczexpands$flushSurfaces(CallbackInfo ci) {
        if (taczexpands$surfaceFaces != null) FaceRenderer.flush();
    }
}