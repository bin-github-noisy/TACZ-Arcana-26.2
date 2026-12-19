package group.taczexpands.common.compat.forge

import java.nio.file.Path

enum class Dist {
    CLIENT, SERVER, DEDICATED_SERVER
}

class ModInfo(val modId: String, val version: String)

class ModContainer(val modInfo: ModInfo) {
    val modId: String
        get() = modInfo.modId
}

class ModFileInfo(val filePath: Path)

class ModFile(val file: ModFileInfo)