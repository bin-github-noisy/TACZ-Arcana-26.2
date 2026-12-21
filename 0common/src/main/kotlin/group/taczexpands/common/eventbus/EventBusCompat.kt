package group.taczexpands.common.eventbus

import org.slf4j.LoggerFactory
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.function.Consumer

enum class EventPriority {
    HIGHEST, HIGH, NORMAL, LOW, LOWEST
}

@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS)
annotation class Cancelable

@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION)
annotation class SubscribeEvent(
    val priority: EventPriority = EventPriority.NORMAL,
    val receiveCanceled: Boolean = false
)

open class Event(cancelable: Boolean) {
    constructor() : this(false)

    var isCancelable: Boolean = cancelable

    var isCanceled: Boolean = false
}

interface IEventBus {
    fun register(target: Any)

    fun unregister(target: Any)

    fun post(event: Any): Boolean
}

class SimpleEventBus : IEventBus {
    private class Listener(val priority: EventPriority, val handler: (Any) -> Unit)

    private val listeners = ConcurrentHashMap<Class<*>, CopyOnWriteArrayList<Listener>>()
    private val registeredTargets = CopyOnWriteArrayList<Any>()
    private val cancelGetters = ConcurrentHashMap<Class<*>, java.lang.reflect.Method>()

    fun addListener(type: Class<*>, priority: EventPriority, handler: (Any) -> Unit) {
        val list = listeners.computeIfAbsent(type) { CopyOnWriteArrayList() }
        list.add(Listener(priority, handler))
        list.sortBy { it.priority.ordinal }
    }

    fun <T> addListener(type: Class<T>, handler: Consumer<T>) {
        addListener(type as Class<*>, EventPriority.NORMAL) { handler.accept(it as T) }
    }

    inline fun <reified T> addListener(noinline handler: (T) -> Unit) {
        addListener(T::class.java, EventPriority.NORMAL) { handler(it as T) }
    }

    override fun register(target: Any) {
        if (registeredTargets.contains(target)) return
        registeredTargets.add(target)

        var type: Class<*>? = target.javaClass
        while (type != null && type != Any::class.java) {
            val declared = try {
                type.declaredMethods
            } catch (throwable: Throwable) {
                LOGGER.warn("Skip event handler scan of {} because its signatures are unloadable", type.name, throwable)
                emptyArray<java.lang.reflect.Method>()
            }
            for (method in declared) {
                val annotation = method.getAnnotation(SubscribeEvent::class.java) ?: continue
                if (method.parameterCount != 1) continue
                val eventType = method.parameterTypes[0]
                try {
                    method.isAccessible = true
                } catch (_: Throwable) {
                }
                addListener(eventType, annotation.priority) { event ->
                    try {
                        method.invoke(target, event)
                    } catch (throwable: Throwable) {
                        LOGGER.error("Failed to dispatch {} to {}", event.javaClass.name, method.name, throwable)
                    }
                }
            }
            type = type.superclass
        }
    }

    override fun unregister(target: Any) {
        registeredTargets.remove(target)
    }

    override fun post(event: Any): Boolean {
        for ((type, list) in listeners) {
            if (!type.isInstance(event)) continue
            for (listener in list) {
                try {
                    listener.handler(event)
                } catch (throwable: Throwable) {
                    LOGGER.error("Event listener failed while handling {}", type.name, throwable)
                }
            }
        }
        return isCanceled(event)
    }

    private fun isCanceled(event: Any): Boolean {
        val type = event.javaClass
        val getter = cancelGetters[type] ?: run {
            val found = runCatching { type.getMethod("isCanceled") }.getOrNull()
                ?: runCatching { type.getMethod("getIsCanceled") }.getOrNull()
            if (found != null) {
                cancelGetters[type] = found
            }
            found
        } ?: return false
        return runCatching { getter.invoke(event) as? Boolean ?: false }.getOrDefault(false)
    }

    companion object {
        private val LOGGER = LoggerFactory.getLogger("TACZExpands")
    }
}