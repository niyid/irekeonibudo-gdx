package com.techducat.irekeonibudo.ui

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.glutils.FrameBuffer
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.MathUtils
import com.badlogic.gdx.utils.Disposable
import com.techducat.irekeonibudo.data.SceneType
import kotlin.random.Random

/**
 * Procedural illustration renderer -- the LibGDX counterpart to the original app's
 * ui/components/SceneCanvas.kt (a hand-drawn Compose Canvas illustration system with zero image
 * assets). Rather than replaying Compose's DrawScope calls one-for-one, each scene is baked once
 * into an offscreen [FrameBuffer] using [ShapeRenderer] (gradient sky bands, glows, silhouettes),
 * and the result is cached as a plain [Texture] that screens just blit through SpriteBatch --
 * keeping the "no bundled art assets, everything drawn at runtime" spirit of the original while
 * fitting LibGDX's batch/shape-renderer render model.
 *
 * A fixed logical canvas size keeps every scene visually consistent; callers stretch the resulting
 * texture into whatever illustration-frame size the layout needs (matching how the Compose version
 * filled whatever Modifier.fillMaxWidth().aspectRatio() box it was placed in).
 */
object SceneRenderer : Disposable {

    const val CANVAS_W = 720
    const val CANVAS_H = 405

    private val cache = HashMap<SceneType, Texture>()
    private var shapeRenderer: ShapeRenderer? = null

    fun textureFor(scene: SceneType): Texture = cache.getOrPut(scene) { bake(scene) }

    private fun renderer(): ShapeRenderer = shapeRenderer ?: ShapeRenderer().also { shapeRenderer = it }

