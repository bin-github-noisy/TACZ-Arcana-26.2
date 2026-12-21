package group.taczexpands.client.render.gun;
import net.minecraft.resources.Identifier;
/** Assign once before publishing the key to the cache; cached keys are immutable. */
public interface AppearanceKeyExtension {
 Identifier taczexpands$getTextureKey();
 void taczexpands$initTextureKey(Identifier value);
}
