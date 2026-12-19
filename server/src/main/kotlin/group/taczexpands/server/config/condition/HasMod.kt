package group.taczexpands.server.config.condition

import group.taczexpands.server.config.condition.base.Condition
import group.taczexpands.server.context.Context
import group.taczexpands.server.util.checkContains
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import net.minecraftforge.fml.ModList

@Serializable
@SerialName("HasMod")
data class HasMod(val modId: String, val range: String? = null, val useRegex: Boolean = false) : Condition {

    @Transient
    val versionRange = range?.let { VersionRangeCompat.createFromVersionSpec(it) }

    companion object {
        val EXAMPLE = HasMod("tacz", "[1.0, )")
    }

    override fun check(context: Context): Boolean {
        return ModList.get().mods.any { mod ->
            mod.modId.checkContains(modId, useRegex) && (versionRange == null || versionRange.containsVersion(mod.modInfo.version))
        }
    }
}

class VersionRangeCompat private constructor(
    private val exact: String?,
    private val lower: String?,
    private val lowerInclusive: Boolean,
    private val upper: String?,
    private val upperInclusive: Boolean
) {
    fun containsVersion(version: String): Boolean {
        if (exact != null) return compareVersions(version, exact) == 0
        if (lower != null) {
            val result = compareVersions(version, lower)
            if (result < 0 || (result == 0 && !lowerInclusive)) return false
        }
        if (upper != null) {
            val result = compareVersions(version, upper)
            if (result > 0 || (result == 0 && !upperInclusive)) return false
        }
        return true
    }

    companion object {
        fun createFromVersionSpec(spec: String): VersionRangeCompat {
            val trimmed = spec.trim()
            if (trimmed.isEmpty()) return VersionRangeCompat(null, null, true, null, true)
            if (trimmed.startsWith("[") || trimmed.startsWith("(")) {
                val lowerInclusive = trimmed.startsWith("[")
                val upperInclusive = trimmed.endsWith("]")
                val body = trimmed.substring(1, trimmed.length - 1)
                val parts = body.split(',')
                val lower = parts.getOrNull(0)?.trim()?.takeIf { it.isNotEmpty() }
                val upper = parts.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }
                if (parts.size == 1) return VersionRangeCompat(lower, null, true, null, true)
                return VersionRangeCompat(null, lower, lowerInclusive, upper, upperInclusive)
            }
            return VersionRangeCompat(trimmed, null, true, null, true)
        }

        fun compareVersions(left: String, right: String): Int {
            val leftParts = splitVersion(left)
            val rightParts = splitVersion(right)
            val size = maxOf(leftParts.size, rightParts.size)
            for (index in 0 until size) {
                val leftPart = leftParts.getOrNull(index)
                val rightPart = rightParts.getOrNull(index)
                if (leftPart == null) return -1
                if (rightPart == null) return 1
                val result = comparePart(leftPart, rightPart)
                if (result != 0) return result
            }
            return 0
        }

        private fun splitVersion(version: String): List<String> {
            return version.split('.', '-', '_', '+').filter { it.isNotEmpty() }
        }

        private fun comparePart(left: String, right: String): Int {
            val leftNumber = left.toIntOrNull()
            val rightNumber = right.toIntOrNull()
            if (leftNumber != null && rightNumber != null) return leftNumber.compareTo(rightNumber)
            if (leftNumber != null) return 1
            if (rightNumber != null) return -1
            return left.compareTo(right, ignoreCase = true)
        }
    }
}