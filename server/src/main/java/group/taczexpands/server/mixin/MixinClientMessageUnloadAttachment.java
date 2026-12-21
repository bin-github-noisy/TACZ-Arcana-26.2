package group.taczexpands.server.mixin;

import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.network.message.ClientMessageUnloadAttachment;
import group.taczexpands.server.util.GunManager;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientMessageUnloadAttachment.class, remap = false, priority = 500)
public class MixinClientMessageUnloadAttachment {

    @Shadow
    private int gunSlotIndex;

    @Shadow
    private AttachmentType attachmentType;

    @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
    private void hookHandle(ServerPlayer player, PacketSender sender, CallbackInfo ci) {
        ci.cancel();
        if (player == null) {
            return;
        }
        Inventory inventory = player.getInventory();
        ItemStack gunItem = inventory.getItem(this.gunSlotIndex);
        GunManager.INSTANCE.unloadAttachment(this.attachmentType, gunItem, player, inventory);
    }
}