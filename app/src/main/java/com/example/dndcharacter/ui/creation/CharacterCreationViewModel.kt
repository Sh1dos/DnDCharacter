package com.example.dndcharacter.ui.creation

import androidx.lifecycle.ViewModel
import com.example.dndcharacter.data.catalog.GameCatalog
import com.example.dndcharacter.domain.model.Character
import com.example.dndcharacter.domain.rules.Ability
import com.example.dndcharacter.domain.rules.HealthMode
import com.example.dndcharacter.domain.rules.HealthRules
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CharacterCreationUiState(
    val step: CreationStep =
        CreationStep.BASIC_INFO,

    val draft: CharacterDraft =
        CharacterDraft(),

    val healthMode: HealthMode =
        HealthMode.STANDARD,

    val healthRoll: Int? = null
) {

    val canContinue: Boolean
        get() = when (step) {

            CreationStep.BASIC_INFO ->
                draft.hasValidName

            CreationStep.RACE_AND_CLASS ->
                draft.hasRaceAndClass

            CreationStep.ABILITIES ->
                draft.hasCompleteAbilities

            CreationStep.PROFICIENCIES -> draft.hasValidSkills

            CreationStep.HEALTH ->
                draft.hasValidHealth

            CreationStep.REVIEW ->
                draft.isComplete
        }

    val progress: Float
        get() = (step.ordinal + 1).toFloat() /
                CreationStep.entries.size
}

class CharacterCreationViewModel : ViewModel() {

    private val _uiState =
        MutableStateFlow(CharacterCreationUiState())

    val uiState = _uiState.asStateFlow()

    // Основная информация

    fun setName(name: String) {
        _uiState.update { state ->
            state.copy(
                draft = state.draft.copy(name = name)
            )
        }
    }

    // Раса и класс

    fun selectRace(raceId: String) {

        if (GameCatalog.findRace(raceId) == null) {
            return
        }

        _uiState.update { state ->

            if (state.draft.raceId == raceId) {
                return@update state
            }

            state.copy(
                draft = state.draft.copy(
                    raceId = raceId,
                    subraceId = null,
                    selectedRacialBonuses = emptySet(),
                    extraLanguages = emptySet(),
                    dragonAncestryId = null,
                    classSkills = emptySet(), racialSkills = emptySet(), featId = null,
                    maxHp = null
                ),
                healthRoll = null
            )
        }
    }

    fun selectSubrace(subraceId: String) {

        _uiState.update { state ->

            val race = state.draft.race
                ?: return@update state

            if (race.subraces.none {
                    it.id == subraceId
                }) {
                return@update state
            }

            if (state.draft.subraceId == subraceId) {
                return@update state
            }

            state.copy(
                draft = state.draft.copy(
                    subraceId = subraceId,
                    extraLanguages = emptySet(),
                    maxHp = null
                ),
                healthRoll = null
            )
        }
    }

    fun toggleRacialBonus(ability: Ability) {

        _uiState.update { state ->

            val choice =
                state.draft.race?.abilityBonusChoice
                    ?: return@update state

            if (ability !in choice.allowedAbilities) {
                return@update state
            }

            val selected =
                state.draft.selectedRacialBonuses

            val updated = when {

                ability in selected ->
                    selected - ability

                selected.size < choice.count ->
                    selected + ability

                else -> return@update state
            }

            state.copy(
                draft = state.draft.copy(
                    selectedRacialBonuses = updated,
                    maxHp = null
                ),
                healthRoll = null
            )
        }
    }

    fun toggleLanguage(id: String) {
        _uiState.update { state ->
            val draft = state.draft
            if (id !in draft.languageOptions) return@update state
            val selected = draft.extraLanguages
            val next = if (id in selected) selected - id else if (selected.size < draft.languageCount) selected + id else selected
            state.copy(draft = draft.copy(extraLanguages = next))
        }
    }
    fun selectDragon(id: String) {
        _uiState.update { state ->
            if (!state.draft.needsDragon || com.example.dndcharacter.data.catalog.RacialChoiceCatalog.dragon(id) == null) state
            else state.copy(draft = state.draft.copy(dragonAncestryId = id))
        }
    }

