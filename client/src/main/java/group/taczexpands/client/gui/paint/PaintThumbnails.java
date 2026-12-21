package group.taczexpands.client.gui.paint;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/** Editor-owned pattern thumbnails; registered on first use and released with the editor. */
final class PaintThumbnails {
    private final Map<Identifier, Identifier> owned = new HashMap<>();
    private final Map<Identifier, Boolean> failed = new HashMap<>();

    /** Returns a drawable texture id for the pattern, or null when it cannot be decoded. */
    Identifier get(Identifier pattern) {
        Identifier id = owned.get(pattern);
        if (id != null || failed.containsKey(pattern)) return id;
        var mc = Minecraft.getInstance();
        try (var stream = mc.getResourceManager().open(pattern)) {
            Identifier created = Identifier.fromNamespaceAndPath("taczexpands", "paint/thumbnail_" + owned.size());
            mc.getTextureManager()
                    .register(created, new DynamicTexture(() -> "taczexpands_paint_thumbnail_" + created.getPath(),
                            NativeImage.read(stream)));
            owned.put(pattern, created);
            id = created;
        } catch (Exception failure) {
            failed.put(pattern, Boolean.TRUE);
        }
        return id;
    }

    void close() {
        var textures = Minecraft.getInstance().getTextureManager();
        owned.values().forEach(textures::release);
        owned.clear();
        failed.clear();
    }
}