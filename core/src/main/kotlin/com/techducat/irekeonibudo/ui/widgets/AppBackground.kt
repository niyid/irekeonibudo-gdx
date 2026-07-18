package com.techducat.irekeonibudo.ui.widgets

import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Actor
import com.techducat.irekeonibudo.ui.Palette
import com.techducat.irekeonibudo.ui.withAlpha
import kotlin.random.Random

/**
 * LibGDX port of ui/components/AppBackground.kt: the app-wide backdrop behind every screen -- a
 * deep sea-to-night vertical gradient plus a faint fixed field of star/foam specks, so nothing
 * ever feels like it's floating over a flat solid fill.
 */
class AppBackgroundActor : Actor() {

    private val shapeRenderer = ShapeRenderer()
    private val specks: List<Triple<Float, Float, Float>> = run {
        val rng = Random(7)
        List(60) { Triple(rng.nextFloat(), rng.nextFloat(), 0.5f + rng.nextFloat() * 1.4f) }
    }

    // Actor (unlike Table/WidgetGroup) doesn't implement Layout, so it has no setFillParent.
    // Keep this actor's bounds in sync with its stage every frame instead.
    override fun act(delta: Float) {
        super.act(delta)
        stage?.let {
            setSize(it.width, it.height)
            setPosition(0f, 0f)
        }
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
        sr.rect(x, y, w, h, Palette.DeepShadow, Palette.DeepShadow, Palette.DeepSeaBlue, Palette.DeepSeaBlue)
        for ((xFrac, yFrac, r) in specks) {
            sr.color = Palette.StarWhite.withAlpha(0.05f)
            sr.circle(x + w * xFrac, y + h * yFrac, r, 8)
        }
        sr.end()

        batch.begin()
    }
}
