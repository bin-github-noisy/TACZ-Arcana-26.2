package group.taczexpands.client.render.paint;

import java.util.Set;

/** Retained display owners are unavailable on Fabric; material keys only invalidate caches. */
final class PaintExternalOwners {
    private PaintExternalOwners() {}

    static void inputsReady(Set<PaintResources.Surface> surfaces) {
    }

    static void clear() {
    }
}