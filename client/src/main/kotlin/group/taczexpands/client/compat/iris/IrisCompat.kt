package group.taczexpands.client.compat.iris

import group.taczexpands.client.render.surface.SurfaceBackend
import group.taczexpands.client.render.surface.SurfaceDefinition
import group.taczexpands.client.render.surface.SurfaceFeed

object IrisSurfacePipeline : SurfaceBackend {
    override fun usesShaders(camera: SurfaceDefinition.Camera): Boolean = false

    override fun cameraUnavailableReason(): String? = null
}

object IrisTerrainBindings {
    fun cameraUnavailableReason(): String? = null

    fun restoreMain() {
    }

    fun release() {
    }
}

object IrisPaintPbr {
    fun register() {
    }
}

object IrisSurfacePbr {
    fun register() {
    }

    @JvmStatic
    fun track(feed: SurfaceFeed) {
    }
}

object IrisCompat {
    fun hasShaderPackInUse(): Boolean = false

    fun isLightweightScope(): Boolean = false

    fun isHandRendererActive(): Boolean = false

    fun setHookUsingShaderPack(): Boolean = false

    fun restoreHookUsingShaderPack(previous: Boolean) {
    }

    fun beginLightweightLayout(): Boolean = false

    fun endLightweightLayout(previous: Boolean) {
    }
}