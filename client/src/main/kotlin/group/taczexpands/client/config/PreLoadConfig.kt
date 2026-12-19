package group.taczexpands.client.config

import java.nio.file.Files
import java.nio.file.Path

object PreLoadConfig {

    private const val FILE_NAME = "taczexpands-pre.toml"
    private const val KEY = "enableDefaultStateMachineReplacement"

    private val ENTRY = Regex("^[ \t]*\"?$KEY\"?[ \t]*=[ \t]*(true|false)", RegexOption.IGNORE_CASE)

    private const val DEFAULT_CONTENT = "# Replace the tacz default pack's default state machine lua script\nenableDefaultStateMachineReplacement = false\n"

    private var loaded = false
    private var value = false

    fun load(configBasePath: Path) {
        if (loaded) return
        loaded = true
        val file = configBasePath.resolve(FILE_NAME)
        value = runCatching {
            if (Files.exists(file)) {
                parse(Files.readString(file))
            } else {
                Files.createDirectories(configBasePath)
                Files.writeString(file, DEFAULT_CONTENT)
                false
            }
        }.getOrDefault(false)
    }

    fun getEnableDefaultStateMachineReplacement(): Boolean = value

    private fun parse(text: String): Boolean {
        for (line in text.lineSequence()) {
            val match = ENTRY.find(line.trim()) ?: continue
            return match.groupValues[1].equals("true", ignoreCase = true)
        }
        return false
    }
}