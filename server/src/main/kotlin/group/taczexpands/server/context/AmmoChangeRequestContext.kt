package group.taczexpands.server.context

import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer

/** The immutable ID carried by the request packet, independent of later held-gun changes. */
class AmmoChangeRequestContext(
    self: ServerPlayer,
    val requestedAmmoId: Identifier
) : Context(self)
