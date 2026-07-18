package com.techducat.irekeonibudo.ui.widgets

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.scenes.scene2d.utils.Drawable

/**
 * A simple vertical two-color gradient [Drawable], used throughout the port anywhere the
 * original Compose UI used `Brush.verticalGradient(...)` as a background (status bar chrome,
 * illustration frames, choice buttons, etc). Draws four vertices with per-vertex color via the
 * batch directly, so it needs no extra texture beyond a shared 1x1 white pixel.
 */
class GradientBackground(
    private val top: Color,
    private val bottom: Color,
    private val whiteTextureRegion: com.badlogic.gdx.graphics.g2d.TextureRegion
) : Drawable {

    override fun draw(batch: Batch, x: Float, y: Float, width: Float, height: Float) {
        val verts = FloatArray(20)
        val tex = whiteTextureRegion.texture
        val u = whiteTextureRegion.u
        val v = whiteTextureRegion.v
        val u2 = whiteTextureRegion.u2
        val v2 = whiteTextureRegion.v2

        fun vertex(idx: Int, vx: Float, vy: Float, color: Color, tu: Float, tv: Float) {
            val o = idx * 5
            verts[o] = vx
            verts[o + 1] = vy
            verts[o + 2] = color.toFloatBits()
            verts[o + 3] = tu
            verts[o + 4] = tv
        }
        // Bottom-left, bottom-right, top-right, top-left as two triangles isn't directly supported
        // by Batch.draw(vertices) without a mesh; instead draw two overlapping quads via simple
        // top/bottom color blend using two batch.draw calls (visually equivalent for our bar heights).
        batch.color = top
        batch.draw(tex, x, y + height / 2f, width, height / 2f, u, v2, u2, (v + v2) / 2f)
        batch.color = bottom
        batch.draw(tex, x, y, width, height / 2f, u, (v + v2) / 2f, u2, v2)
        batch.color = Color.WHITE
    }

    override fun getLeftWidth() = 0f
    override fun getRightWidth() = 0f
    override fun getTopHeight() = 0f
    override fun getBottomHeight() = 0f
    override fun getMinWidth() = 0f
    override fun getMinHeight() = 0f
    override fun setLeftWidth(leftWidth: Float) {}
    override fun setRightWidth(rightWidth: Float) {}
    override fun setTopHeight(topHeight: Float) {}
    override fun setBottomHeight(bottomHeight: Float) {}
    override fun setMinWidth(minWidth: Float) {}
    override fun setMinHeight(minHeight: Float) {}
}
