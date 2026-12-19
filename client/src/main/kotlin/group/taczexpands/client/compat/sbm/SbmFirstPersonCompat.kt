package group.taczexpands.client.compat.sbm

import group.taczexpands.client.coremod.TACZExpandsClientMixinPlugin
import net.minecraft.client.Minecraft
import net.minecraft.world.item.ItemStack
import org.slf4j.LoggerFactory

object SbmFirstPersonCompat {
    private const val HANDLER_CLASS =
        "com.github.mcmodderanchor.simplebedrockmodel.v1.client.handler.FirstPersonRenderHandler"

    private val LOGGER = LoggerFactory.getLogger("taczexpands")

    fun forceRefresh(itemStack: ItemStack) {
        when (TACZExpandsClientMixinPlugin.getSbmLayout()) {
            TACZExpandsClientMixinPlugin.SbmLayout.LEGACY -> invoke("onItemChangedInSameSlot", itemStack)
            TACZExpandsClientMixinPlugin.SbmLayout.MODERN -> {
                invoke("reset")
                invoke("onClientTick", Minecraft.getInstance())
            }
            else -> Unit
        }
    }

    private fun invoke(name: String, vararg args: Any?) {
        try {
            val handler = Class.forName(HANDLER_CLASS)
            val parameterTypes = args.map { argument ->
                argument?.javaClass ?: Any::class.java
            }.toTypedArray()
            val method = handler.getDeclaredMethod(name, *parameterTypes)
            method.isAccessible = true
            method.invoke(null, *args)
        } catch (throwable: Throwable) {
            LOGGER.debug("SBM first-person hand refresh skipped: {}", name, throwable)
        }
    }
}