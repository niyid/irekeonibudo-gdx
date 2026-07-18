package com.techducat.irekeonibudo.data


/**
 * All story content lives here as plain data, so writers can extend the game
 * without touching UI or engine code. This is an ORIGINAL game narrative
 * inspired by the world and characters of D.O. Fagunwa's Yoruba adventure
 * tradition (an orphan's journey through flood, spirit court, and trial by
 * mountain) — it does not reproduce text from any specific novel or
 * translation.
 *
 * All player-facing prose lives in [Strings] rather than here (ported from
 * the original Android strings.xml), so the game can be localized without
 * touching this file: each node/creature/choice holds a named constant,
 * resolved to text only where it's displayed.
 */
object StoryData {

    const val START_NODE = "intro_orphan"

    val creatures: Map<String, Creature> = listOf(
        Creature(
            id = "guard_shark",
            name = Strings.CREATURE_GUARD_SHARK_NAME,
            description = Strings.CREATURE_GUARD_SHARK_DESCRIPTION,
            maxHealth = 42,
            attackPower = 12,
            victoryNodeId = "after_shark_victory",
            defeatNodeId = "death_shark",
            fleeNodeId = "after_shark_flee"
        ),
        Creature(
            id = "arogidigba",
            name = Strings.CREATURE_AROGIDIGBA_NAME,
            description = Strings.CREATURE_AROGIDIGBA_DESCRIPTION,
            maxHealth = 60,
            attackPower = 15,
            victoryNodeId = "after_arogidigba_victory",
            defeatNodeId = "death_arogidigba",
            fleeNodeId = "after_arogidigba_flee"
        ),
        Creature(
            id = "flying_python",
            name = Strings.CREATURE_FLYING_PYTHON_NAME,
            description = Strings.CREATURE_FLYING_PYTHON_DESCRIPTION,
            maxHealth = 58,
            attackPower = 14,
            victoryNodeId = "after_python_victory",
            defeatNodeId = "death_python",
            fleeNodeId = "after_python_flee"
        )
    ).associateBy { it.id }

