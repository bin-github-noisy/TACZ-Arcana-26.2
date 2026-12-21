package group.taczexpands.client.accessor;

import group.taczexpands.client.paint.PaintConfig;

import net.minecraft.resources.Identifier;
import com.google.gson.JsonElement;
import java.util.function.Consumer;
import java.util.function.Supplier;

public interface IAccessorPaintAttachmentDisplay {
    /** {@code defaults} is consulted only when the display itself has no {@code paint} field. */
    void taczexpands$compilePaint(Identifier displayId, Supplier<JsonElement> defaults, Consumer<String> diagnostics);
    PaintConfig.Recipe taczexpands$getPaint();
    PaintConfig.Surface taczexpands$getPaintSurface();
}
