package group.taczexpands.common.nbt

import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.ByteArrayTag
import net.minecraft.nbt.ByteTag
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.DoubleTag
import net.minecraft.nbt.EndTag
import net.minecraft.nbt.FloatTag
import net.minecraft.nbt.IntArrayTag
import net.minecraft.nbt.IntTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.LongArrayTag
import net.minecraft.nbt.LongTag
import net.minecraft.nbt.ShortTag
import net.minecraft.nbt.StringTag
import net.minecraft.nbt.Tag
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData

fun ItemStack.customTag(): CompoundTag {
    return get(DataComponents.CUSTOM_DATA)?.copyTag() ?: CompoundTag()
}

fun ItemStack.updateCustomTag(block: (CompoundTag) -> Unit) {
    val tag = customTag()
    block(tag)
    if (tag.isEmpty) remove(DataComponents.CUSTOM_DATA)
    else set(DataComponents.CUSTOM_DATA, CustomData.of(tag))
}

sealed class NBTKey<T>(val key: String, val defaultValue: () -> T) {
    abstract val tagType: Int
    abstract fun set(tag: CompoundTag, value: T)
    fun set(itemStack: ItemStack, value: T) {
        itemStack.updateCustomTag { set(it, value) }
    }

    protected abstract fun get(tag: CompoundTag?): T
    fun getOrDefault(tag: CompoundTag?): T {
        if (!has(tag)) return defaultValue()
        return get(tag)
    }

    fun getOrDefault(itemStack: ItemStack): T {
        return getOrDefault(itemStack.customTag())
    }

    fun getOrSet(tag: CompoundTag, defaultValue: () -> T): T {
        if (!has(tag))
            set(tag, defaultValue())
        return get(tag)
    }

    fun getOrSet(itemStack: ItemStack, default: () -> T): T {
        var result: T = default()
        itemStack.updateCustomTag { tag ->
            result = getOrSet(tag, default)
        }
        return result
    }

    fun has(tag: CompoundTag?): Boolean {
        if (tag == null) return false
        val value = tag.get(key) ?: return false
        return value.id.toInt() == tagType
    }

    fun has(itemStack: ItemStack): Boolean {
        return has(itemStack.customTag())
    }

    fun unset(tag: CompoundTag?) {
        tag?.remove(key)
    }

    fun unset(itemStack: ItemStack) {
        itemStack.updateCustomTag { unset(it) }
    }
}

fun <T> CompoundTag.set(nbtKey: NBTKey<T>, value: T) {
    nbtKey.set(this, value)
}

fun <T> CompoundTag?.getOrDefault(nbtKey: NBTKey<T>): T {
    return nbtKey.getOrDefault(this)
}

fun <T> CompoundTag?.has(nbtKey: NBTKey<T>): Boolean {
    return nbtKey.has(this)
}

fun <T> CompoundTag?.unset(nbtKey: NBTKey<T>) {
    nbtKey.unset(this)
}

fun <T> CompoundTag.getOrSet(nbtKey: NBTKey<T>, defaultValue: () -> T): T {
    return nbtKey.getOrSet(this, defaultValue)
}

fun <T> CompoundTag.getOrSetDefault(nbtKey: NonNullNBTKey<T>): T {
    return nbtKey.getOrSetDefault(this)
}


fun <T> ItemStack.set(nbtKey: NBTKey<T>, value: T) {
    nbtKey.set(this, value)
}

fun <T> ItemStack.getOrDefault(nbtKey: NBTKey<T>): T {
    return nbtKey.getOrDefault(this)
}

fun <T> ItemStack.has(nbtKey: NBTKey<T>): Boolean {
    return nbtKey.has(this)
}

fun <T> ItemStack.unset(nbtKey: NBTKey<T>) {
    nbtKey.unset(this)
}

fun <T> ItemStack.getOrSet(nbtKey: NBTKey<T>, defaultValue: () -> T): T {
    return nbtKey.getOrSet(this, defaultValue)
}

fun <T> ItemStack.getOrSetDefault(nbtKey: NonNullNBTKey<T>): T {
    return nbtKey.getOrSetDefault(this)
}

abstract class NonNullNBTKey<T>(key: String, defaultValue: () -> T) : NBTKey<T>(key, defaultValue) {
    fun getOrSetDefault(tag: CompoundTag): T {
        if (!has(tag)) set(tag, defaultValue())
        return get(tag)
    }

    fun getOrSetDefault(itemStack: ItemStack): T {
        var result: T = defaultValue()
        itemStack.updateCustomTag { tag ->
            result = getOrSetDefault(tag)
        }
        return result
    }
}

abstract class NullableNBTKey<T>(key: String) : NBTKey<T?>(key, { null }) {
}

class FloatKey(key: String, defaultValue: () -> Float) : NonNullNBTKey<Float>(key, defaultValue) {
    override val tagType = Tag.TAG_FLOAT.toInt()

    override fun set(tag: CompoundTag, value: Float) {
        tag.putFloat(key, value)
    }

    override fun get(tag: CompoundTag?): Float {
        return tag!!.getFloatOr(key, 0f)
    }
}

class NullableFloatKey(key: String) : NullableNBTKey<Float>(key) {
    override val tagType = Tag.TAG_FLOAT.toInt()