    val nodes: Map<String, StoryNode> = listOf(


        // ==================== ACT I — THE FLOOD ====================
        StoryNode(
            id = "intro_orphan",
            title = Strings.NODE_INTRO_ORPHAN_TITLE,
            scene = SceneType.VILLAGE,
            text = Strings.NODE_INTRO_ORPHAN_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_INTRO_ORPHAN_0,
                    nextNodeId = "call_to_sea",
                    effects = listOf(StatEffect(Stat.IGBOYA, 5))
                ),
                Choice(
                    text = Strings.CHOICE_INTRO_ORPHAN_1,
                    nextNodeId = "shrine_blessing"
                )
            )
        ),


        StoryNode(
            id = "shrine_blessing",
            title = Strings.NODE_SHRINE_BLESSING_TITLE,
            scene = SceneType.VILLAGE,
            text = Strings.NODE_SHRINE_BLESSING_TEXT,
            grantsCharm = Charm.CALMING_SAND,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_SHRINE_BLESSING_0,
                    nextNodeId = "call_to_sea",
                    effects = listOf(StatEffect(Stat.OOGUN, 5))
                )
            )
        ),


        StoryNode(
            id = "call_to_sea",
            title = Strings.NODE_CALL_TO_SEA_TITLE,
            scene = SceneType.RIVER,
            text = Strings.NODE_CALL_TO_SEA_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_CALL_TO_SEA_0,
                    nextNodeId = "sea_path_direct",
                    effects = listOf(StatEffect(Stat.IGBOYA, 3))
                ),
                Choice(
                    text = Strings.CHOICE_CALL_TO_SEA_1,
                    nextNodeId = "sea_path_careful",
                    effects = listOf(StatEffect(Stat.OOGUN, 3))
                )
            )
        ),


        StoryNode(
            id = "sea_path_direct",
            title = Strings.NODE_SEA_PATH_DIRECT_TITLE,
            scene = SceneType.RIVER,
            text = Strings.NODE_SEA_PATH_DIRECT_TEXT,
            choices = listOf(
                Choice(text = Strings.CHOICE_SEA_PATH_DIRECT_0, nextNodeId = "encounter_shark")
            )
        ),


        StoryNode(
            id = "sea_path_careful",
            title = Strings.NODE_SEA_PATH_CAREFUL_TITLE,
            scene = SceneType.RIVER,
            text = Strings.NODE_SEA_PATH_CAREFUL_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_SEA_PATH_CAREFUL_0,
                    nextNodeId = "encounter_shark"
                ),
                Choice(
                    text = Strings.CHOICE_SEA_PATH_CAREFUL_1,
                    nextNodeId = "meeting_ijinle",
                    effects = listOf(StatEffect(Stat.OOGUN, 2))
                )
            )
        ),


        // --- Guard-shark encounter ---
        StoryNode(
            id = "encounter_shark",
            title = Strings.NODE_ENCOUNTER_SHARK_TITLE,
            scene = SceneType.RIVER,
            text = Strings.NODE_ENCOUNTER_SHARK_TEXT,
            encounterId = "guard_shark"
        ),


        StoryNode(
            id = "after_shark_victory",
            title = Strings.NODE_AFTER_SHARK_VICTORY_TITLE,
            scene = SceneType.RIVER,
            text = Strings.NODE_AFTER_SHARK_VICTORY_TEXT,
            grantsCharm = Charm.BRASS_HORN,
            choices = listOf(
                Choice(text = Strings.CHOICE_AFTER_SHARK_VICTORY_0, nextNodeId = "meeting_ijinle")
            )
        ),


        StoryNode(
            id = "after_shark_flee",
            title = Strings.NODE_AFTER_SHARK_FLEE_TITLE,
            scene = SceneType.RIVER,
            text = Strings.NODE_AFTER_SHARK_FLEE_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_AFTER_SHARK_FLEE_0,
                    nextNodeId = "meeting_ijinle",
                    effects = listOf(StatEffect(Stat.IGBOYA, -5))
                )
            )
        ),


        StoryNode(
            id = "death_shark",
            title = Strings.NODE_DEATH_SHARK_TITLE,
            scene = SceneType.DEATH,
            text = Strings.NODE_DEATH_SHARK_TEXT,
            isEnding = true
        ),


        // --- Ijinle, the turtle spirit ---
        StoryNode(
            id = "meeting_ijinle",
            title = Strings.NODE_MEETING_IJINLE_TITLE,
            scene = SceneType.RIVER,
            text = Strings.NODE_MEETING_IJINLE_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_MEETING_IJINLE_0,
                    nextNodeId = "ijinle_arogidigba_answer"
                ),
                Choice(
                    text = Strings.CHOICE_MEETING_IJINLE_1,
                    nextNodeId = "ijinle_python_answer",
                    requirement = Requirement(Stat.OOGUN, 45)
                ),
                Choice(
                    text = Strings.CHOICE_MEETING_IJINLE_2,
                    nextNodeId = "arogidigba_court"
                ),
                Choice(
                    text = Strings.CHOICE_MEETING_IJINLE_3,
                    nextNodeId = "grotto_entrance"
                )
            )
        ),


        // --- Grotto side-quest (optional) ---
        StoryNode(
            id = "grotto_entrance",
            title = Strings.NODE_GROTTO_ENTRANCE_TITLE,
            scene = SceneType.CAVE,
            text = Strings.NODE_GROTTO_ENTRANCE_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_GROTTO_ENTRANCE_0,
                    nextNodeId = "grotto_treasure",
                    requiresCharm = Charm.INNER_EYE
                ),
                Choice(
                    text = Strings.CHOICE_GROTTO_ENTRANCE_1,
                    nextNodeId = "grotto_risk",
                    effects = listOf(StatEffect(Stat.IGBOYA, 5))
                ),
                Choice(
                    text = Strings.CHOICE_GROTTO_ENTRANCE_2,
                    nextNodeId = "arogidigba_court"
                )
            )
        ),


        StoryNode(
            id = "grotto_treasure",
            title = Strings.NODE_GROTTO_TREASURE_TITLE,
            scene = SceneType.CAVE,
            text = Strings.NODE_GROTTO_TREASURE_TEXT,
            grantsCharm = Charm.ADEORUN_TOKEN,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_GROTTO_TREASURE_0,
                    nextNodeId = "arogidigba_court",
                    effects = listOf(StatEffect(Stat.OOGUN, 3))
                )
            )
        ),


        StoryNode(
            id = "grotto_risk",
            title = Strings.NODE_GROTTO_RISK_TITLE,
            scene = SceneType.CAVE,
            text = Strings.NODE_GROTTO_RISK_TEXT,
            grantsCharm = Charm.ADEORUN_TOKEN,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_GROTTO_RISK_0,
                    nextNodeId = "arogidigba_court",
                    effects = listOf(StatEffect(Stat.ILERA, -15))
                )
            )
        ),


        StoryNode(
            id = "ijinle_arogidigba_answer",
            title = Strings.NODE_IJINLE_AROGIDIGBA_ANSWER_TITLE,
            scene = SceneType.RIVER,
            text = Strings.NODE_IJINLE_AROGIDIGBA_ANSWER_TEXT,
            grantsCharm = Charm.INNER_EYE,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_IJINLE_AROGIDIGBA_ANSWER_0,
                    nextNodeId = "arogidigba_court",
                    effects = listOf(StatEffect(Stat.OOGUN, 4))
                ),
                Choice(
                    text = Strings.CHOICE_IJINLE_AROGIDIGBA_ANSWER_1,
                    nextNodeId = "grotto_entrance"
                )
            )
        ),


        StoryNode(
            id = "ijinle_python_answer",
            title = Strings.NODE_IJINLE_PYTHON_ANSWER_TITLE,
            scene = SceneType.RIVER,
            text = Strings.NODE_IJINLE_PYTHON_ANSWER_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_IJINLE_PYTHON_ANSWER_0,
                    nextNodeId = "arogidigba_court",
                    setsFlag = "knows_python_weakness",
                    effects = listOf(StatEffect(Stat.OOGUN, 3))
                )
            )
        ),


        // ==================== ACT I — AROGIDIGBA'S COURT ====================
        StoryNode(
            id = "arogidigba_court",
            title = Strings.NODE_AROGIDIGBA_COURT_TITLE,
            scene = SceneType.SPIRIT_COURT,
            text = Strings.NODE_AROGIDIGBA_COURT_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_AROGIDIGBA_COURT_0,
                    nextNodeId = "arogidigba_task",
                    effects = listOf(StatEffect(Stat.IGBOYA, 3))
                ),
                Choice(
                    text = Strings.CHOICE_AROGIDIGBA_COURT_1,
                    nextNodeId = "arogidigba_seen_through",
                    requiresCharm = Charm.INNER_EYE
                )
            )
        ),


        StoryNode(
            id = "arogidigba_seen_through",
            title = Strings.NODE_AROGIDIGBA_SEEN_THROUGH_TITLE,
            scene = SceneType.SPIRIT_COURT,
            text = Strings.NODE_AROGIDIGBA_SEEN_THROUGH_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_AROGIDIGBA_SEEN_THROUGH_0,
                    nextNodeId = "arogidigba_task",
                    setsFlag = "saw_through_arogidigba",
                    effects = listOf(StatEffect(Stat.OOGUN, 5))
                )
            )
        ),


        StoryNode(
            id = "arogidigba_task",
            title = Strings.NODE_AROGIDIGBA_TASK_TITLE,
            scene = SceneType.SPIRIT_COURT,
            text = Strings.NODE_AROGIDIGBA_TASK_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_AROGIDIGBA_TASK_0,
                    nextNodeId = "mother_intervenes"
                )
            )
        ),


        StoryNode(
            id = "mother_intervenes",
            title = Strings.NODE_MOTHER_INTERVENES_TITLE,
            scene = SceneType.SPIRIT_COURT,
            text = Strings.NODE_MOTHER_INTERVENES_TEXT,
            choices = listOf(
                Choice(text = Strings.CHOICE_MOTHER_INTERVENES_0, nextNodeId = "arogidigba_furious")
            )
        ),


        StoryNode(
            id = "arogidigba_furious",
            title = Strings.NODE_AROGIDIGBA_FURIOUS_TITLE,
            scene = SceneType.SPIRIT_COURT,
            text = Strings.NODE_AROGIDIGBA_FURIOUS_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_AROGIDIGBA_FURIOUS_0,
                    nextNodeId = "peaceful_pass_sea",
                    requiresCharm = Charm.MOTHER_COWRIE,
                    requiresFlag = "saw_through_arogidigba"
                ),
                Choice(
                    text = Strings.CHOICE_AROGIDIGBA_FURIOUS_1,
                    nextNodeId = "encounter_arogidigba"
                )
            )
        ),


        StoryNode(
            id = "peaceful_pass_sea",
            title = Strings.NODE_PEACEFUL_PASS_SEA_TITLE,
            scene = SceneType.SPIRIT_COURT,
            text = Strings.NODE_PEACEFUL_PASS_SEA_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_PEACEFUL_PASS_SEA_0,
                    nextNodeId = "washed_ashore",
                    setsFlag = "escaped_arogidigba_unharmed",
                    effects = listOf(StatEffect(Stat.OOGUN, 10))
                )
            )
        ),


        StoryNode(
            id = "encounter_arogidigba",
            title = Strings.NODE_ENCOUNTER_AROGIDIGBA_TITLE,
            scene = SceneType.SPIRIT_COURT,
            text = Strings.NODE_ENCOUNTER_AROGIDIGBA_TEXT,
            encounterId = "arogidigba"
        ),


        StoryNode(
            id = "after_arogidigba_victory",
            title = Strings.NODE_AFTER_AROGIDIGBA_VICTORY_TITLE,
            scene = SceneType.SPIRIT_COURT,
            text = Strings.NODE_AFTER_AROGIDIGBA_VICTORY_TEXT,
            grantsCharm = Charm.HEALING_LEAF,
            choices = listOf(
                Choice(text = Strings.CHOICE_AFTER_AROGIDIGBA_VICTORY_0, nextNodeId = "washed_ashore")
            )
        ),


        StoryNode(
            id = "after_arogidigba_flee",
            title = Strings.NODE_AFTER_AROGIDIGBA_FLEE_TITLE,
            scene = SceneType.SPIRIT_COURT,
            text = Strings.NODE_AFTER_AROGIDIGBA_FLEE_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_AFTER_AROGIDIGBA_FLEE_0,
                    nextNodeId = "washed_ashore",
                    effects = listOf(StatEffect(Stat.IGBOYA, -5))
                )
            )
        ),


        StoryNode(
            id = "death_arogidigba",
            title = Strings.NODE_DEATH_AROGIDIGBA_TITLE,
            scene = SceneType.DEATH,
            text = Strings.NODE_DEATH_AROGIDIGBA_TEXT,
            isEnding = true
        ),


        // ==================== ACT II — ÀLÙPÀYÌDÁ ====================
        StoryNode(
            id = "washed_ashore",
            title = Strings.NODE_WASHED_ASHORE_TITLE,
            scene = SceneType.VILLAGE,
            text = Strings.NODE_WASHED_ASHORE_TEXT,
            choices = listOf(
                Choice(text = Strings.CHOICE_WASHED_ASHORE_0, nextNodeId = "learn_of_python")
            )
        ),


        StoryNode(
            id = "learn_of_python",
            title = Strings.NODE_LEARN_OF_PYTHON_TITLE,
            scene = SceneType.VILLAGE,
            text = Strings.NODE_LEARN_OF_PYTHON_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_LEARN_OF_PYTHON_0,
                    nextNodeId = "shrine_gate",
                    effects = listOf(StatEffect(Stat.IGBOYA, 3))
                )
            )
        ),


        StoryNode(
            id = "shrine_gate",
            title = Strings.NODE_SHRINE_GATE_TITLE,
            scene = SceneType.VILLAGE,
            text = Strings.NODE_SHRINE_GATE_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_SHRINE_GATE_0,
                    nextNodeId = "python_approach",
                    effects = listOf(StatEffect(Stat.IGBOYA, 5))
                ),
                Choice(
                    text = Strings.CHOICE_SHRINE_GATE_1,
                    nextNodeId = "python_approach",
                    effects = listOf(StatEffect(Stat.OOGUN, 5))
                )
            )
        ),


        StoryNode(
            id = "python_approach",
            title = Strings.NODE_PYTHON_APPROACH_TITLE,
            scene = SceneType.VILLAGE,
            text = Strings.NODE_PYTHON_APPROACH_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_PYTHON_APPROACH_0,
                    nextNodeId = "python_weak_point",
                    requiresCharm = Charm.INNER_EYE
                ),
                Choice(
                    text = Strings.CHOICE_PYTHON_APPROACH_1,
                    nextNodeId = "encounter_python",
                    requiresFlag = "knows_python_weakness"
                ),
                Choice(
                    text = Strings.CHOICE_PYTHON_APPROACH_2,
                    nextNodeId = "encounter_python"
                )
            )
        ),


        StoryNode(
            id = "python_weak_point",
            title = Strings.NODE_PYTHON_WEAK_POINT_TITLE,
            scene = SceneType.VILLAGE,
            text = Strings.NODE_PYTHON_WEAK_POINT_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_PYTHON_WEAK_POINT_0,
                    nextNodeId = "encounter_python",
                    setsFlag = "spotted_python_weakness"
                )
            )
        ),


        // --- Python encounter ---
        StoryNode(
            id = "encounter_python",
            title = Strings.NODE_ENCOUNTER_PYTHON_TITLE,
            scene = SceneType.VILLAGE,
            text = Strings.NODE_ENCOUNTER_PYTHON_TEXT,
            encounterId = "flying_python"
        ),


        StoryNode(
            id = "after_python_victory",
            title = Strings.NODE_AFTER_PYTHON_VICTORY_TITLE,
            scene = SceneType.VICTORY,
            text = Strings.NODE_AFTER_PYTHON_VICTORY_TEXT,
            choices = listOf(
                Choice(text = Strings.CHOICE_AFTER_PYTHON_VICTORY_0, nextNodeId = "meeting_ifepade")
            )
        ),


        StoryNode(
            id = "after_python_flee",
            title = Strings.NODE_AFTER_PYTHON_FLEE_TITLE,
            scene = SceneType.VILLAGE,
            text = Strings.NODE_AFTER_PYTHON_FLEE_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_AFTER_PYTHON_FLEE_0,
                    nextNodeId = "encounter_python",
                    effects = listOf(StatEffect(Stat.IGBOYA, -5))
                )
            )
        ),


        StoryNode(
            id = "death_python",
            title = Strings.NODE_DEATH_PYTHON_TITLE,
            scene = SceneType.DEATH,
            text = Strings.NODE_DEATH_PYTHON_TEXT,
            isEnding = true
        ),


        // --- Romance & the court's jealousy ---
        StoryNode(
            id = "meeting_ifepade",
            title = Strings.NODE_MEETING_IFEPADE_TITLE,
            scene = SceneType.VILLAGE,
            text = Strings.NODE_MEETING_IFEPADE_TEXT,
            choices = listOf(
                Choice(text = Strings.CHOICE_MEETING_IFEPADE_0, nextNodeId = "palace_welcome")
            )
        ),


        StoryNode(
            id = "palace_welcome",
            title = Strings.NODE_PALACE_WELCOME_TITLE,
            scene = SceneType.SPIRIT_COURT,
            text = Strings.NODE_PALACE_WELCOME_TEXT,
            choices = listOf(
                Choice(text = Strings.CHOICE_PALACE_WELCOME_0, nextNodeId = "court_rumor")
            )
        ),


        StoryNode(
            id = "court_rumor",
            title = Strings.NODE_COURT_RUMOR_TITLE,
            scene = SceneType.SPIRIT_COURT,
            text = Strings.NODE_COURT_RUMOR_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_COURT_RUMOR_0,
                    nextNodeId = "confront_accuser",
                    requirement = Requirement(Stat.IGBOYA, 55)
                ),
                Choice(
                    text = Strings.CHOICE_COURT_RUMOR_1,
                    nextNodeId = "flee_alupayida"
                )
            )
        ),


        StoryNode(
            id = "confront_accuser",
            title = Strings.NODE_CONFRONT_ACCUSER_TITLE,
            scene = SceneType.SPIRIT_COURT,
            text = Strings.NODE_CONFRONT_ACCUSER_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_CONFRONT_ACCUSER_0,
                    nextNodeId = "reconciliation",
                    effects = listOf(StatEffect(Stat.ILERA, -20))
                ),
                Choice(
                    text = Strings.CHOICE_CONFRONT_ACCUSER_1,
                    nextNodeId = "flee_alupayida"
                )
            )
        ),


        StoryNode(
            id = "flee_alupayida",
            title = Strings.NODE_FLEE_ALUPAYIDA_TITLE,
            scene = SceneType.VILLAGE,
            text = Strings.NODE_FLEE_ALUPAYIDA_TEXT,
            choices = listOf(
                Choice(text = Strings.CHOICE_FLEE_ALUPAYIDA_0, nextNodeId = "ifepade_search")
            )
        ),


        StoryNode(
            id = "ifepade_search",
            title = Strings.NODE_IFEPADE_SEARCH_TITLE,
            scene = SceneType.VILLAGE,
            text = Strings.NODE_IFEPADE_SEARCH_TEXT,
            choices = listOf(
                Choice(text = Strings.CHOICE_IFEPADE_SEARCH_0, nextNodeId = "reconciliation")
            )
        ),


        StoryNode(
            id = "reconciliation",
            title = Strings.NODE_RECONCILIATION_TITLE,
            scene = SceneType.SPIRIT_COURT,
            text = Strings.NODE_RECONCILIATION_TEXT,
            choices = listOf(
                Choice(text = Strings.CHOICE_RECONCILIATION_0, nextNodeId = "king_sends_quest")
            )
        ),


        StoryNode(
            id = "king_sends_quest",
            title = Strings.NODE_KING_SENDS_QUEST_TITLE,
            scene = SceneType.SPIRIT_COURT,
            text = Strings.NODE_KING_SENDS_QUEST_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_KING_SENDS_QUEST_0,
                    nextNodeId = "mountain_path",
                    effects = listOf(StatEffect(Stat.IGBOYA, 5))
                )
            )
        ),


        // ==================== ACT III — THE MOUNTAIN OF TRIALS ====================
        StoryNode(
            id = "mountain_path",
            title = Strings.NODE_MOUNTAIN_PATH_TITLE,
            scene = SceneType.FOREST_PATH,
            text = Strings.NODE_MOUNTAIN_PATH_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_MOUNTAIN_PATH_0,
                    nextNodeId = "ijapa_riddle"
                ),
                Choice(
                    text = Strings.CHOICE_MOUNTAIN_PATH_1,
                    nextNodeId = "town_of_men"
                )
            )
        ),


        StoryNode(
            id = "ijapa_riddle",
            title = Strings.NODE_IJAPA_RIDDLE_TITLE,
            scene = SceneType.FOREST_PATH,
            text = Strings.NODE_IJAPA_RIDDLE_TEXT,
            choices = listOf(
                Choice(text = Strings.CHOICE_IJAPA_RIDDLE_0, nextNodeId = "ijapa_success"),
                Choice(text = Strings.CHOICE_IJAPA_RIDDLE_1, nextNodeId = "ijapa_fail"),
                Choice(text = Strings.CHOICE_IJAPA_RIDDLE_2, nextNodeId = "town_of_men")
            )
        ),


        StoryNode(
            id = "ijapa_success",
            title = Strings.NODE_IJAPA_SUCCESS_TITLE,
            scene = SceneType.FOREST_PATH,
            text = Strings.NODE_IJAPA_SUCCESS_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_IJAPA_SUCCESS_0,
                    nextNodeId = "itanforiti_threshold",
                    setsFlag = "used_ijapa_shortcut",
                    effects = listOf(StatEffect(Stat.OOGUN, 5))
                )
            )
        ),


        StoryNode(
            id = "ijapa_fail",
            title = Strings.NODE_IJAPA_FAIL_TITLE,
            scene = SceneType.FOREST_PATH,
            text = Strings.NODE_IJAPA_FAIL_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_IJAPA_FAIL_0,
                    nextNodeId = "town_of_men",
                    effects = listOf(StatEffect(Stat.IGBOYA, -3))
                )
            )
        ),


        StoryNode(
            id = "town_of_men",
            title = Strings.NODE_TOWN_OF_MEN_TITLE,
            scene = SceneType.VILLAGE,
            text = Strings.NODE_TOWN_OF_MEN_TEXT,
            choices = listOf(
                Choice(text = Strings.CHOICE_TOWN_OF_MEN_0, nextNodeId = "town_of_women")
            )
        ),


        StoryNode(
            id = "town_of_women",
            title = Strings.NODE_TOWN_OF_WOMEN_TITLE,
            scene = SceneType.VILLAGE,
            text = Strings.NODE_TOWN_OF_WOMEN_TEXT,
            choices = listOf(
                Choice(text = Strings.CHOICE_TOWN_OF_WOMEN_0, nextNodeId = "itanforiti_threshold")
            )
        ),


        StoryNode(
            id = "itanforiti_threshold",
            title = Strings.NODE_ITANFORITI_THRESHOLD_TITLE,
            scene = SceneType.CAVE,
            text = Strings.NODE_ITANFORITI_THRESHOLD_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_ITANFORITI_THRESHOLD_0,
                    nextNodeId = "itanforiti_meeting"
                ),
                Choice(
                    text = Strings.CHOICE_ITANFORITI_THRESHOLD_1,
                    nextNodeId = "itanforiti_token",
                    requiresCharm = Charm.ADEORUN_TOKEN
                )
            )
        ),


        StoryNode(
            id = "itanforiti_token",
            title = Strings.NODE_ITANFORITI_TOKEN_TITLE,
            scene = SceneType.CAVE,
            text = Strings.NODE_ITANFORITI_TOKEN_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_ITANFORITI_TOKEN_0,
                    nextNodeId = "itanforiti_meeting",
                    setsFlag = "vouched_by_adeorun",
                    effects = listOf(StatEffect(Stat.OOGUN, 8))
                )
            )
        ),


        StoryNode(
            id = "itanforiti_meeting",
            title = Strings.NODE_ITANFORITI_MEETING_TITLE,
            scene = SceneType.CAVE,
            text = Strings.NODE_ITANFORITI_MEETING_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_ITANFORITI_MEETING_0,
                    nextNodeId = "itanforiti_pride_lesson",
                    requirement = Requirement(Stat.OOGUN, 55)
                ),
                Choice(
                    text = Strings.CHOICE_ITANFORITI_MEETING_1,
                    nextNodeId = "itanforiti_love_lesson"
                ),
                Choice(
                    text = Strings.CHOICE_ITANFORITI_MEETING_2,
                    nextNodeId = "itanforiti_honesty_lesson"
                )
            )
        ),


        StoryNode(
            id = "itanforiti_pride_lesson",
            title = Strings.NODE_ITANFORITI_PRIDE_LESSON_TITLE,
            scene = SceneType.CAVE,
            text = Strings.NODE_ITANFORITI_PRIDE_LESSON_TEXT,
            choices = listOf(
                Choice(text = Strings.CHOICE_ITANFORITI_PRIDE_LESSON_0, nextNodeId = "return_to_alupayida")
            )
        ),


        StoryNode(
            id = "itanforiti_love_lesson",
            title = Strings.NODE_ITANFORITI_LOVE_LESSON_TITLE,
            scene = SceneType.CAVE,
            text = Strings.NODE_ITANFORITI_LOVE_LESSON_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_ITANFORITI_LOVE_LESSON_0,
                    nextNodeId = "return_to_alupayida",
                    setsFlag = "learned_of_love"
                )
            )
        ),


        StoryNode(
            id = "itanforiti_honesty_lesson",
            title = Strings.NODE_ITANFORITI_HONESTY_LESSON_TITLE,
            scene = SceneType.CAVE,
            text = Strings.NODE_ITANFORITI_HONESTY_LESSON_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_ITANFORITI_HONESTY_LESSON_0,
                    nextNodeId = "return_to_alupayida",
                    setsFlag = "learned_of_honesty"
                )
            )
        ),


        // ==================== ENDING ====================
        StoryNode(
            id = "return_to_alupayida",
            title = Strings.NODE_RETURN_TO_ALUPAYIDA_TITLE,
            scene = SceneType.SPIRIT_COURT,
            text = Strings.NODE_RETURN_TO_ALUPAYIDA_TEXT,
            choices = listOf(
                Choice(
                    text = Strings.CHOICE_RETURN_TO_ALUPAYIDA_0,
                    nextNodeId = "ending_love",
                    requiresFlag = "learned_of_love"
                ),
                Choice(
                    text = Strings.CHOICE_RETURN_TO_ALUPAYIDA_1,
                    nextNodeId = "ending_pride_reformed",
                    requiresFlag = "learned_of_honesty"
                ),
                Choice(
                    text = Strings.CHOICE_RETURN_TO_ALUPAYIDA_2,
                    nextNodeId = "ending_dutiful"
                ),
                Choice(
                    text = Strings.CHOICE_RETURN_TO_ALUPAYIDA_3,
                    nextNodeId = "ending_secret",
                    requiresCharm = Charm.ADEORUN_TOKEN,
                    requiresFlag = "vouched_by_adeorun"
                )
            )
        ),


        StoryNode(
            id = "ending_love",
            title = Strings.NODE_ENDING_LOVE_TITLE,
            scene = SceneType.VICTORY,
            text = Strings.NODE_ENDING_LOVE_TEXT,
            isEnding = true
        ),


        StoryNode(
            id = "ending_pride_reformed",
            title = Strings.NODE_ENDING_PRIDE_REFORMED_TITLE,
            scene = SceneType.VICTORY,
            text = Strings.NODE_ENDING_PRIDE_REFORMED_TEXT,
            isEnding = true
        ),


        StoryNode(
            id = "ending_dutiful",
            title = Strings.NODE_ENDING_DUTIFUL_TITLE,
            scene = SceneType.VICTORY,
            text = Strings.NODE_ENDING_DUTIFUL_TEXT,
            isEnding = true
        ),


        StoryNode(
            id = "ending_secret",
            title = Strings.NODE_ENDING_SECRET_TITLE,
            scene = SceneType.VICTORY,
            text = Strings.NODE_ENDING_SECRET_TEXT,
            isEnding = true
        )


    ).associateBy { it.id }
}