    private fun bake(scene: SceneType): Texture {
        val fbo = FrameBuffer(com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888, CANVAS_W, CANVAS_H, false)
        val sr = renderer()
        val rng = Random(scene.ordinal * 7919L + 11)

        fbo.begin()
        Gdx.gl.glClearColor(0f, 0f, 0f, 0f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        sr.projectionMatrix.setToOrtho2D(0f, 0f, CANVAS_W.toFloat(), CANVAS_H.toFloat())

        sr.begin(ShapeRenderer.ShapeType.Filled)
        drawSkyGradient(sr, scene)
        when (scene) {
            SceneType.VILLAGE -> drawTown(sr, rng)
            SceneType.FOREST_PATH -> drawMountainTrail(sr, rng)
            SceneType.RIVER -> drawOpenWater(sr, rng)
            SceneType.CAVE -> drawHollow(sr, rng)
            SceneType.SPIRIT_COURT -> drawCourt(sr, rng)
            SceneType.VICTORY -> drawVictory(sr, rng)
            SceneType.DEATH -> drawDeath(sr, rng)
        }
        drawVignette(sr)
        sr.end()

        val pixmap = com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixmap(0, 0, CANVAS_W, CANVAS_H)
        fbo.end()

        val tex = Texture(pixmap)
        pixmap.dispose()
        fbo.dispose()
        return tex
    }

    // --- Shared atmosphere ---

    private fun drawSkyGradient(sr: ShapeRenderer, scene: SceneType) {
        val (top, bottom) = when (scene) {
            SceneType.VILLAGE -> Palette.MidSeaTeal to Palette.DeepSeaBlue
            SceneType.FOREST_PATH -> Palette.DeepCurrentBlue to Palette.DeepShadow
            SceneType.RIVER -> Palette.SeaFoamTeal to Palette.DeepSeaBlue
            SceneType.CAVE -> Palette.DeepShadow to Color.BLACK
            SceneType.SPIRIT_COURT -> Palette.SpiritViolet.withAlpha(1f) to Palette.DeepShadow
            SceneType.VICTORY -> Palette.EmberGold.withAlpha(1f) to Palette.DeepSeaBlue
            SceneType.DEATH -> Palette.BloodRed.withAlpha(0.6f) to Color.BLACK
        }
        sr.rect(
            0f, 0f, CANVAS_W.toFloat(), CANVAS_H.toFloat(),
            bottom, bottom, top, top
        )
    }

    private fun glow(sr: ShapeRenderer, cx: Float, cy: Float, radius: Float, color: Color, rings: Int = 6) {
        for (i in rings downTo 1) {
            val frac = i / rings.toFloat()
            val c = color.withAlpha(color.a * (1f - frac) * 0.5f)
            sr.color = c
            sr.circle(cx, cy, radius * frac, 40)
        }
    }

    private fun drawVignette(sr: ShapeRenderer) {
        val c = Color(0f, 0f, 0f, 0.35f)
        val edge = 60f
        sr.color = c
        sr.rect(0f, 0f, CANVAS_W.toFloat(), edge)
        sr.rect(0f, CANVAS_H - edge, CANVAS_W.toFloat(), edge)
        sr.rect(0f, 0f, edge, CANVAS_H.toFloat())
        sr.rect(CANVAS_W - edge, 0f, edge, CANVAS_H.toFloat())
    }

    private fun stars(sr: ShapeRenderer, rng: Random, count: Int, bandTop: Float = 0f, bandBottom: Float = 0.55f) {
        repeat(count) {
            val x = rng.nextFloat() * CANVAS_W
            val y = CANVAS_H * (bandTop + rng.nextFloat() * (bandBottom - bandTop))
            val r = 0.6f + rng.nextFloat() * 1.4f
            sr.color = Palette.StarWhite.withAlpha(0.35f + rng.nextFloat() * 0.4f)
            sr.circle(x, y, r, 10)
        }
    }

    private fun cloud(sr: ShapeRenderer, cx: Float, cy: Float, scale: Float, color: Color, alpha: Float) {
        sr.color = color.withAlpha(alpha)
        sr.circle(cx, cy, 22f * scale, 24)
        sr.circle(cx + 20f * scale, cy + 6f * scale, 16f * scale, 24)
        sr.circle(cx - 22f * scale, cy + 4f * scale, 15f * scale, 24)
        sr.circle(cx + 5f * scale, cy - 6f * scale, 18f * scale, 24)
    }

    private fun frondSilhouette(sr: ShapeRenderer, x: Float, baseY: Float, height: Float, color: Color) {
        sr.color = color
        // Trunk
        sr.rectLine(x, baseY, x + 3f, baseY + height * 0.65f, 4f)
        // Fronds fan out from the crown
        val crownX = x + 2f
        val crownY = baseY + height * 0.65f
        for (i in -2..2) {
            val angle = 90f + i * 22f
            val len = height * (0.4f - kotlin.math.abs(i) * 0.05f)
            val rad = angle * MathUtils.degreesToRadians
            val tipX = crownX + kotlin.math.cos(rad) * len
            val tipY = crownY + kotlin.math.sin(rad) * len
            sr.triangle(
                crownX - 2f, crownY, crownX + 2f, crownY,
                tipX, tipY
            )
        }
    }

    private fun hutSilhouette(sr: ShapeRenderer, x: Float, baseY: Float, w: Float, h: Float) {
        sr.color = Palette.DeepShadow.withAlpha(0.9f)
        sr.rect(x, baseY, w, h * 0.55f)
        sr.triangle(x - w * 0.12f, baseY + h * 0.55f, x + w + w * 0.12f, baseY + h * 0.55f, x + w / 2f, baseY + h)
        sr.color = Palette.EmberOrange.withAlpha(0.55f)
        sr.rect(x + w * 0.4f, baseY, w * 0.2f, h * 0.22f)
    }

    // --- Per-scene silhouettes ---

    private fun drawTown(sr: ShapeRenderer, rng: Random) {
        drawSun(sr, CANVAS_W * 0.78f, CANVAS_H * 0.22f, 34f, Palette.EmberGold)
        for (i in 0..3) cloud(sr, CANVAS_W * (0.15f + i * 0.22f), CANVAS_H * 0.16f, 1f + rng.nextFloat() * 0.4f, Palette.MoonSilver, 0.18f)
        val baseY = CANVAS_H * 0.18f
        for (i in 0..3) frondSilhouette(sr, CANVAS_W * (0.08f + i * 0.28f), baseY, CANVAS_H * 0.42f, Palette.KelpGreen.withAlpha(0.8f))
        hutSilhouette(sr, CANVAS_W * 0.32f, CANVAS_H * 0.06f, CANVAS_W * 0.16f, CANVAS_H * 0.22f)
        hutSilhouette(sr, CANVAS_W * 0.55f, CANVAS_H * 0.06f, CANVAS_W * 0.14f, CANVAS_H * 0.18f)
        // Ground band
        sr.color = Palette.DeepShadow
        sr.rect(0f, 0f, CANVAS_W.toFloat(), CANVAS_H * 0.06f)
    }

    private fun drawMountainTrail(sr: ShapeRenderer, rng: Random) {
        stars(sr, rng, 40, 0f, 0.4f)
        drawMoon(sr, CANVAS_W * 0.24f, CANVAS_H * 0.78f, 26f)
        // Layered mountain ridges, back to front
        val ridgeColors = listOf(Palette.DeepCurrentBlue.withAlpha(0.55f), Palette.MidSeaTeal.withAlpha(0.75f), Palette.DeepShadow)
        for ((i, color) in ridgeColors.withIndex()) {
            val baseY = CANVAS_H * (0.1f + i * 0.08f)
            sr.color = color
            val segs = 5
            var x = -20f
            val segW = (CANVAS_W + 40f) / segs
            for (s in 0 until segs) {
                val peakH = CANVAS_H * (0.22f - i * 0.03f) * (0.6f + rng.nextFloat() * 0.8f)
                sr.triangle(x, baseY, x + segW, baseY, x + segW / 2f, baseY + peakH)
                sr.triangle(x + segW / 2f, baseY, x + segW * 1.5f, baseY, x + segW, baseY + peakH * 0.8f)
                x += segW
            }
        }
    }

    private fun drawOpenWater(sr: ShapeRenderer, rng: Random) {
        drawSun(sr, CANVAS_W * 0.7f, CANVAS_H * 0.75f, 40f, Palette.EmberGold)
        for (i in 0..2) cloud(sr, CANVAS_W * (0.1f + i * 0.3f), CANVAS_H * 0.82f, 1.2f, Palette.StarWhite, 0.15f)
        // Rolling waves as stacked wavy bands (approximated with overlapping circles)
        val waveBands = 5
        for (b in 0 until waveBands) {
            val y = CANVAS_H * (0.05f + b * 0.05f)
            val amp = 8f + b * 2f
            val alpha = 0.25f + b * 0.08f
            sr.color = Palette.SeaFoamTeal.withAlpha(alpha)
            var x = 0f
            while (x < CANVAS_W) {
                val wobble = kotlin.math.sin((x / 40f) + b) * amp
                sr.circle(x, y + wobble, 10f + amp * 0.4f, 16)
                x += 26f
            }
        }
        // Distant ship silhouette + wreck mast
        sr.color = Palette.DeepShadow.withAlpha(0.85f)
        sr.rectLine(CANVAS_W * 0.42f, CANVAS_H * 0.16f, CANVAS_W * 0.42f, CANVAS_H * 0.32f, 3f)
        sr.triangle(
            CANVAS_W * 0.42f, CANVAS_H * 0.30f,
            CANVAS_W * 0.42f, CANVAS_H * 0.18f,
            CANVAS_W * 0.50f, CANVAS_H * 0.24f
        )
    }

    private fun drawHollow(sr: ShapeRenderer, rng: Random) {
        // Warm inner glow like light from within a hole in the ground
        glow(sr, CANVAS_W * 0.5f, CANVAS_H * 0.35f, CANVAS_W * 0.32f, Palette.EmberGold.withAlpha(0.5f))
        // Cave mouth
        sr.color = Color.BLACK
        sr.circle(CANVAS_W * 0.5f, CANVAS_H * 0.28f, CANVAS_W * 0.18f, 48)
        // Stalactite silhouettes
        sr.color = Palette.DeepShadow
        for (i in 0..6) {
            val x = CANVAS_W * (0.05f + i * 0.15f)
            val h = CANVAS_H * (0.12f + rng.nextFloat() * 0.1f)
            sr.triangle(x - 8f, CANVAS_H.toFloat(), x + 8f, CANVAS_H.toFloat(), x, CANVAS_H - h)
        }
    }

    private fun drawCourt(sr: ShapeRenderer, rng: Random) {
        glow(sr, CANVAS_W * 0.5f, CANVAS_H * 0.55f, CANVAS_W * 0.35f, Palette.SpiritViolet.withAlpha(0.6f))
        // Pillars
        sr.color = Palette.MoonSilver.withAlpha(0.75f)
        for (i in 0..4) {
            val x = CANVAS_W * (0.1f + i * 0.2f)
            sr.rect(x, CANVAS_H * 0.05f, CANVAS_W * 0.03f, CANVAS_H * 0.55f)
        }
        // Arch
        sr.color = Palette.CoralPink.withAlpha(0.4f)
        sr.circle(CANVAS_W * 0.5f, CANVAS_H * 0.6f, CANVAS_W * 0.22f, 40)
        sr.color = Palette.SpiritViolet.withAlpha(1f)
        sr.circle(CANVAS_W * 0.5f, CANVAS_H * 0.6f, CANVAS_W * 0.17f, 40)
        stars(sr, rng, 20, 0f, 0.3f)
    }

    private fun drawVictory(sr: ShapeRenderer, rng: Random) {
        glow(sr, CANVAS_W * 0.5f, CANVAS_H * 0.5f, CANVAS_W * 0.4f, Palette.EmberGold.withAlpha(0.8f), rings = 10)
        // Radiant burst rays
        sr.color = Palette.EmberGold.withAlpha(0.35f)
        val rays = 14
        for (i in 0 until rays) {
            val angle = (360f / rays) * i * MathUtils.degreesToRadians
            val len = CANVAS_H * 0.6f
            val ex = CANVAS_W * 0.5f + kotlin.math.cos(angle) * len
            val ey = CANVAS_H * 0.5f + kotlin.math.sin(angle) * len
            sr.rectLine(CANVAS_W * 0.5f, CANVAS_H * 0.5f, ex, ey, 4f)
        }
        // Small crown silhouette
        sr.color = Palette.EmberGold
        val cx = CANVAS_W * 0.5f
        val cy = CANVAS_H * 0.42f
        sr.rect(cx - 30f, cy - 8f, 60f, 14f)
        sr.triangle(cx - 30f, cy + 6f, cx - 14f, cy + 6f, cx - 22f, cy + 24f)
        sr.triangle(cx - 8f, cy + 6f, cx + 8f, cy + 6f, cx, cy + 30f)
        sr.triangle(cx + 14f, cy + 6f, cx + 30f, cy + 6f, cx + 22f, cy + 24f)
    }

    private fun drawDeath(sr: ShapeRenderer, rng: Random) {
        glow(sr, CANVAS_W * 0.5f, CANVAS_H * 0.45f, CANVAS_W * 0.3f, Palette.BloodRed.withAlpha(0.5f))
        sr.color = Color.BLACK.cpy().apply { a = 0.6f }
        sr.rect(0f, 0f, CANVAS_W.toFloat(), CANVAS_H.toFloat())
        sr.color = Palette.BloodRed.withAlpha(0.5f)
        repeat(6) {
            val x0 = rng.nextFloat() * CANVAS_W
            val y0 = rng.nextFloat() * CANVAS_H
            val x1 = x0 + (rng.nextFloat() - 0.5f) * 120f
            val y1 = y0 + (rng.nextFloat() - 0.5f) * 120f
            sr.rectLine(x0, y0, x1, y1, 2f)
        }
    }

    private fun drawSun(sr: ShapeRenderer, cx: Float, cy: Float, r: Float, color: Color) {
        glow(sr, cx, cy, r * 2.6f, color, rings = 8)
        sr.color = color
        sr.circle(cx, cy, r, 48)
    }

    private fun drawMoon(sr: ShapeRenderer, cx: Float, cy: Float, r: Float) {
        glow(sr, cx, cy, r * 2.2f, Palette.MoonSilver.withAlpha(0.5f), rings = 6)
        sr.color = Palette.MoonSilver
        sr.circle(cx, cy, r, 40)
        sr.color = Palette.DeepSeaBlue.withAlpha(0.7f)
        sr.circle(cx + r * 0.4f, cy - r * 0.15f, r * 0.85f, 40)
    }

    override fun dispose() {
        cache.values.forEach { it.dispose() }
        cache.clear()
        shapeRenderer?.dispose()
        shapeRenderer = null
    }
}