    override fun set(tag: CompoundTag, value: Float?) {
        if (value != null) tag.putFloat(key, value)
        else tag.remove(key)
    }

    override fun get(tag: CompoundTag?): Float? {
        if (!has(tag)) return null
        return tag!!.getFloatOr(key, 0f)

    }
}

class IntKey(key: String, defaultValue: () -> Int) : NonNullNBTKey<Int>(key, defaultValue) {
    override val tagType = Tag.TAG_INT.toInt()
    override fun set(tag: CompoundTag, value: Int) {
        tag.putInt(key, value)
    }

    override fun get(tag: CompoundTag?): Int {
        return tag!!.getIntOr(key, 0)
    }
}

class NullableIntKey(key: String) : NullableNBTKey<Int>(key) {
    override val tagType = Tag.TAG_INT.toInt()
    override fun set(tag: CompoundTag, value: Int?) {
        if (value != null) tag.putInt(key, value)
        else tag.remove(key)
    }

    override fun get(tag: CompoundTag?): Int? {
        if (!has(tag)) return null
        return tag!!.getIntOr(key, 0)
    }
}

class BooleanKey(key: String, defaultValue: () -> Boolean) : NonNullNBTKey<Boolean>(key, defaultValue) {
    override val tagType: Int = Tag.TAG_BYTE.toInt()
    override fun set(tag: CompoundTag, value: Boolean) {
        tag.putBoolean(key, value)
    }

    override fun get(tag: CompoundTag?): Boolean {
        return tag!!.getBooleanOr(key, false)
    }
}

class NullableBooleanKey(key: String) : NullableNBTKey<Boolean>(key) {
    override val tagType: Int = Tag.TAG_BYTE.toInt()
    override fun set(tag: CompoundTag, value: Boolean?) {
        if (value != null) tag.putBoolean(key, value)
        else tag.remove(key)
    }

    override fun get(tag: CompoundTag?): Boolean? {
        if (!has(tag)) return null
        return tag!!.getBooleanOr(key, false)
    }
}


class StringKey(key: String, defaultValue: () -> String) : NonNullNBTKey<String>(key, defaultValue) {
    override val tagType = Tag.TAG_STRING.toInt()
    override fun set(tag: CompoundTag, value: String) {
        tag.putString(key, value)
    }

    override fun get(tag: CompoundTag?): String {
        return tag!!.getStringOr(key, "")
    }
}

class NullableStringKey(key: String) : NullableNBTKey<String>(key) {
    override val tagType = Tag.TAG_STRING.toInt()
    override fun set(tag: CompoundTag, value: String?) {
        if (value != null) tag.putString(key, value)
        else tag.remove(key)
    }

    override fun get(tag: CompoundTag?): String? {
        if (!has(tag)) return null
        return tag!!.getStringOr(key, "")
    }
}

class IdentifierKey(key: String, defaultValue: () -> Identifier) : NonNullNBTKey<Identifier>(key, defaultValue) {
    override val tagType = Tag.TAG_STRING.toInt()
    override fun set(tag: CompoundTag, value: Identifier) {
        tag.putString(key, value.toString())
    }

    override fun get(tag: CompoundTag?): Identifier {
        return Identifier.parse(tag!!.getStringOr(key, "minecraft:air"))
    }
}

class NullableIdentifierKey(key: String) : NullableNBTKey<Identifier>(key) {
    override val tagType = Tag.TAG_STRING.toInt()
    override fun set(tag: CompoundTag, value: Identifier?) {
        if (value != null) tag.putString(key, value.toString())
        else tag.remove(key)

    }

    override fun get(tag: CompoundTag?): Identifier? {
        if (!has(tag)) return null
        return Identifier.tryParse(tag!!.getStringOr(key, ""))
    }
}

class CompoundTagKey(key: String, defaultValue: () -> CompoundTag) : NonNullNBTKey<CompoundTag>(key, defaultValue) {
    override val tagType = Tag.TAG_COMPOUND.toInt()
    override fun set(tag: CompoundTag, value: CompoundTag) {
        tag.put(key, value)
    }

    override fun get(tag: CompoundTag?): CompoundTag {
        return tag!!.getCompoundOrEmpty(key)
    }
}

class NullableCompoundTagKey(key: String) : NullableNBTKey<CompoundTag>(key) {
    override val tagType = Tag.TAG_COMPOUND.toInt()
    override fun set(tag: CompoundTag, value: CompoundTag?) {
        if (value != null) tag.put(key, value)
        else tag.remove(key)
    }

    override fun get(tag: CompoundTag?): CompoundTag? {
        if (!has(tag)) return null
        return tag!!.getCompoundOrEmpty(key)
    }
}

fun Tag.unwrap(): Any? {
    return when (this) {
        is ByteTag -> this.byteValue()
        is ShortTag -> this.shortValue()
        is IntTag -> this.intValue()
        is LongTag -> this.longValue()
        is FloatTag -> this.floatValue()
        is DoubleTag -> this.doubleValue()
        is StringTag -> this.asString().orElse(null)
        is CompoundTag -> this.keySet().associateWith { key -> this.get(key)?.unwrap() }
        is ListTag -> this.map { it.unwrap() }
        is ByteArrayTag -> this.getAsByteArray()
        is IntArrayTag -> this.getAsIntArray()
        is LongArrayTag -> this.getAsLongArray()
        is EndTag -> null
        else -> this
    }
}