package net.minecraftforge.client.gui.widget

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.narration.NarrationElementOutput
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

    override fun renderWidget(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
    }

    override fun updateWidgetNarration(narrationElementOutput: NarrationElementOutput) {
        defaultButtonNarrationText(narrationElementOutput)
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (!active || !visible) return false
        if (button == 0 && clicked(mouseX, mouseY)) {
            canChangeValue = true
            onDrag(mouseX)
            return true
        }
        return false
    }

    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (button == 0 && canChangeValue) {
            canChangeValue = false
            return true
        }
        return false
    }

    override fun mouseDragged(mouseX: Double, mouseY: Double, button: Int, dragX: Double, dragY: Double): Boolean {
        if (!active || !visible) return false
        if (canChangeValue && button == 0) {
            onDrag(mouseX)
            return true
        }
        return false
    }

    protected open fun onDrag(mouseX: Double) {
        val fraction = if (width <= 8) 0.0 else Mth.clamp((mouseX - x + 4.0) / (width - 8), 0.0, 1.0)
        setValue(minValue + fraction * (maxValue - minValue))
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        if (!active || !visible) return false
        val step = if (stepSize > 0) stepSize else (maxValue - minValue) / 100.0
        when (keyCode) {
            263 -> {
                setValue(value - step)
                return true
            }
            262 -> {
                setValue(value + step)
                return true
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers)
    }
}