    fun selectClass(classId: String) {

        if (GameCatalog.classes.none {
                it.id == classId
            }) return

        _uiState.update { state ->

            if (state.draft.classId == classId) {
                return@update state
            }

            state.copy(
                draft = state.draft.copy(
                    classId = classId,
                    subclassId = null,
                    fightingStyleId = null,
                    classChoices = emptyMap(),
                    classSkills = emptySet(), racialSkills = emptySet(),
                    maxHp = null
                ),
                healthRoll = null
            )
        }
    }

    fun toggleSkill(id: String, racial: Boolean) {
        _uiState.update { state ->
            val d = state.draft
            val selected = if (racial) d.racialSkills else d.classSkills
            val other = if (racial) d.classSkills else d.racialSkills
            val allowed = if (racial) com.example.dndcharacter.domain.rules.ProficiencyRules.skills.map { it.id }.toSet() else d.skillChoice.ids
            val limit = if (racial) d.racialSkillCount else d.skillChoice.count
            val next = if (id in selected) selected - id else if (id in allowed && id !in other && id !in d.fixedSkills && selected.size < limit) selected + id else selected
            state.copy(draft = if (racial) d.copy(racialSkills = next) else d.copy(classSkills = next))
        }
    }
    fun selectFeat(id: String) {
        _uiState.update { state ->
            if (state.draft.raceId != "variant_human" || id !in com.example.dndcharacter.data.catalog.FeatCatalog.options) state
            else state.copy(draft = state.draft.copy(featId = id, maxHp = null), healthRoll = null)
        }
    }
    fun selectSubclass(id: String) {
        _uiState.update { state ->
            val draft = state.draft
            if (com.example.dndcharacter.data.catalog.ClassFeatureCatalog.valid(draft.classId, id, draft.level))
                state.copy(draft = draft.copy(subclassId = id, classChoices = emptyMap())) else state
        }
    }

    fun selectFightingStyle(id: String) {
        _uiState.update { state ->
            val draft = state.draft
            if (com.example.dndcharacter.data.catalog.FightingStyleCatalog.valid(draft.classId, draft.level, id))
                state.copy(draft = draft.copy(fightingStyleId = id, classChoices = draft.classChoices - "champion_style")) else state
        }
    }

    fun selectClassChoice(key: String, value: String) {
        _uiState.update { state ->
            val draft = state.draft
            val catalog = com.example.dndcharacter.data.catalog.ClassChoiceCatalog
            val next = catalog.normalize(draft.choiceDefinitions, draft.classChoices + (key to value))
            state.copy(draft = draft.copy(classChoices = next))
        }
    }

    // Характеристики

    fun selectAbilityInputMode(
        mode: AbilityInputMode
    ) {
        _uiState.update { state ->

            if (state.draft.abilityInputMode == mode) {
                return@update state
            }

            state.copy(
                draft = state.draft.copy(
                    abilityInputMode = mode,
                    abilities = emptyMap(),
                    maxHp = null
                ),
                healthRoll = null
            )
        }
    }

    fun setManualAbility(
        ability: Ability,
        value: Int?
    ) {
        _uiState.update { state ->

            if (
                state.draft.abilityInputMode !=
                AbilityInputMode.MANUAL
            ) return@update state

            val abilities =
                if (value == null) {
                    state.draft.abilities - ability
                } else {
                    state.draft.abilities +
                            (ability to value)
                }

            val constitutionChanged =
                abilities[Ability.CONSTITUTION] !=
                        state.draft.abilities[
                            Ability.CONSTITUTION
                        ]

            state.copy(
                draft = state.draft.copy(
                    abilities = abilities,
                    maxHp = if (constitutionChanged) {
                        null
                    } else {
                        state.draft.maxHp
                    }
                ),
                healthRoll = if (constitutionChanged) {
                    null
                } else {
                    state.healthRoll
                }
            )
        }
    }

