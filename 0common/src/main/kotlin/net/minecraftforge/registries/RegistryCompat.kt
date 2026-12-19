package net.minecraftforge.registries

import net.minecraft.core.Registry
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import java.util.function.Supplier

class ForgeRegistry<T>(internal val registry: Registry<T>) : Iterable<T> {
    fun getValue(location: ResourceLocation): T? = registry.get(location)

    fun getKey(value: T): ResourceLocation? = registry.getKey(value)

    fun containsKey(location: ResourceLocation): Boolean = registry.containsKey(location)

    fun containsValue(value: T): Boolean = registry.getKey(value) != null

    fun getValues(): Collection<T> = registry.stream().toList()

    fun getEntries(): Set<Map.Entry<ResourceKey<T>, T>> = registry.entrySet()

    override fun iterator(): Iterator<T> = registry.iterator()
}

class RegistryObject<T> internal constructor(
    private val id: ResourceLocation,
    private val value: T
) {
    fun get(): T = value

    fun getId(): ResourceLocation = id

    fun isPresent(): Boolean = true

    override fun toString(): String = "RegistryObject[$id]"
}

class DeferredRegister<T> private constructor(
    private val modId: String,
    private val registry: Registry<T>
) {
    private val entries = mutableListOf<RegistryObject<T>>()

    fun <I : T> register(name: String, sup: Supplier<I>): RegistryObject<I> {
        val id = ResourceLocation(modId, name)
        val value = sup.get()
        Registry.register(registry, id, value)
        val registered = RegistryObject(id, value)
        @Suppress("UNCHECKED_CAST")
        entries.add(registered as RegistryObject<T>)
        return registered
    }

    fun register(bus: Any) {
    }

    fun getEntries(): List<RegistryObject<T>> = entries

    companion object {
        @JvmStatic
        fun <T> create(registry: ForgeRegistry<T>, modId: String): DeferredRegister<T> {
            return DeferredRegister(modId, registry.registry)
        }

        @JvmStatic
        fun <T> create(key: ResourceKey<out Registry<T>>, modId: String): DeferredRegister<T> {
            @Suppress("UNCHECKED_CAST")
            val registry = BuiltInRegistries.REGISTRY.get(key.location()) as Registry<T>
            return DeferredRegister(modId, registry)
        }

        @JvmStatic
        fun <T> create(registry: Registry<T>, modId: String): DeferredRegister<T> {
            return DeferredRegister(modId, registry)
        }
    }
}

object ForgeRegistries {
    @JvmField
    val ENTITY_TYPES: ForgeRegistry<EntityType<*>> = ForgeRegistry(BuiltInRegistries.ENTITY_TYPE)

    @JvmField
    val ITEMS: ForgeRegistry<Item> = ForgeRegistry(BuiltInRegistries.ITEM)

    @JvmField
    val BLOCKS: ForgeRegistry<Block> = ForgeRegistry(BuiltInRegistries.BLOCK)

    @JvmField
    val MOB_EFFECTS: ForgeRegistry<MobEffect> = ForgeRegistry(BuiltInRegistries.MOB_EFFECT)

    @JvmField
    val PARTICLE_TYPES: ForgeRegistry<ParticleType<*>> = ForgeRegistry(BuiltInRegistries.PARTICLE_TYPE)
}