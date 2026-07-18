package com.techducat.irekeonibudo.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Container
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.utils.Align
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.ScreenViewport
import com.techducat.irekeonibudo.IrekeOnibudoGame
import com.techducat.irekeonibudo.data.SceneType
import com.techducat.irekeonibudo.data.Strings
import com.techducat.irekeonibudo.ui.Palette
import com.techducat.irekeonibudo.ui.SceneRenderer
import com.techducat.irekeonibudo.ui.withAlpha
import com.techducat.irekeonibudo.ui.widgets.AppBackgroundActor
import com.techducat.irekeonibudo.ui.widgets.IllustrationFrameWidget
import com.techducat.irekeonibudo.ui.widgets.OutlinedButtonWidget
import com.techducat.irekeonibudo.ui.widgets.PrimaryButtonWidget
import kotlin.random.Random

/**
 * LibGDX port of ui/screens/TitleScreen.kt: the open-water title illustration with a slow rising
 * bubble overlay, the game's heading/tagline, and New Journey / Continue actions.
 */
class TitleScreen(private val game: IrekeOnibudoGame) : Screen {

    private val stage = Stage(ScreenViewport())
    private val root = Table().apply { setFillParent(true) }

    init {
        stage.addActor(AppBackgroundActor().apply { setFillParent(true) })
        stage.addActor(root)
        root.pad(24f)

        val illustration = IllustrationFrameWidget(game.skin, aspectRatio = 16f / 9f)
        illustration.setTexture(SceneRenderer.textureFor(SceneType.RIVER))
        illustration.addOverlay(BubbleOverlayActor())
        root.add(illustration).growX().padBottom(24f).row()

        val heading = Label(Strings.TITLE_SCREEN_HEADING, game.skin.skin, "headlineLarge").apply {
            setAlignment(Align.center)
            wrap = true
        }
        root.add(heading).growX().row()

        val divider = com.badlogic.gdx.scenes.scene2d.ui.Image(game.skin.tint(Palette.EmberGold.withAlpha(0.7f)))
        root.add(divider).width(56f).height(2f).padTop(10f).row()

        val tagline = Label(Strings.TITLE_SCREEN_TAGLINE, game.skin.skin, "tagline").apply {
            setAlignment(Align.center)
            wrap = true
        }
        root.add(tagline).growX().padTop(10f).padBottom(32f).row()

        val newGameBtn = PrimaryButtonWidget(game.skin, Strings.TITLE_SCREEN_NEW_JOURNEY) {
            game.controller.startNewGame()
        }
        root.add(newGameBtn).width(320f).padBottom(12f).row()

        if (game.controller.hasSave()) {
            val continueBtn = OutlinedButtonWidget(game.skin, Strings.TITLE_SCREEN_CONTINUE) {
                game.controller.continueGame()
            }
            root.add(continueBtn).width(320f).row()
        }
    }

    override fun show() {
        Gdx.input.inputProcessor = stage
    }

    override fun render(delta: Float) {
        ScreenUtils.clear(Palette.DeepSeaBlue, true)
        stage.act(delta)
        stage.draw()
    }

    override fun resize(width: Int, height: Int) {
        stage.viewport.update(width, height, true)
    }

    override fun pause() {}
    override fun resume() {}
    override fun hide() {}
    override fun dispose() {
        stage.dispose()
    }
}

/**
 * A handful of slow-rising bubbles drifting up over the title illustration -- purely decorative,
 * purely procedural, matching the original Compose `BubbleOverlay` (fixed seed = stable layout).
 */
private class BubbleOverlayActor : Actor() {
    private var phase = 0f
    private val bubbles: List<Triple<Float, Float, Float>> = run {
        val rng = Random(42)
        List(18) { Triple(rng.nextFloat(), rng.nextFloat(), 0.6f + rng.nextFloat() * 0.8f) }
    }
    private val shapeRenderer = ShapeRenderer()

    override fun act(delta: Float) {
        super.act(delta)
        phase = (phase + delta / 7f) % 1f
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        val x = this.x; val y = this.y; val w = width; val h = height
        batch.end()
        val sr = shapeRenderer
        sr.projectionMatrix = batch.projectionMatrix
        sr.transformMatrix = batch.transformMatrix
        sr.begin(ShapeRenderer.ShapeType.Filled)
        for ((xFrac, phaseOffset, sizeScale) in bubbles) {
            val t = (phase + phaseOffset) % 1f
            val by = y + h * (1f - t)
            val drift = kotlin.math.sin((t * 2 * Math.PI).toFloat()) * w * 0.02f
            val bx = (x + w * xFrac + drift).coerceIn(x, x + w)
            val alpha = kotlin.math.sin((t * Math.PI).toFloat()).coerceIn(0f, 1f)
            sr.color = Palette.BoneWhite.withAlpha(alpha * 0.55f)
            sr.circle(bx, by, 2.5f * sizeScale, 12)
        }
        sr.end()
        sr.begin(ShapeRenderer.ShapeType.Line)
        for ((xFrac, phaseOffset, sizeScale) in bubbles) {
            if (sizeScale <= 1.1f) continue
            val t = (phase + phaseOffset) % 1f
            val by = y + h * (1f - t)
            val drift = kotlin.math.sin((t * 2 * Math.PI).toFloat()) * w * 0.02f
            val bx = (x + w * xFrac + drift).coerceIn(x, x + w)
            val alpha = kotlin.math.sin((t * Math.PI).toFloat()).coerceIn(0f, 1f)
            sr.color = Palette.EmberGold.withAlpha(alpha * 0.25f)
            sr.circle(bx, by, 2.5f * sizeScale + 1.5f, 12)
        }
        sr.end()
        batch.begin()
    }
}
