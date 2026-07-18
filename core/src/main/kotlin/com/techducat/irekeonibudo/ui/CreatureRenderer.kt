package com.techducat.irekeonibudo.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.glutils.FrameBuffer
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.Disposable
import kotlin.random.Random

/**
 * Creature silhouettes -- the LibGDX counterpart to CreatureCanvas in the original app's
 * SceneCanvas.kt. Baked once per creature id into a transparent-background [Texture] with the
 * same [ShapeRenderer]-into-[FrameBuffer] technique as [SceneRenderer], so EncounterScreen can
 * layer a creature over its backdrop with a plain SpriteBatch draw every frame.
 */
object CreatureRenderer : Disposable {

    const val CANVAS_W = 360
    const val CANVAS_H = 300

    private val cache = HashMap<String, Texture>()
    private var shapeRenderer: ShapeRenderer? = null

    fun textureFor(creatureId: String): Texture = cache.getOrPut(creatureId) { bake(creatureId) }

    private fun renderer(): ShapeRenderer = shapeRenderer ?: ShapeRenderer().also { shapeRenderer = it }

    private fun bake(creatureId: String): Texture {
        val fbo = FrameBuffer(Pixmap.Format.RGBA8888, CANVAS_W, CANVAS_H, false)
        val sr = renderer()
        val rng = Random(creatureId.hashCode().toLong())

        fbo.begin()
        Gdx.gl.glClearColor(0f, 0f, 0f, 0f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        sr.projectionMatrix.setToOrtho2D(0f, 0f, CANVAS_W.toFloat(), CANVAS_H.toFloat())

        sr.begin(ShapeRenderer.ShapeType.Filled)
        when (creatureId) {
            "guard_shark" -> drawShark(sr, rng)
            "arogidigba" -> drawSeaQueen(sr, rng)
            "flying_python" -> drawWingedSerpent(sr, rng)
            else -> drawGenericSerpent(sr, rng)
        }
        sr.end()

        val pixmap = ScreenUtils.getFrameBufferPixmap(0, 0, CANVAS_W, CANVAS_H)
        fbo.end()
        val tex = Texture(pixmap)
        pixmap.dispose()
        fbo.dispose()
        return tex
    }

    private fun drawShark(sr: ShapeRenderer, rng: Random) {
        val cx = CANVAS_W * 0.5f
        val cy = CANVAS_H * 0.55f
        sr.color = Palette.MoonSilver.withAlpha(0.3f)
        sr.circle(cx, cy, 130f, 40)
        sr.color = Palette.DeepShadow
        // Body (elongated ellipse via stacked circles)
        for (i in -6..6) {
            val t = i / 6f
            val r = 46f * (1f - t * t * 0.6f)
            sr.circle(cx + t * 110f, cy - t * 8f, r, 24)
        }
        // Dorsal fin
        sr.triangle(cx - 10f, cy + 30f, cx + 22f, cy + 30f, cx + 4f, cy + 95f)
        // Tail fin
        sr.triangle(cx - 150f, cy - 5f, cx - 110f, cy + 40f, cx - 108f, cy - 45f)
        // Eye
        sr.color = Palette.BloodRed
        sr.circle(cx + 95f, cy + 10f, 5f, 12)
    }

    private fun drawSeaQueen(sr: ShapeRenderer, rng: Random) {
        val cx = CANVAS_W * 0.5f
        val cy = CANVAS_H * 0.4f
        sr.color = Palette.SpiritViolet.withAlpha(0.35f)
        sr.circle(cx, cy + 40f, 150f, 40)
        sr.color = Palette.DeepShadow
        // Robed body
        sr.triangle(cx - 70f, cy - 120f, cx + 70f, cy - 120f, cx, cy + 60f)
        sr.circle(cx, cy + 60f, 46f, 30) // head/shoulders
        // Crown
        sr.color = Palette.EmberGold
        sr.rect(cx - 30f, cy + 95f, 60f, 12f)
        sr.triangle(cx - 30f, cy + 107f, cx - 14f, cy + 107f, cx - 22f, cy + 128f)
        sr.triangle(cx - 8f, cy + 107f, cx + 8f, cy + 107f, cx, cy + 134f)
        sr.triangle(cx + 14f, cy + 107f, cx + 30f, cy + 107f, cx + 22f, cy + 128f)
        // Trailing kelp-like sleeves
        sr.color = Palette.KelpGreen.withAlpha(0.8f)
        for (i in -1..1 step 2) {
            sr.triangle(cx + i * 55f, cy + 20f, cx + i * 90f, cy - 10f, cx + i * 60f, cy - 70f)
        }
    }

    private fun drawWingedSerpent(sr: ShapeRenderer, rng: Random) {
        val cx = CANVAS_W * 0.5f
        val cy = CANVAS_H * 0.5f
        sr.color = Palette.ScaleGreen.withAlpha(0.3f)
        sr.circle(cx, cy, 140f, 40)
        sr.color = Palette.DeepShadow
        // Sinuous body via a chain of circles along a sine path
        for (i in 0..16) {
            val t = i / 16f
            val x = cx - 130f + t * 260f
            val y = cy + kotlin.math.sin(t * Math.PI.toFloat() * 2.2f) * 40f
            val r = 20f - kotlin.math.abs(t - 0.5f) * 16f
            sr.circle(x, y, r.coerceAtLeast(6f), 16)
        }
        // Wings
        sr.color = Palette.ScaleGreen.withAlpha(0.85f)
        sr.triangle(cx - 20f, cy + 10f, cx - 130f, cy + 90f, cx - 40f, cy - 40f)
        sr.triangle(cx + 20f, cy + 10f, cx + 130f, cy + 90f, cx + 40f, cy - 40f)
        // Head
        sr.color = Palette.DeepShadow
        sr.circle(cx + 128f, cy + kotlin.math.sin(1.1f * Math.PI.toFloat() * 2.2f) * 40f, 16f, 16)
        sr.color = Palette.BloodRed
        sr.circle(cx + 134f, cy + kotlin.math.sin(1.1f * Math.PI.toFloat() * 2.2f) * 40f + 4f, 3f, 8)
    }

    private fun drawGenericSerpent(sr: ShapeRenderer, rng: Random) {
        val cx = CANVAS_W * 0.5f
        val cy = CANVAS_H * 0.5f
        sr.color = Palette.DeepShadow
        for (i in 0..14) {
            val t = i / 14f
            val x = cx - 120f + t * 240f
            val y = cy + kotlin.math.sin(t * Math.PI.toFloat() * 2f) * 30f
            sr.circle(x, y, 16f, 14)
        }
    }

    override fun dispose() {
        cache.values.forEach { it.dispose() }
        cache.clear()
        shapeRenderer?.dispose()
        shapeRenderer = null
    }
}