    fun setGeneratedAbilities(
        abilities: Map<Ability, Int>
    ) {

        if (!Ability.entries.all { ability ->
                abilities[ability]?.let {
                    it in 3..18
                } == true
            }) return

        _uiState.update { state ->

            if (
                state.draft.abilityInputMode !=
                AbilityInputMode.DICE
            ) return@update state

            if (state.draft.abilities == abilities) {
                return@update state
            }

            state.copy(
                draft = state.draft.copy(
                    abilities = abilities.toMap(),
                    maxHp = null
                ),
                healthRoll = null
            )
        }
    }

    // Здоровье

    fun selectHealthMode(mode: HealthMode) {

        _uiState.update { state ->

            if (state.healthMode == mode) {
                return@update state
            }

            state.copy(
                healthMode = mode,
                healthRoll = null,
                draft = state.draft.copy(
                    maxHp = null
                )
            )
        }

        if (mode == HealthMode.STANDARD) {
            calculateStandardHealth()
        }
    }

    fun calculateStandardHealth() {

        _uiState.update { state ->

            if (
                state.healthMode != HealthMode.STANDARD
            ) return@update state

            val hitDie = findHitDie(state.draft)
                ?: return@update state

            val constitution =
                state.draft.finalAbilities[
                    Ability.CONSTITUTION
                ] ?: return@update state

            val hp = HealthRules.firstLevelHp(
                hitDie,
                constitution
            ) + state.draft.racialHealthBonus

            state.copy(
                healthRoll = null,
                draft = state.draft.copy(maxHp = hp)
            )
        }
    }

    fun rollHealth() {

        val state = _uiState.value

        if (
            state.healthMode != HealthMode.RANDOM
        ) return

        val hitDie = findHitDie(state.draft)
            ?: return

        val constitution =
            state.draft.finalAbilities[
                Ability.CONSTITUTION
            ] ?: return

        val roll = HealthRules.rollHitDie(hitDie)

        val hp = HealthRules.hpFromRoll(
            hitDie = hitDie,
            rolledValue = roll,
            constitution = constitution
        ) + state.draft.racialHealthBonus

        _uiState.value = state.copy(
            healthRoll = roll,
            draft = state.draft.copy(maxHp = hp)
        )
    }

    fun setManualHealth(value: Int?) {

        _uiState.update { state ->

            if (
                state.healthMode != HealthMode.MANUAL
            ) return@update state

            state.copy(
                healthRoll = null,
                draft = state.draft.copy(
                    maxHp = value
                )
            )
        }
    }

    private fun findHitDie(
        draft: CharacterDraft
    ): Int? {
        return GameCatalog.classes.firstOrNull {
            it.id == draft.classId
        }?.hitDie
    }

    // Навигация между этапами

    fun nextStep() {

        _uiState.update { state ->

            if (!state.canContinue) {
                return@update state
            }

            val next = state.step.next()
                ?: return@update state

            state.copy(step = next)
        }

        val state = _uiState.value

        if (
            state.step == CreationStep.HEALTH &&
            state.healthMode == HealthMode.STANDARD
        ) {
            calculateStandardHealth()
        }
    }

    fun previousStep() {

        _uiState.update { state ->

            val previous = state.step.previous()
                ?: return@update state

            state.copy(step = previous)
        }
    }

    // Завершение создания

    fun buildCharacter(): Character? {

        val state = _uiState.value

        if (state.step != CreationStep.REVIEW) {
            return null
        }

        if (!state.draft.isComplete) {
            return null
        }

        return state.draft.toCharacter()
    }

    fun reset() {
        _uiState.value =
            CharacterCreationUiState()
    }
}
