package group.taczexpands.client.compat;

import net.fabricmc.loader.api.FabricLoader;

/** Reads installed renderer mod IDs from the Fabric loading list. */
public final class RendererPresence {
    public static final boolean OCULUS_PRESENT = FabricLoader.getInstance().isModLoaded("oculus");
    public static final boolean EMBEDDIUM_PRESENT =
            FabricLoader.getInstance().isModLoaded("embeddium")
                    || FabricLoader.getInstance().isModLoaded("sodium");

    private RendererPresence() {}
}