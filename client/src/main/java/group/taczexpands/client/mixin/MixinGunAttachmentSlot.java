package group.taczexpands.client.mixin;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.tacz.guns.client.gui.GunRefitScreen;
import com.tacz.guns.client.gui.components.refit.GunAttachmentSlot;
import group.taczexpands.common.TACZExpandsCommon;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = GunAttachmentSlot.class, remap = false)
public class MixinGunAttachmentSlot {
    @Unique
    private static final Identifier taczexpands$module_icon = Identifier.fromNamespaceAndPath(TACZExpandsCommon.MODID, "textures/gui/module.png");

    @Redirect(method = "extractContents", remap = false, at = @At(value = "INVOKE", remap = false, target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIII)V"))
    public void taczexpands$extractContents$redirectBlit(GuiGraphicsExtractor instance, RenderPipeline pipeline, Identifier pAtlasLocation, int pX, int pY, float pU, float pV, int pWidth, int pHeight, int pTextureWidth, int pTextureHeight, int pUOffset, int pVOffset) {
        if (GunRefitScreen.ICONS_TEXTURE.equals(pAtlasLocation) && pU < 0) {
            instance.blit(pipeline, taczexpands$module_icon, pX, pY, 0f, pV, pWidth, pHeight, 32, 32, pUOffset, pVOffset);
            return;
        }
        instance.blit(pipeline, pAtlasLocation, pX, pY, pU, pV, pWidth, pHeight, pTextureWidth, pTextureHeight, pUOffset, pVOffset);
    }
}