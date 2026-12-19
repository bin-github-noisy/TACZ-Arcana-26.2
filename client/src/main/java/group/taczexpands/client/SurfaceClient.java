package group.taczexpands.client;

import group.taczexpands.client.command.SurfaceCommand;
import group.taczexpands.client.render.surface.SurfaceEngine;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

/** Surface command and lifecycle registration at the client entry point. */
public final class SurfaceClient {
    private SurfaceClient() {}

    public static void initialize() {
        ClientCommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess) -> SurfaceCommand.register(dispatcher));
        MinecraftForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, SurfaceClient::logout);
    }

    private static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        SurfaceEngine.leaveWorld();
    }
}