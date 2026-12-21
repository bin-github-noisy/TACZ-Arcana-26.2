package net.minecraftforge.client.gui.widget

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import net.minecraft.util.Mth

open class ForgeSlider(
    x: Int,
    y: Int,
    width: Int,
    height: Int,
    prefix: Component,
    suffix: Component,
    minValue: Double,
    maxValue: Double,
    value: Double,
    stepSize: Double,
    precision: Int,
    drawSuffix: Boolean
) : AbstractWidget(x, y, width, height, prefix) {

    @JvmField
    val prefix: Component = prefix

    @JvmField
    val suffix: Component = suffix

    @JvmField
    val minValue: Double = minValue

    @JvmField
    val maxValue: Double = maxValue

    @JvmField
    var value: Double = 0.0

    @JvmField
    val stepSize: Double = stepSize

    @JvmField
    val precision: Int = precision

    @JvmField
    val drawSuffix: Boolean = drawSuffix

    private var canChangeValue = false

    init {
        setValue(value)
    }

    open fun getValue(): Double = value

    open fun setValue(newValue: Double) {
        var clamped = Mth.clamp(newValue, minValue, maxValue)
        if (stepSize > 0) {
            clamped = minValue + Math.round((clamped - minValue) / stepSize) * stepSize
        }
        val previous = value
        value = clamped
        updateMessage()
        if (previous != clamped) {
            applyValue()
        }
    }

    open fun getValueString(): String = "%.${precision}f".format(value)

    protected open fun applyValue() {
    }

    private fun updateMessage() {
        setMessage(Component.empty().append(prefix).append(Component.literal(getValueString())).append(suffix))
    }

    override fun extractWidgetRenderState(guiGraphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
    }

    override fun updateWidgetNarration(narrationElementOutput: NarrationElementOutput) {
        defaultButtonNarrationText(narrationElementOutput)
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        if (!active || !visible) return false
        if (event.button() == 0 && isMouseOver(event.x(), event.y())) {
            canChangeValue = true
            updateValueFromMouse(event.x())
            return true
        }
        return false
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        if (event.button() == 0 && canChangeValue) {
            canChangeValue = false
            return true
        }
        return false
    }

    override fun mouseDragged(event: MouseButtonEvent, dragX: Double, dragY: Double): Boolean {
        if (!active || !visible) return false
        if (canChangeValue && event.button() == 0) {
            updateValueFromMouse(event.x())
            return true
        }
        return false
    }

    protected open fun updateValueFromMouse(mouseX: Double) {
        val fraction = if (width <= 8) 0.0 else Mth.clamp((mouseX - x + 4.0) / (width - 8), 0.0, 1.0)
        setValue(minValue + fraction * (maxValue - minValue))
    }

    override fun keyPressed(event: KeyEvent): Boolean {
        if (!active || !visible) return false
        val step = if (stepSize > 0) stepSize else (maxValue - minValue) / 100.0
        when (event.key()) {
            263 -> {
                setValue(value - step)
                return true
            }
            262 -> {
                setValue(value + step)
                return true
            }
        }
        return false
    }
}