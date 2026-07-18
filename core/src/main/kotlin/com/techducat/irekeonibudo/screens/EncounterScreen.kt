package com.techducat.irekeonibudo.screens

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.Screen
import com.badlogic.gdx.graphics.g2d.Batch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.InputEvent
import com.badlogic.gdx.scenes.scene2d.InputListener
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.ScreenViewport
import com.techducat.irekeonibudo.IrekeOnibudoGame
import com.techducat.irekeonibudo.data.AttackType
import com.techducat.irekeonibudo.data.Charm
import com.techducat.irekeonibudo.data.CreaturePhase
import com.techducat.irekeonibudo.data.DodgeDirection
import com.techducat.irekeonibudo.data.DuelLogEvent
import com.techducat.irekeonibudo.data.DuelState
import com.techducat.irekeonibudo.data.PlayerActionState
import com.techducat.irekeonibudo.engine.DuelEngine
import com.techducat.irekeonibudo.data.Strings
import com.techducat.irekeonibudo.ui.CreatureRenderer
import com.techducat.irekeonibudo.ui.Palette
import com.techducat.irekeonibudo.ui.SceneRenderer
import com.techducat.irekeonibudo.ui.withAlpha
import com.techducat.irekeonibudo.ui.widgets.AppBackgroundActor
import com.techducat.irekeonibudo.ui.widgets.BorderedTable
import com.techducat.irekeonibudo.ui.widgets.IllustrationFrameWidget
import com.techducat.irekeonibudo.ui.widgets.OutlinedButtonWidget
import com.techducat.irekeonibudo.ui.widgets.PlayerStatusBarWidget
import com.techducat.irekeonibudo.ui.widgets.StatBarActor

/**
 * LibGDX port of ui/screens/EncounterScreen.kt: the real-time combat screen. Every render() frame
 * feeds the elapsed delta into [com.techducat.irekeonibudo.controller.GameController.duelTick],
 * exactly like the Compose original's `LaunchedEffect(duel.outcome) { withFrameNanos { ... } }`
 * loop -- LibGDX's own render loop plays that role natively, so no extra coroutine is needed.
 *
 * Touch input on the gesture surface below the illustration mirrors the original's raw pointer
 * gesture detector: a short tap attacks, a horizontal drag past a threshold dodges, and holding
 * past a short delay blocks -- unless the drag/hold thresholds were already claimed this touch.
 */
class EncounterScreen(private val game: IrekeOnibudoGame) : Screen {

    private val stage = Stage(ScreenViewport())
    private val statusBar = PlayerStatusBarWidget(game.skin)

    private val creatureNameLabel = Label("", game.skin.skin, "headlineMedium")
    private val creatureDescLabel = Label("", game.skin.skin, "bodyMedium").apply { wrap = true }
    private val creatureHealthBar = StatBarActor(Palette.BloodRed)
    private val logLabel = Label("", game.skin.skin, "bodySmall").apply { wrap = true }
    private val duelOverlay = DuelOverlayActor { game.controller.state.activeEncounter }

    private val charmRow = Table()
    private var charmButtonsBuilt = false

    private var lastLogSize = -1

