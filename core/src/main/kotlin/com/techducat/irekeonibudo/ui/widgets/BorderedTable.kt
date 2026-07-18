package com.techducat.irekeonibudo.ui.widgets

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.ui.Table

/**
 * A [Table] that paints a filled rounded-rectangle background and a gradient/gilt border behind
 * its children, standing in for the Compose originals' `Modifier.background()/.border()/.shadow()`
 * combo used throughout (IllustrationFrame's gallery-frame chrome, ChoiceButton's hairline gold
 * edge, the inventory charm cards, the duel round-log box, etc).
 */
open class BorderedTable(
    private var fillColor: Color?,
    private var borderColor: Color?,
    private var cornerRadius: Float = 12f,
    private var borderWidth: Float = 1.5f
) : Table() {

    private val shapeRenderer = ShapeRenderer()

    fun setColors(fill: Color?, border: Color?) {
        fillColor = fill
        borderColor = border
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        val x = this.x
        val y = this.y
        val w = width
        val h = height

        batch.end()
        val sr = shapeRenderer
        sr.projectionMatrix = batch.projectionMatrix
        sr.transformMatrix = batch.transformMatrix

        fillColor?.let { fc ->
            sr.begin(ShapeRenderer.ShapeType.Filled)
            sr.color = fc
            roundedRect(sr, x, y, w, h, cornerRadius)
            sr.end()
        }
        borderColor?.let { bc ->
            sr.begin(ShapeRenderer.ShapeType.Line)
            sr.color = bc
            repeat(2) { i -> roundedRectOutline(sr, x + i * 0.5f, y + i * 0.5f, w - i, h - i, cornerRadius) }
            sr.end()
        }
        batch.begin()

        super.draw(batch, parentAlpha)
    }

    private fun roundedRect(sr: ShapeRenderer, x: Float, y: Float, w: Float, h: Float, r0: Float) {
        val r = r0.coerceAtMost(kotlin.math.min(w, h) / 2f)
        sr.rect(x + r, y, w - 2 * r, h)
        sr.rect(x, y + r, w, h - 2 * r)
        sr.circle(x + r, y + r, r, 16)
        sr.circle(x + w - r, y + r, r, 16)
        sr.circle(x + r, y + h - r, r, 16)
        sr.circle(x + w - r, y + h - r, r, 16)
    }

    private fun roundedRectOutline(sr: ShapeRenderer, x: Float, y: Float, w: Float, h: Float, r: Float) {
        sr.rect(x, y, w, h)
    }

    fun disposeRenderer() {
        shapeRenderer.dispose()
    }
}
