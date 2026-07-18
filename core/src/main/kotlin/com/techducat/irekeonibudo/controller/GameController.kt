package com.techducat.irekeonibudo.controller

import com.techducat.irekeonibudo.data.Charm
import com.techducat.irekeonibudo.data.Choice
import com.techducat.irekeonibudo.data.DodgeDirection
import com.techducat.irekeonibudo.data.DuelOutcome
import com.techducat.irekeonibudo.data.DuelState
import com.techducat.irekeonibudo.data.GameRepository
import com.techducat.irekeonibudo.data.GameState
import com.techducat.irekeonibudo.data.Player
import com.techducat.irekeonibudo.data.Screen
import com.techducat.irekeonibudo.data.Stat
import com.techducat.irekeonibudo.data.StatEffect
import com.techducat.irekeonibudo.data.StoryData
import com.techducat.irekeonibudo.engine.DuelEngine
import com.techducat.irekeonibudo.engine.DuelResult
import kotlin.random.Random

/**
 * Owns the single source of truth for the running game, exactly as GameViewModel did on Android.
 *
 * The Compose original used a StateFlow so the UI would recompose reactively; LibGDX screens
 * instead simply re-read `state` on every render() call (LibGDX already redraws every frame), so
 * no observable/StateFlow wrapper is needed — but the notion of "one state object owning the
 * whole game" is preserved verbatim, and an optional [onStateChanged] hook is offered for any
 * caller that wants to react to a screen transition (e.g. IrekeOnibudoGame swapping Screens).
 */
class GameController(private val repository: GameRepository) {

    var state: GameState = GameState()
        private set

    /** Fired any time [state] is replaced, mainly so IrekeOnibudoGame can swap the active LibGDX Screen. */
    var onStateChanged: ((GameState) -> Unit)? = null

    private val random = Random(System.currentTimeMillis())

    companion object {
        /** Oogun cost to invoke a charm mid-duel — mirrors DuelEngine.CHARM_OOGUN_COST. */
        const val CHARM_OOGUN_COST = DuelEngine.CHARM_OOGUN_COST
    }

    /** True if [charm] can currently be invoked (enough oogun; cooldowns/turn gates live in DuelEngine). */
    fun canAffordCharm(charm: Charm, player: Player): Boolean =
        charm != Charm.ADEORUN_TOKEN && (charm == Charm.HEALING_LEAF || player.oogun >= CHARM_OOGUN_COST)

    fun startNewGame() {
        val player = Player()
        setState(
            GameState(
                screen = Screen.STORY,
                player = player,
                currentNode = StoryData.nodes.getValue(player.currentNodeId)
            )
        )
    }

    fun continueGame() {
        val loaded = repository.load() ?: return startNewGame()
        val node = StoryData.nodes[loaded.currentNodeId] ?: StoryData.nodes.getValue(StoryData.START_NODE)
        setState(
            state.copy(
                screen = when {
                    node.isEnding -> Screen.ENDING
                    node.encounterId != null -> Screen.ENCOUNTER
                    else -> Screen.STORY
                },
                player = loaded,
                currentNode = node,
                activeEncounter = node.encounterId?.let { encounterId -> startDuel(encounterId, loaded) }
            )
        )
    }

    fun hasSave(): Boolean = repository.hasSave()

    /** Persists progress mid-story. Endings call [clearSave] instead — a finished run isn't resumable. */
    fun saveGame() {
        repository.save(state.player)
    }

    private fun clearSave() {
        repository.deleteSave()
    }

    /** Apply a story choice: run stat effects, grant flags, move to the next node. */
    fun choose(choice: Choice) {
        val current = state
        var player = current.player
        for (effect in choice.effects) player = applyEffect(player, effect)
        choice.setsFlag?.let { flag -> player = player.copy(flags = player.flags + flag) }

        val nextNode = StoryData.nodes.getValue(choice.nextNodeId)
        player = player.copy(
            currentNodeId = nextNode.id,
            visitedNodes = player.visitedNodes + nextNode.id
        )
        nextNode.grantsCharm?.let { charm ->
            if (charm !in player.charms) player = player.copy(charms = player.charms + charm)
        }

        val enteringEncounter = nextNode.encounterId != null
        setState(
            current.copy(
                player = player,
                currentNode = nextNode,
                screen = when {
                    enteringEncounter -> Screen.ENCOUNTER
                    nextNode.isEnding -> Screen.ENDING
                    else -> Screen.STORY
                },
                activeEncounter = if (enteringEncounter) startDuel(nextNode.encounterId!!, player) else null
            )
        )
        when {
            nextNode.isEnding -> clearSave()
            !enteringEncounter -> saveGame()
        }
    }

