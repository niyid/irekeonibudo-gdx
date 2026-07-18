package com.techducat.irekeonibudo.data

/**
 * The player's persistent state as Ìrèké, an orphaned wanderer making his way
 * in a world of tricksters, spirits, and kings.
 *
 * Three core stats drive every check in the game:
 *  - igboya  (courage)     : raw nerve, needed to face the world's monsters
 *  - oogun   (charm power) : mystical skill, spent to invoke protective/attacking charms
 *  - ilera   (health)      : life force; reaching 0 ends the run
 */
data class Player(
    val name: String = "Ìrèké",
    val igboya: Int = 50,
    val oogun: Int = 45,
    val ilera: Int = 100,
    val charms: List<Charm> = listOf(Charm.MOTHER_COWRIE),
    val currentNodeId: String = StoryData.START_NODE,
    val visitedNodes: Set<String> = emptySet(),
    val flags: Set<String> = emptySet()
) {
    val isAlive: Boolean get() = ilera > 0

    fun clampedCopy(
        igboya: Int = this.igboya,
        oogun: Int = this.oogun,
        ilera: Int = this.ilera,
        charms: List<Charm> = this.charms,
        currentNodeId: String = this.currentNodeId,
        visitedNodes: Set<String> = this.visitedNodes,
        flags: Set<String> = this.flags
    ) = copy(
        igboya = igboya.coerceIn(0, 100),
        oogun = oogun.coerceIn(0, 100),
        ilera = ilera.coerceIn(0, 100),
        charms = charms,
        currentNodeId = currentNodeId,
        visitedNodes = visitedNodes,
        flags = flags
    )
}

enum class Charm(val displayName: String, val description: String) {
    MOTHER_COWRIE(Strings.CHARM_MOTHER_COWRIE_NAME, Strings.CHARM_MOTHER_COWRIE_DESCRIPTION),
    INNER_EYE(Strings.CHARM_INNER_EYE_NAME, Strings.CHARM_INNER_EYE_DESCRIPTION),
    CALMING_SAND(Strings.CHARM_CALMING_SAND_NAME, Strings.CHARM_CALMING_SAND_DESCRIPTION),
    BRASS_HORN(Strings.CHARM_BRASS_HORN_NAME, Strings.CHARM_BRASS_HORN_DESCRIPTION),
    HEALING_LEAF(Strings.CHARM_HEALING_LEAF_NAME, Strings.CHARM_HEALING_LEAF_DESCRIPTION),
    ADEORUN_TOKEN(Strings.CHARM_ADEORUN_TOKEN_NAME, Strings.CHARM_ADEORUN_TOKEN_DESCRIPTION)
}
