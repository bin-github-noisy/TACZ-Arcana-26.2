package net.minecraftforge.event

import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener
import net.fabricmc.fabric.api.resource.ResourceManagerHelper
import net.minecraft.resources.Identifier
import net.minecraft.server.packs.PackType
import net.minecraft.server.packs.resources.PreparableReloadListener
import group.taczexpands.common.eventbus.Event
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor

class AddReloadListenerEvent : Event() {
    private val listeners = mutableListOf<PreparableReloadListener>()

    fun addListener(listener: PreparableReloadListener) {
        listeners.add(listener)
        val id = Identifier.fromNamespaceAndPath("taczexpands", "reload_listener_" + listeners.size)
        val wrapped = object : IdentifiableResourceReloadListener {
            override fun getFabricId(): Identifier = id

            override fun reload(
                sharedState: PreparableReloadListener.SharedState,
                preparationExecutor: Executor,
                barrier: PreparableReloadListener.PreparationBarrier,
                reloadExecutor: Executor
            ): CompletableFuture<Void> = listener.reload(
                sharedState,
                preparationExecutor,
                barrier,
                reloadExecutor
            )
        }
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(wrapped)
    }

    fun getListeners(): List<PreparableReloadListener> = listeners
}