    /**
     * Starts a duel, pre-scouting the weak point when the player has already spotted it in the
     * story (e.g. the python's throat-seam scene) so a prior narrative choice keeps paying off
     * in the fight itself, same as it did under the old turn-based encounter system.
     */
    private fun startDuel(encounterId: String, player: Player): DuelState {
        val duel = DuelEngine.start(StoryData.creatures.getValue(encounterId), random)
        val preScouted = encounterId == "flying_python" && "spotted_python_weakness" in player.flags
        return if (preScouted) duel.copy(weakPointFound = true) else duel
    }

    // --- Real-time duel ---
    // Every function below just delegates to DuelEngine (pure logic) and applies the
    // resulting (DuelState, Player) pair, then checks whether the duel just resolved.

    /** Called every frame from EncounterScreen's render()/game loop. */
    fun duelTick(deltaMs: Long) = applyDuel { duel, player -> DuelEngine.tick(duel, player, deltaMs, random) }

    fun duelDodge(direction: DodgeDirection) = applyDuel { duel, player ->
        DuelResult(DuelEngine.dodge(duel, direction), player)
    }

    fun duelBlockStart() = applyDuel { duel, player -> DuelResult(DuelEngine.blockStart(duel), player) }

    fun duelBlockEnd() = applyDuel { duel, player -> DuelResult(DuelEngine.blockEnd(duel), player) }

    fun duelAttack() = applyDuel { duel, player -> DuelResult(DuelEngine.attack(duel), player) }

    fun duelUseCharm(charm: Charm) = applyDuel { duel, player -> DuelEngine.useCharm(duel, player, charm, random) }

    fun duelFlee() = applyDuel { duel, player -> DuelEngine.flee(duel, player, random) }

    /** Runs an engine call against the current duel/player, commits the result, then resolves outcomes. */
    private inline fun applyDuel(action: (DuelState, Player) -> DuelResult) {
        val current = state
        val duel = current.activeEncounter ?: return
        val result = action(duel, current.player)
        setState(current.copy(player = result.player, activeEncounter = result.state), notify = result.state.outcome == null)

        when (result.state.outcome) {
            DuelOutcome.VICTORY -> advanceTo(result.state.creature.victoryNodeId)
            DuelOutcome.DEFEAT -> advanceTo(result.state.creature.defeatNodeId)
            DuelOutcome.FLED -> advanceTo(result.state.creature.fleeNodeId)
            null -> Unit
        }
    }

    private fun advanceTo(nodeId: String) {
        val current = state
        val node = StoryData.nodes.getValue(nodeId)
        var player = current.player.copy(
            currentNodeId = node.id,
            visitedNodes = current.player.visitedNodes + node.id
        )
        node.grantsCharm?.let { charm ->
            if (charm !in player.charms) player = player.copy(charms = player.charms + charm)
        }
        setState(
            current.copy(
                player = player,
                currentNode = node,
                activeEncounter = null,
                screen = if (node.isEnding) Screen.ENDING else Screen.STORY
            )
        )
        if (node.isEnding) clearSave() else saveGame()
    }

    private fun applyEffect(player: Player, effect: StatEffect): Player = when (effect.stat) {
        Stat.IGBOYA -> player.clampedCopy(igboya = player.igboya + effect.delta)
        Stat.OOGUN -> player.clampedCopy(oogun = player.oogun + effect.delta)
        Stat.ILERA -> player.clampedCopy(ilera = player.ilera + effect.delta)
    }

    fun toggleInventory(show: Boolean) {
        val current = state
        if (current.screen == Screen.INVENTORY && !show) {
            setState(current.copy(screen = if (current.activeEncounter != null) Screen.ENCOUNTER else Screen.STORY))
        } else if (show) {
            setState(current.copy(screen = Screen.INVENTORY))
        }
    }

    /** Updates state and, unless [notify] is false (used for per-frame duel ticks), fires [onStateChanged]. */
    private fun setState(newState: GameState, notify: Boolean = true) {
        val screenChanged = newState.screen != state.screen
        state = newState
        if (notify || screenChanged) onStateChanged?.invoke(state)
    }
}
