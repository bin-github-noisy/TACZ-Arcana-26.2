package group.taczexpands.client.gui

import com.tacz.guns.api.TimelessAPI
import com.tacz.guns.api.item.IAmmo
import com.tacz.guns.api.item.IAmmoBox
import com.tacz.guns.api.item.builder.AmmoItemBuilder
import com.tacz.guns.init.ModItems
import group.taczexpands.common.compat.get
import com.tacz.guns.resource.index.CommonAmmoIndex
import com.tacz.guns.resource.pojo.data.gun.Bolt
import group.taczexpands.client.network.NetworkManager
import group.taczexpands.common.accessor.IAccessorGunData
import group.taczexpands.common.network.c2s.C2SSwitchAmmo
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.item.Item
import kotlin.jvm.optionals.getOrNull
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt


class SelectAmmoScreen(ammo: List<Identifier>) : Screen(Component.literal("Ammo Selection")) {
    private val items: MutableList<Pair<Identifier, CommonAmmoIndex>> = ArrayList()
    private val radius = 80

    private var selectedIndex = -1
    private var closing = false
    private var mousePressedInScreen = false

    init {
        ammo.forEach {
            TimelessAPI.getCommonAmmoIndex(it).ifPresent { index ->
                items.add(it to index)
            }
        }
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTicks: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTicks)
        selectedIndex = hitTest(mouseX, mouseY)

        val centerX = width / 2
        val centerY = height / 2

        val segmentsPerSlot = 20
        val innerRadius = (radius - 32).toFloat()
        val outerRadius = (radius + 32).toFloat()