    init {
        stage.addActor(AppBackgroundActor().apply { setFillParent(true) })
        val root = Table().apply { setFillParent(true) }
        stage.addActor(root)

        root.add(statusBar).growX().row()

        val body = Table().apply { pad(0f, 20f, 0f, 20f) }
        root.add(body).grow().row()

        val duel = game.controller.state.activeEncounter
        val illustration = IllustrationFrameWidget(game.skin, aspectRatio = 16f / 9f)
        illustration.setTexture(SceneRenderer.textureFor(game.controller.state.currentNode.scene))
        if (duel != null) {
            val creatureImage = com.badlogic.gdx.scenes.scene2d.ui.Image(
                com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable(
                    com.badlogic.gdx.graphics.g2d.TextureRegion(CreatureRenderer.textureFor(duel.creature.id))
                )
            )
            creatureImage.setScaling(com.badlogic.gdx.utils.Scaling.fit)
            illustration.addOverlay(creatureImage)
        }
        illustration.addOverlay(duelOverlay)
        body.add(illustration).growX().padTop(12f).row()

        body.add(creatureNameLabel).growX().padTop(14f).left().row()
        body.add(creatureDescLabel).growX().padTop(4f).padBottom(10f).left().row()
        body.add(creatureHealthBar).growX().height(10f).padBottom(10f).row()

        val logBox = BorderedTable(
            fillColor = Palette.DeepSeaBlue.withAlpha(0.55f),
            borderColor = Palette.BloodRed.withAlpha(0.18f),
            cornerRadius = 10f
        )
        logBox.pad(8f)
        logBox.add(logLabel).growX().top().left()
        body.add(logBox).growX().height(72f).padBottom(10f).row()

        val gestureSurface = GestureSurfaceTable(game)
        body.add(gestureSurface).growX().height(140f).padBottom(10f).row()

        body.add(charmRow).growX()

        duel?.let { creatureNameLabel.setText(it.creature.name); creatureDescLabel.setText(it.creature.description) }
    }

    private fun buildCharmRowIfNeeded() {
        if (charmButtonsBuilt) return
        val duel = game.controller.state.activeEncounter ?: return
        charmButtonsBuilt = true
        charmRow.clearChildren()

        val fleeBtn = OutlinedButtonWidget(game.skin, Strings.DUEL_FLEE) { game.controller.duelFlee() }
        charmRow.add(fleeBtn).growX().padRight(6f)

        for (charm in game.controller.state.player.charms) {
            if (charm == Charm.ADEORUN_TOKEN) continue
            val btn = OutlinedButtonWidget(game.skin, charm.displayName, textColor = Palette.SpiritViolet) {
                game.controller.duelUseCharm(charm)
            }
            btn.name = charm.name
            charmRow.add(btn).growX().padRight(6f)
        }
    }

    private fun refreshCharmAvailability() {
        val duel = game.controller.state.activeEncounter ?: return
        val player = game.controller.state.player
        for (actor in charmRow.children) {
            val btn = actor as? OutlinedButtonWidget ?: continue
            val charm = Charm.entries.find { it.name == btn.name } ?: continue
            val onCooldown = duel.elapsedMs < (duel.charmCooldowns[charm] ?: 0L)
            val costsOogun = charm != Charm.HEALING_LEAF && !(charm == Charm.INNER_EYE && duel.weakPointFound)
            val affordable = !costsOogun || player.oogun >= DuelEngine.CHARM_OOGUN_COST
            btn.setEnabled(affordable && !onCooldown)
        }
    }

    private fun refreshLog(duel: DuelState) {
        if (duel.roundLog.size == lastLogSize) return
        lastLogSize = duel.roundLog.size
        val name = duel.creature.name
        val text = duel.roundLog.takeLast(6).joinToString("\n") { duelLogText(it, name) }
        logLabel.setText(text)
    }

    override fun show() {
        Gdx.input.inputProcessor = stage
    }

