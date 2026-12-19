package net.minecraftforge.fml

import net.fabricmc.api.EnvType
import net.fabricmc.loader.api.FabricLoader
import group.taczexpands.common.compat.forge.Dist
import group.taczexpands.common.compat.forge.ModContainer
import group.taczexpands.common.compat.forge.ModFile
import group.taczexpands.common.compat.forge.ModFileInfo
import group.taczexpands.common.compat.forge.ModInfo
import net.minecraftforge.common.ForgeConfigSpec
import net.minecraftforge.fml.config.ModConfig
import fuzs.forgeconfigapiport.api.config.v2.ForgeConfigRegistry
import java.nio.file.Path
import java.util.Optional
import java.util.function.Supplier

enum class LogicalSide {
    CLIENT, SERVER;

    fun isClient(): Boolean = this == CLIENT

    fun isServer(): Boolean = this == SERVER
}

object DistExecutor {
    @JvmStatic
    fun runWhenOn(dist: Dist, toRun: Supplier<Runnable>) {
        if (isDist(dist)) toRun.get().run()
    }

    @JvmStatic
    fun unsafeRunWhenOn(dist: Dist, toRun: Supplier<Runnable>) {
        runWhenOn(dist, toRun)
    }

    @JvmStatic
    fun safeRunWhenOn(dist: Dist, toRun: Supplier<Runnable>) {
        runWhenOn(dist, toRun)
    }

    @JvmStatic
    fun runForDist(clientTarget: Supplier<*>, serverTarget: Supplier<*>): Any? {
        return if (isDist(Dist.CLIENT)) clientTarget.get() else serverTarget.get()
    }

    private fun isDist(dist: Dist): Boolean {
        val type = FabricLoader.getInstance().environmentType
        return when (dist) {
            Dist.CLIENT -> type == EnvType.CLIENT
            Dist.SERVER -> type == EnvType.SERVER
            Dist.DEDICATED_SERVER -> type == EnvType.SERVER
        }
    }
}

object ModList {
    @JvmStatic
    fun get(): ModList = this

    val mods: List<ModContainer>
        get() = FabricLoader.getInstance().allMods.map {
            ModContainer(ModInfo(it.metadata.id, it.metadata.version.friendlyString))
        }

    fun isLoaded(modId: String): Boolean = FabricLoader.getInstance().isModLoaded(modId)

    fun getModContainerById(modId: String): Optional<ModContainer> {
        return FabricLoader.getInstance().getModContainer(modId)
            .map { ModContainer(ModInfo(modId, it.metadata.version.friendlyString)) }
    }

    fun getModFileById(modId: String): ModFile? {
        return FabricLoader.getInstance().getModContainer(modId)
            .map { ModFile(ModFileInfo(it.rootPaths.first())) }
            .orElse(null)
    }
}

object FMLPaths {
    @JvmField
    val CONFIGDIR: Supplier<Path> = Supplier { FabricLoader.getInstance().configDir }

    @JvmField
    val GAMEDIR: Supplier<Path> = Supplier { FabricLoader.getInstance().gameDir }
}

object ModLoadingContext {
    private val ACTIVE_MOD_ID: String by lazy {
        listOf("taczexpands", "taczexpands-client", "taczexpands-server")
            .firstOrNull { FabricLoader.getInstance().isModLoaded(it) } ?: "taczexpands"
    }

    @JvmStatic
    fun get(): ModLoadingContext = this

    fun getActiveContainer(): ModContainer = ModContainer(ModInfo(ACTIVE_MOD_ID, ""))

    fun registerConfig(type: ModConfig.Type, spec: ForgeConfigSpec) {
        ForgeConfigRegistry.INSTANCE.register(ACTIVE_MOD_ID, type, spec)
    }
}

object FMLLoader {
    @JvmStatic
    fun getCurrentNamespace(): String = "mod"
}