        val currentAmmoId = getCurrentAmmoId()
        val currentAmmoAmount = getCurrentAmmoAmount()
        for (i in items.indices) {
            val angleStep = 2 * Math.PI / items.size
            val startAngle = angleStep * i - Math.PI / 2 - angleStep / 2
            val endAngle = startAngle + angleStep

            val isSelected = i == selectedIndex

            val color = if (isSelected) -0x3f000001 else 0x40FFFFFF

            drawSector(
                graphics,
                centerX,
                centerY,
                innerRadius,
                outerRadius,
                startAngle,
                endAngle,
                segmentsPerSlot,
                color
            )

            val itemAngle = (startAngle + endAngle) / 2
            val x = (centerX + radius * cos(itemAngle)).toInt()
            val y = (centerY + radius * sin(itemAngle)).toInt()

            val renderAmmoId = items[i].first
            val ammoItem = AmmoItemBuilder.create().setId(renderAmmoId).build()

            val itemScale = 2.0f
            val centerX = x
            val centerY = y

            val scaledSize = 16f * itemScale
            val offsetX = centerX - scaledSize / 2
            val offsetY = centerY - scaledSize / 2
            val poseStack = graphics.pose()

            poseStack.pushMatrix()
            poseStack.translate(centerX.toFloat(), centerY.toFloat())
            poseStack.scale(itemScale, itemScale)


            graphics.item(ammoItem, -8, -8)
            poseStack.popMatrix()

            val infiniteAmmo = minecraft?.player?.isCreative ?: false
            val ammoAmount = if (infiniteAmmo) {
                9999
            } else if (currentAmmoId != null && currentAmmoId == renderAmmoId) {
                currentAmmoAmount + getInventoryAmmoAmount(renderAmmoId)
            } else {
                getInventoryAmmoAmount(renderAmmoId)
            }


            val renderText = "$ammoAmount"
            val textWidth = font.width(renderText)
            val textHeight = font.lineHeight

            val scale = 1.0f


            poseStack.pushMatrix()
            poseStack.translate(x.toFloat(), (y + 12.0 + 8).toFloat())
            poseStack.scale(scale, scale)
            graphics.text(
                font,
                renderText,
                -textWidth / 2,
                -textHeight / 2,
                (if (ammoAmount <= 0) 0xffff0000 else 0xffffffff).toInt(),
                true
            )
            poseStack.popMatrix()

            if (isSelected) {
                val name = ammoItem.hoverName.string.replace(Regex("§[0-9a-fk-or]"), "")
                val nameWidth = font.width(name)
                graphics.text(font, name, width / 2 - nameWidth / 2, height - 48 - 8, (if (ammoAmount <= 0) 0xffff0000 else 0xffffffff).toInt(), true)
            }

        }

    }

    fun getCurrentAmmoId(): Identifier? {
        val player = minecraft?.player ?: return null
        val mainHand = player.mainHandItem
        val gunItem = ModItems.MODERN_KINETIC_GUN
        if (mainHand.item != gunItem) return null
        val index = TimelessAPI.getCommonGunIndex(gunItem.getGunId(mainHand)).getOrNull() ?: return null
        return IAccessorGunData.getCurrentAmmoId(index.gunData, mainHand)
    }

    fun getCurrentAmmoAmount(): Int {
        val player = minecraft?.player ?: return 0
        val mainHand = player.mainHandItem
        val gunItem = ModItems.MODERN_KINETIC_GUN
        if (mainHand.item != gunItem) return 0
        val index = TimelessAPI.getCommonGunIndex(gunItem.getGunId(mainHand)).getOrNull() ?: return 0

        return gunItem.getCurrentAmmoCount(mainHand) + if (gunItem.hasBulletInBarrel(mainHand) && index.gunData.bolt != Bolt.OPEN_BOLT) 1 else 0
    }

    private fun getInventoryAmmoAmount(ammoId: Identifier): Int {
        val player = minecraft?.player ?: return 0
        val inventory = player.inventory
        var amount = 0
        for (i in 0..<inventory.containerSize) {
            val inventoryItem = inventory.getItem(i)
            val iAmmo = inventoryItem.item
            if (iAmmo is IAmmo && iAmmo.getAmmoId(inventoryItem) == ammoId) {
                amount += inventoryItem.count
            }
            val iAmmoBox = inventoryItem.item
            if (iAmmoBox is IAmmoBox) {
                if (iAmmoBox.isAllTypeCreative(inventoryItem)) {
                    amount = 9999
                    return amount
                }

                if (iAmmoBox.getAmmoId(inventoryItem) == ammoId) {
                    if (iAmmoBox.isCreative(inventoryItem)) {
                        amount = 9999
                        return amount
                    }
                    amount += iAmmoBox.getAmmoCount(inventoryItem)
                }
            }
        }
        return amount
    }


    private fun isMouseOverSlot(
        mouseX: Int, mouseY: Int, centerX: Int, centerY: Int,
        innerR: Float, outerR: Float,
        startAngle: Double, endAngle: Double
    ): Boolean {
        var startAngle = startAngle
        var endAngle = endAngle
        val dx = (mouseX - centerX).toDouble()
        val dy = (mouseY - centerY).toDouble()

        val distSq = dx * dx + dy * dy
        val dist = sqrt(distSq)

        if (dist < innerR || dist > outerR) {
            return false
        }

        var angle = atan2(dy, dx)
        if (angle < -Math.PI / 2) angle += 2 * Math.PI

        if (startAngle < -Math.PI / 2) startAngle += 2 * Math.PI
        if (endAngle < -Math.PI / 2) endAngle += 2 * Math.PI

        return if (endAngle < startAngle) {
            angle >= startAngle || angle <= endAngle
        } else {
            angle >= startAngle && angle <= endAngle
        }
    }

    private fun hitTest(mouseX: Int, mouseY: Int): Int {
        if (items.isEmpty()) return -1
        val centerX = width / 2
        val centerY = height / 2
        val innerRadius = (radius - 32).toFloat()
        val outerRadius = (radius + 32).toFloat()
        val angleStep = 2 * Math.PI / items.size
        for (i in items.indices) {
            val startAngle = angleStep * i - Math.PI / 2 - angleStep / 2
            val endAngle = startAngle + angleStep
            if (isMouseOverSlot(mouseX, mouseY, centerX, centerY, innerRadius, outerRadius, startAngle, endAngle)) {
                return i
            }
        }
        return -1
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        mousePressedInScreen = true
        val hit = hitTest(event.x().toInt(), event.y().toInt())
        if (hit >= 0) {
            selectedIndex = hit
            doClose()
            return true
        }
        return super.mouseClicked(event, doubleClick)
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        val wasPressedInScreen = mousePressedInScreen
        mousePressedInScreen = false
        val hit = hitTest(event.x().toInt(), event.y().toInt())
        if (wasPressedInScreen && hit >= 0) {
            selectedIndex = hit
            doClose()
            return true
        }
        return super.mouseReleased(event)
    }

    override fun isPauseScreen(): Boolean {
        return false
    }

    fun doClose() {
        if (closing) return
        closing = true
        if (selectedIndex >= 0 && selectedIndex < items.size)
            NetworkManager.sendToServer(C2SSwitchAmmo(items[selectedIndex].first))

        onClose()
    }

    private fun drawSector(
        graphics: GuiGraphicsExtractor, centerX: Int, centerY: Int,
        innerR: Float, outerR: Float,
        startRad: Double, endRad: Double,
        segments: Int, color: Int
    ) {
        val step = (endRad - startRad) / segments
        val midR = (innerR + outerR) / 2.0
        val halfWidth = (midR * step / 2.0).toFloat() + 1.0f
        val pose = graphics.pose()

        for (i in 0 until segments) {
            val angle = startRad + step * (i + 0.5)
            pose.pushMatrix()
            pose.translate(centerX.toFloat(), centerY.toFloat())
            pose.rotate((angle - Math.PI / 2).toFloat())
            graphics.fill(
                -halfWidth.toInt(),
                innerR.toInt(),
                halfWidth.toInt(),
                outerR.toInt(),
                color
            )
            pose.popMatrix()
        }
    }
}