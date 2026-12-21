package group.taczexpands.client.mixin;

import com.tacz.guns.resource.GunPackLoader;
import group.taczexpands.client.TACZExpandsClient;
import group.taczexpands.client.config.PreLoadConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

@Mixin(value = GunPackLoader.class, remap = false)
public class MixinGunPackLoader {

    @Inject(method = "discoverExtensions()Lnet/minecraft/server/packs/repository/Pack;", at = @At("RETURN"), require = 0)
    private void taczexpands$afterDiscoverExtensions(CallbackInfoReturnable<Pack> cir) {
        try {
            PreLoadConfig.INSTANCE.load(FabricLoader.getInstance().getConfigDir());
        } catch (Exception e) {
            TACZExpandsClient.Companion.getLOGGER().error("Failed to load pre-load config", e);
        }
        if (!PreLoadConfig.INSTANCE.getEnableDefaultStateMachineReplacement()) {
            return;
        }
        var filePath = FabricLoader.getInstance().getGameDir()
                .resolve("tacz")
                .resolve("tacz_default_gun")
                .resolve("assets/tacz/scripts/default_state_machine.lua");
        try {
            try (var newFileResource = TACZExpandsClient.class.getResourceAsStream("/assets/taczexpands/custom/tacz_default_gun/assets/tacz/scripts/default_state_machine.lua")) {
                if (newFileResource == null) {
                    return;
                }
                Files.write(filePath, newFileResource.readAllBytes(), StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
            }
        } catch (Exception e) {
            TACZExpandsClient.Companion.getLOGGER().error("Failed to replace default state machine at {}", filePath, e);
        }
    }
}