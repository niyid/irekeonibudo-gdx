package com.techducat.irekeonibudo.data

import com.badlogic.gdx.Gdx

/**
 * Save/load, ported from the original app's Room/SQLite [GameRepository] to LibGDX's
 * [com.badlogic.gdx.Preferences] API — a simple key-value store that LibGDX backs with the
 * right platform mechanism itself (a properties file on desktop, SharedPreferences on Android,
 * localStorage on GWT/HTML, etc), so no per-platform storage code is needed here.
 *
 * Charms/visited-nodes/flags are stored as pipe-joined strings, mirroring the original schema,
 * to keep a single save slot trivial to read/write as one flat preferences file.
 */
class GameRepository {

    private val prefs by lazy { Gdx.app.getPreferences(PREFS_NAME) }

    fun save(player: Player, slot: Int = DEFAULT_SLOT) {
        val p = slotKey(slot)
        prefs.putString("$p.currentNodeId", player.currentNodeId)
        prefs.putInteger("$p.igboya", player.igboya)
        prefs.putInteger("$p.oogun", player.oogun)
        prefs.putInteger("$p.ilera", player.ilera)
        prefs.putString("$p.charms", player.charms.joinToString("|") { it.name })
        prefs.putString("$p.visitedNodes", player.visitedNodes.joinToString("|"))
        prefs.putString("$p.flags", player.flags.joinToString("|"))
        prefs.putLong("$p.savedAt", System.currentTimeMillis())
        prefs.putBoolean("$p.exists", true)
        prefs.flush()
    }

    fun load(slot: Int = DEFAULT_SLOT): Player? {
        val p = slotKey(slot)
        if (!prefs.getBoolean("$p.exists", false)) return null
        val charmsRaw = prefs.getString("$p.charms", "")
        val visitedRaw = prefs.getString("$p.visitedNodes", "")
        val flagsRaw = prefs.getString("$p.flags", "")
        return Player(
            igboya = prefs.getInteger("$p.igboya", 50),
            oogun = prefs.getInteger("$p.oogun", 45),
            ilera = prefs.getInteger("$p.ilera", 100),
            charms = if (charmsRaw.isBlank()) emptyList() else charmsRaw.split("|").map { Charm.valueOf(it) },
            currentNodeId = prefs.getString("$p.currentNodeId", StoryData.START_NODE),
            visitedNodes = if (visitedRaw.isBlank()) emptySet() else visitedRaw.split("|").toSet(),
            flags = if (flagsRaw.isBlank()) emptySet() else flagsRaw.split("|").toSet()
        )
    }

    fun hasSave(slot: Int = DEFAULT_SLOT): Boolean = prefs.getBoolean("${slotKey(slot)}.exists", false)

    fun deleteSave(slot: Int = DEFAULT_SLOT) {
        val p = slotKey(slot)
        for (key in listOf("currentNodeId", "igboya", "oogun", "ilera", "charms", "visitedNodes", "flags", "savedAt", "exists")) {
            prefs.remove("$p.$key")
        }
        prefs.flush()
    }

    private fun slotKey(slot: Int) = "slot$slot"

    companion object {
        private const val PREFS_NAME = "ireke-onibudo-save"
        const val DEFAULT_SLOT = 0
    }
}
