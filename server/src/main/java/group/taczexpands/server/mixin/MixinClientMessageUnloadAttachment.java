package group.taczexpands.server.mixin;

import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.network.message.ClientMessageUnloadAttachment;
import group.taczexpands.server.util.GunManager;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientMessageUnloadAttachment.class, remap = false, priority = 500)
public class MixinClientMessageUnloadAttachment {
    @Shadow
    @Final
    private int gunSlotIndex;

    @Shadow
    @Final
    private AttachmentType attachmentType;


    @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
    private void hookHandle(ServerPlayer player, PacketSender responseSender, CallbackInfo ci) {
        ci.cancel();
        if (player == null) {
            return;
        }
        Inventory inventory = player.getInventory();
        ItemStack gunItem = inventory.getItem(((MixinClientMessageUnloadAttachment) (Object) this).gunSlotIndex);
        var attachmentType = ((MixinClientMessageUnloadAttachment) (Object) this).attachmentType;
        GunManager.INSTANCE.unloadAttachment(attachmentType, gunItem, player, inventory);
    }
}