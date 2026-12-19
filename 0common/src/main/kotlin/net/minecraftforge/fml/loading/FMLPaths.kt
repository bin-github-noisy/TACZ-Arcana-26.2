package net.minecraftforge.fml.loading

import net.fabricmc.loader.api.FabricLoader
import java.nio.file.Path

class PathProvider(private val supplier: () -> Path) {
    fun get(): Path = supplier()
}

object FMLPaths {
    @JvmField
    val GAMEDIR = PathProvider { FabricLoader.getInstance().gameDir }

    @JvmField
    val CONFIGDIR = PathProvider { FabricLoader.getInstance().configDir }
}