    override fun render(delta: Float) {
        val deltaMs = (delta * 1000f).toLong().coerceAtMost(66L)
        val duel = game.controller.state.activeEncounter
        if (duel != null && duel.outcome == null) {
            game.controller.duelTick(deltaMs)
        }
        val updatedDuel = game.controller.state.activeEncounter
        if (updatedDuel != null) {
            buildCharmRowIfNeeded()
            creatureNameLabel.setText(updatedDuel.creature.name)
            creatureDescLabel.setText(updatedDuel.creature.description)
            creatureHealthBar.setValue(updatedDuel.creatureHealth, updatedDuel.creature.maxHealth)
            refreshLog(updatedDuel)
            refreshCharmAvailability()
        }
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

/**
 * Draws the real-time combat cues -- telegraph ring, vulnerability glow, strike flash, and the
 * player's dodge/block/attack marker -- layered over the creature illustration, mirroring the
 * original's `DuelOverlay` Canvas.
 */
private class DuelOverlayActor(private val stateProvider: () -> DuelState?) : Actor() {
    private val shapeRenderer = ShapeRenderer()
    private var flash = 0f
    private var lastPhase: CreaturePhase? = null
    private var playerOffset = 0f
    private var playerLunge = 0f

    override fun act(delta: Float) {
        super.act(delta)
        val duel = stateProvider() ?: return
        if (duel.creaturePhase == CreaturePhase.STRIKE && lastPhase != CreaturePhase.STRIKE) flash = 1f
        lastPhase = duel.creaturePhase
        flash = (flash - delta * 4.5f).coerceAtLeast(0f)

        val dodgeTarget = when {
            duel.playerAction == PlayerActionState.DODGE_STARTUP || duel.playerAction == PlayerActionState.DODGE_ACTIVE ->
                when (duel.playerDodgeDirection) { DodgeDirection.LEFT -> -1f; DodgeDirection.RIGHT -> 1f; null -> 0f }
            else -> 0f
        }
        playerOffset += (dodgeTarget - playerOffset) * (delta * 10f).coerceAtMost(1f)

        val lungeTarget = if (duel.playerAction == PlayerActionState.ATTACK_STARTUP || duel.playerAction == PlayerActionState.ATTACK_ACTIVE) 1f else 0f
        playerLunge += (lungeTarget - playerLunge) * (delta * 8f).coerceAtMost(1f)
    }

    override fun draw(batch: Batch, parentAlpha: Float) {
        val duel = stateProvider() ?: return
        val x = this.x; val y = this.y; val w = width; val h = height
        batch.end()
        val sr = shapeRenderer
        sr.projectionMatrix = batch.projectionMatrix
        sr.transformMatrix = batch.transformMatrix

        sr.begin(ShapeRenderer.ShapeType.Filled)

        if (duel.creaturePhase == CreaturePhase.TELEGRAPH && duel.telegraphType != null) {
            val color = telegraphColor(duel.telegraphType)
            val cx = x + w * 0.72f
            val cy = y + h * 0.62f
            sr.color = color.withAlpha(0.15f)
            sr.circle(cx, cy, w * 0.16f, 32)
        }

        if (duel.creatureIsVulnerable) {
            sr.color = Palette.EmberGold.withAlpha(0.18f)
            sr.circle(x + w * 0.72f, y + h * 0.60f, w * 0.2f, 32)
        }

        if (flash > 0f) {
            sr.color = Palette.BloodRed.withAlpha(flash * 0.25f)
            sr.rect(x, y, w, h)
        }

        val baseX = x + w * 0.22f
        val px = baseX + playerOffset * w * 0.12f + playerLunge * w * 0.1f
        val py = y + h * 0.2f
        val playerColor = when (duel.playerAction) {
            PlayerActionState.BLOCKING -> Palette.SpiritViolet
            PlayerActionState.STAGGERED -> Palette.BloodRed
            else -> Palette.BoneWhite
        }
        sr.color = playerColor.withAlpha(0.85f)
        sr.circle(px, py, w * 0.04f, 24)
        sr.end()

        if (duel.creaturePhase == CreaturePhase.TELEGRAPH && duel.telegraphType != null) {
            val progress = (duel.creaturePhaseElapsedMs.toFloat() / duel.creaturePhaseDurationMs.toFloat()).coerceIn(0f, 1f)
            val color = telegraphColor(duel.telegraphType)
            sr.begin(ShapeRenderer.ShapeType.Line)
            sr.color = color
            val cx = x + w * 0.72f
            val cy = y + h * 0.62f
            val segments = (64 * (1f - progress)).toInt().coerceAtLeast(0)
            for (i in 0 until segments) {
                val a0 = Math.toRadians((90.0 + i * (360.0 / 64.0)))
                val a1 = Math.toRadians((90.0 + (i + 1) * (360.0 / 64.0)))
                val r = w * 0.16f
                sr.line(
                    (cx + kotlin.math.cos(a0).toFloat() * r), (cy + kotlin.math.sin(a0).toFloat() * r),
                    (cx + kotlin.math.cos(a1).toFloat() * r), (cy + kotlin.math.sin(a1).toFloat() * r)
                )
            }
            sr.end()
        }

        if (duel.playerShielded) {
            sr.begin(ShapeRenderer.ShapeType.Line)
            sr.color = Palette.SpiritViolet.withAlpha(0.35f)
            sr.circle(px, py, w * 0.058f, 24)
            sr.end()
        }

        batch.begin()
    }

    private fun telegraphColor(type: AttackType?) = when (type) {
        AttackType.LEFT_SWING, AttackType.RIGHT_SWING -> Palette.EmberGold
        AttackType.OVERHEAD -> Palette.BloodRed
        AttackType.LUNGE -> Palette.SpiritViolet
        null -> Palette.BoneWhite
    }
}

/**
 * The gesture surface: swipe = dodge, hold = block, tap = attack. Mirrors the original's
 * `pointerInput { awaitEachGesture { ... } }` raw-gesture detector using a plain LibGDX
 * [InputListener] with the same thresholds (36dp drag, 220ms hold).
 */
private class GestureSurfaceTable(private val game: IrekeOnibudoGame) : BorderedTable(
    fillColor = Palette.MidSeaTeal.withAlpha(0.55f),
    borderColor = Palette.EmberGold.withAlpha(0.15f),
    cornerRadius = 14f
) {
    companion object {
        const val DRAG_THRESHOLD_PX = 36f
        const val HOLD_THRESHOLD_MS = 220L
    }

    private var downX = 0f
    private var downTimeMs = 0L
    private var blocking = false
    private var resolved = false

    init {
        val hint = Label(Strings.DUEL_GESTURE_HINT, game.skin.skin, "labelMedium")
        add(hint).center().expand()

        addListener(object : InputListener() {
            override fun touchDown(event: InputEvent?, x: Float, y: Float, pointer: Int, button: Int): Boolean {
                downX = x
                downTimeMs = System.currentTimeMillis()
                blocking = false
                resolved = false
                return true
            }

            override fun touchDragged(event: InputEvent?, x: Float, y: Float, pointer: Int) {
                if (resolved || blocking) return
                val dx = x - downX
                if (kotlin.math.abs(dx) > DRAG_THRESHOLD_PX) {
                    resolved = true
                    game.controller.duelDodge(if (dx < 0) DodgeDirection.LEFT else DodgeDirection.RIGHT)
                    return
                }
                if (System.currentTimeMillis() - downTimeMs > HOLD_THRESHOLD_MS) {
                    blocking = true
                    game.controller.duelBlockStart()
                }
            }

            override fun touchUp(event: InputEvent?, x: Float, y: Float, pointer: Int, button: Int) {
                if (!resolved) {
                    val heldMs = System.currentTimeMillis() - downTimeMs
                    if (blocking) game.controller.duelBlockEnd() else if (heldMs < HOLD_THRESHOLD_MS) game.controller.duelAttack()
                } else if (blocking) {
                    game.controller.duelBlockEnd()
                }
            }
        })
    }
}

/**
 * Resolves a structured [DuelLogEvent] into display text -- the LibGDX port of the original's
 * `duelLogText` composable, using Java/Kotlin's positional `String.format` against the same
 * format-string constants ported into [Strings].
 */
private fun duelLogText(event: DuelLogEvent, creatureName: String): String {
    val base = when (event) {
        is DuelLogEvent.CreatureSizesUp -> String.format(Strings.DUEL_LOG_CREATURE_SIZES_UP, creatureName)
        is DuelLogEvent.Telegraph -> when (event.type) {
            AttackType.LEFT_SWING -> String.format(Strings.DUEL_LOG_TELEGRAPH_LEFT_SWING, creatureName)
            AttackType.RIGHT_SWING -> String.format(Strings.DUEL_LOG_TELEGRAPH_RIGHT_SWING, creatureName)
            AttackType.OVERHEAD -> String.format(Strings.DUEL_LOG_TELEGRAPH_OVERHEAD, creatureName)
            AttackType.LUNGE -> String.format(Strings.DUEL_LOG_TELEGRAPH_LUNGE, creatureName)
        }
        is DuelLogEvent.PerfectDodge -> when (event.type) {
            AttackType.LEFT_SWING, AttackType.RIGHT_SWING -> String.format(Strings.DUEL_LOG_PERFECT_DODGE_SWING, creatureName)
            AttackType.LUNGE -> String.format(Strings.DUEL_LOG_PERFECT_DODGE_LUNGE, creatureName)
            AttackType.OVERHEAD -> String.format(Strings.DUEL_LOG_PERFECT_DODGE_OVERHEAD, creatureName)
        }
        is DuelLogEvent.BlockedHit -> String.format(Strings.DUEL_LOG_BLOCKED_HIT, creatureName, event.damage)
        is DuelLogEvent.PartialDodge -> String.format(Strings.DUEL_LOG_PARTIAL_DODGE, event.damage)
        is DuelLogEvent.PartialBlock -> String.format(Strings.DUEL_LOG_PARTIAL_BLOCK, event.damage)
        is DuelLogEvent.FlatFooted -> String.format(Strings.DUEL_LOG_FLAT_FOOTED, creatureName, event.damage)
        is DuelLogEvent.WrongRead -> String.format(Strings.DUEL_LOG_WRONG_READ, creatureName, event.damage)
        is DuelLogEvent.StrengthGivesOut -> Strings.DUEL_LOG_STRENGTH_GIVES_OUT
        is DuelLogEvent.StaggerHit -> String.format(Strings.DUEL_LOG_STAGGER_HIT, creatureName, event.damage)
        is DuelLogEvent.RecoverHit -> String.format(Strings.DUEL_LOG_RECOVER_HIT, creatureName, event.damage)
        is DuelLogEvent.NormalHit -> String.format(Strings.DUEL_LOG_NORMAL_HIT, creatureName, event.damage)
        is DuelLogEvent.FleeSuccess -> String.format(Strings.DUEL_LOG_FLEE_SUCCESS, creatureName)
        is DuelLogEvent.FleeBlocked -> String.format(Strings.DUEL_LOG_FLEE_BLOCKED, creatureName)
        is DuelLogEvent.LeafHeal -> String.format(Strings.DUEL_LOG_LEAF_HEAL, event.healed)
        is DuelLogEvent.SandShield -> Strings.DUEL_LOG_SAND_SHIELD
        is DuelLogEvent.EyeOpens -> String.format(Strings.DUEL_LOG_EYE_OPENS, creatureName)
        is DuelLogEvent.CowrieHit -> String.format(Strings.DUEL_LOG_COWRIE_HIT, event.damage)
        is DuelLogEvent.CowrieMiss -> Strings.DUEL_LOG_COWRIE_MISS
        is DuelLogEvent.None -> ""
    }
    val shielded = when (event) {
        is DuelLogEvent.BlockedHit -> event.shielded
        is DuelLogEvent.PartialDodge -> event.shielded
        is DuelLogEvent.PartialBlock -> event.shielded
        is DuelLogEvent.FlatFooted -> event.shielded
        is DuelLogEvent.WrongRead -> event.shielded
        else -> false
    }
    return if (shielded) base + Strings.DUEL_LOG_SHIELD_SOFTEN_SUFFIX else base
}
