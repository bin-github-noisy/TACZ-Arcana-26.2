package group.taczexpands.client.compat;

import com.tacz.guns.client.resource.ClientIndexManager;
import com.tacz.guns.client.resource.GunDisplayInstance;
import net.minecraft.resources.ResourceLocation;

/** Resolves the display resource location that owns a loaded display instance. */
public final class GunDisplayIds {
    private GunDisplayIds() {
    }

    public static ResourceLocation id(GunDisplayInstance display) {
        if (display == null) return null;
        for (var entry : ClientIndexManager.GUN_DISPLAY.entrySet()) {
            if (entry.getValue() == display) return entry.getKey();
        }
        return null;
    }
}