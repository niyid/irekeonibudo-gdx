package com.techducat.irekeonibudo.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.ScreenViewport
import com.techducat.irekeonibudo.IrekeOnibudoGame
import com.techducat.irekeonibudo.data.Strings
import com.techducat.irekeonibudo.ui.Palette
import com.techducat.irekeonibudo.ui.withAlpha
import com.techducat.irekeonibudo.ui.widgets.AppBackgroundActor
import com.techducat.irekeonibudo.ui.widgets.BorderedTable
import com.techducat.irekeonibudo.ui.widgets.OutlinedButtonWidget
import com.techducat.irekeonibudo.ui.widgets.PlayerStatusBarWidget

/** LibGDX port of ui/screens/InventoryScreen.kt: the charms the player has gathered so far. */
class InventoryScreen(private val game: IrekeOnibudoGame) : Screen {

    private val stage = Stage(ScreenViewport())
    private val statusBar = PlayerStatusBarWidget(game.skin)
    private val listTable = Table()

    init {
        stage.addActor(AppBackgroundActor().apply { setFillParent(true) })
        val root = Table().apply { setFillParent(true) }
        stage.addActor(root)

        root.add(statusBar).growX().row()
        root.add(Label(Strings.INVENTORY_HEADING, game.skin.skin, "headlineMedium"))
            .padLeft(20f).padTop(12f).padBottom(12f).left().row()

        val player = game.controller.state.player
        if (player.charms.isEmpty()) {
            root.add(Label(Strings.INVENTORY_EMPTY_STATE, game.skin.skin, "bodyLarge").apply { wrap = true })
                .growX().padLeft(20f).padRight(20f).left().row()
        } else {
            for (charm in player.charms) {
                val card = BorderedTable(
                    fillColor = Palette.MidSeaTeal.withAlpha(0.7f),
                    borderColor = Palette.EmberGold.withAlpha(0.4f),
                    cornerRadius = 14f
                )
                card.pad(16f)
                card.add(CharmTokenActor()).size(28f).padRight(14f)
                val textCol = Table()
                textCol.add(Label(charm.displayName, game.skin.skin, "titleLarge")).left().row()
                textCol.add(Label(charm.description, game.skin.skin, "bodyMedium").apply { wrap = true }).growX().left()
                card.add(textCol).growX()
                listTable.add(card).growX().padBottom(10f).row()
            }
        }

        val scrollPane = ScrollPane(listTable).apply {
            setScrollingDisabled(true, false)
            setFadeScrollBars(false)
        }
        root.add(scrollPane).grow().padLeft(20f).padRight(20f).row()

        val backBtn = OutlinedButtonWidget(game.skin, Strings.ACTION_BACK) {
            game.controller.toggleInventory(false)
        }
        root.add(backBtn).growX().pad(20f)
    }

    override fun show() {
        Gdx.input.inputProcessor = stage
    }

    override fun render(delta: Float) {
        statusBar.update(game.controller.state.player)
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

/** A small glowing charm token standing in for an icon/asset, mirroring the Compose original. */
private class CharmTokenActor : Actor() {
    private val shapeRenderer = ShapeRenderer()

    override fun draw(batch: Batch, parentAlpha: Float) {
        val cx = x + width / 2f
        val cy = y + height / 2f
        val r = width / 2f
        batch.end()
        val sr = shapeRenderer
        sr.projectionMatrix = batch.projectionMatrix
        sr.transformMatrix = batch.transformMatrix
        sr.begin(ShapeRenderer.ShapeType.Filled)
        for (i in 4 downTo 1) {
            val frac = i / 4f
            sr.color = Palette.EmberGold.withAlpha((1f - frac) * 0.9f)
            sr.circle(cx, cy, r * 1.6f * frac, 20)
        }
        sr.color = Palette.EmberGold.withAlpha(0.85f)
        sr.circle(cx, cy, r * 0.55f, 20)
        sr.end()
        sr.begin(ShapeRenderer.ShapeType.Line)
        sr.color = Palette.EmberGold.withAlpha(0.35f)
        sr.circle(cx, cy, r * 0.9f, 20)
        sr.end()
        batch.begin()
    }
}
