package group.taczexpands.client.accessor;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.fog.FogRenderer;

public interface IAccessorGameRenderer {
    boolean taczexpands$getRenderHand();
    void taczexpands$setRenderHand(boolean renderHand);
    boolean taczexpands$getRenderBlockOutline();
    double taczexpands$getFOV(Camera camera, float partialTicks, boolean b);
    FogRenderer taczexpands$getFogRenderer();
    void taczexpands$updateLightmap(float partialTicks);
}