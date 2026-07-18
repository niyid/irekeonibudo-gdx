package com.techducat.irekeonibudo.ui.widgets

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Interpolation
import com.badlogic.gdx.scenes.scene2d.Actor
import com.techducat.irekeonibudo.ui.Palette
import com.techducat.irekeonibudo.ui.withAlpha

/**
 * Hand-drawn stat bar -- LibGDX port of ui/components/StatBar.kt: a rounded glass track, a
 * gradient fill, a soft glow at the fill's leading edge, and a bright "meniscus" line along the
 * top, animating smoothly toward its target value instead of snapping (mirroring the Compose
 * version's `animateFloatAsState`).
 */
class StatBarActor(private var barColor: Color) : Actor() {

    private var value = 0
    private var max = 100
    private var displayedFraction = 0f
    private var targetFraction = 0f
    private val shapeRenderer = ShapeRenderer()

    fun setValue(newValue: Int, newMax: Int = max) {
        value = newValue
        max = newMax
        targetFraction = (newValue.toFloat() / newMax).coerceIn(0f, 1f)
    }

    override fun act(delta: Float) {
        super.act(delta)
        displayedFraction += (targetFraction - displayedFraction) * (delta * 6f).coerceAtMost(1f)
        if (kotlin.math.abs(displayedFraction - targetFraction) < 0.002f) displayedFraction = targetFraction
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

        sr.begin(ShapeRenderer.ShapeType.Filled)
        // Recessed track
        sr.color = Color(0f, 0f, 0f, 0.35f)
        roundedRect(sr, x, y, w, h)
        sr.color = barColor.withAlpha(0.16f)
        roundedRect(sr, x, y, w, h)

        val fillW = (w * displayedFraction).coerceAtLeast(if (displayedFraction > 0f) h else 0f)
        if (fillW > 0f) {
            sr.color = barColor.withAlpha(0.75f)
            roundedRect(sr, x, y, fillW, h)
            // Bright meniscus along the top
            sr.color = Palette.BoneWhite.withAlpha(0.4f)
            roundedRect(sr, x, y + h * 0.4f, fillW, h * 0.6f)
            // Glow at the leading edge
            val glowX = x + fillW
            val glowY = y + h / 2f
            for (i in 4 downTo 1) {
                val frac = i / 4f
                sr.color = barColor.withAlpha((1f - frac) * 0.5f)
                sr.circle(glowX, glowY, h * 1.6f * frac, 20)
            }
        }
        sr.end()

        sr.begin(ShapeRenderer.ShapeType.Line)
        sr.color = barColor.withAlpha(0.5f)
        roundedRectOutline(sr, x, y, w, h)
        sr.end()

        batch.begin()
    }

    private fun roundedRect(sr: ShapeRenderer, x: Float, y: Float, w: Float, h: Float) {
        val r = (h / 2f).coerceAtMost(w / 2f)
        sr.rect(x + r, y, (w - 2 * r).coerceAtLeast(0f), h)
        sr.circle(x + r, y + h / 2f, r, 16)
        sr.circle(x + w - r, y + h / 2f, r, 16)
    }

    private fun roundedRectOutline(sr: ShapeRenderer, x: Float, y: Float, w: Float, h: Float) {
        sr.rect(x, y, w, h)
    }
}
