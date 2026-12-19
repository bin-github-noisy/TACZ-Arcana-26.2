package net.minecraftforge.event

import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener
import net.fabricmc.fabric.api.resource.ResourceManagerHelper
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.PackType
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.util.profiling.ProfilerFiller
import group.taczexpands.common.eventbus.Event
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor

class AddReloadListenerEvent : Event() {
    private val listeners = mutableListOf<PreparableReloadListener>()

    fun addListener(listener: PreparableReloadListener) {
        listeners.add(listener)
        val id = ResourceLocation("taczexpands", "reload_listener_" + listeners.size)
        val wrapped = object : IdentifiableResourceReloadListener {
            override fun getFabricId(): ResourceLocation = id

            override fun reload(
                barrier: PreparableReloadListener.PreparationBarrier,
                resourceManager: ResourceManager,
                preparationsProfiler: ProfilerFiller,
                reloadProfiler: ProfilerFiller,
                preparationExecutor: Executor,
                reloadExecutor: Executor
            ): CompletableFuture<Void> = listener.reload(
                barrier,
                resourceManager,
                preparationsProfiler,
                reloadProfiler,
                preparationExecutor,
                reloadExecutor
            )
        }
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(wrapped)
    }

    fun getListeners(): List<PreparableReloadListener> = listeners
}