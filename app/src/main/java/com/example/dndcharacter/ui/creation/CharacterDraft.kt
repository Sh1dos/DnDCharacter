package com.example.dndcharacter.ui.creation

import com.example.dndcharacter.domain.model.Character
import com.example.dndcharacter.domain.rules.Ability

enum class AbilityInputMode {
    DICE,
    MANUAL
}

data class CharacterDraft(
    val name: String = "",
    val raceId: String? = null,
    val classId: String? = null,
    val level: Int = 1,

    val abilityInputMode: AbilityInputMode =
        AbilityInputMode.DICE,

    val abilities: Map<Ability, Int> = emptyMap(),

    val maxHp: Int? = null
) {
    val hasValidName: Boolean
        get() = name.isNotBlank()

    val hasRaceAndClass: Boolean
        get() = !raceId.isNullOrBlank() &&
                !classId.isNullOrBlank()

    val hasCompleteAbilities: Boolean
        get() = Ability.entries.all { ability ->
            abilities[ability]?.let {
                it in 1..20
            } == true
        }

    val hasValidHealth: Boolean
        get() = (maxHp ?: 0) > 0

    val isComplete: Boolean
        get() = hasValidName &&
                hasRaceAndClass &&
                hasCompleteAbilities &&
                hasValidHealth

    fun toCharacter(): Character {

        require(isComplete) {
            "Создание персонажа не завершено"
        }

        return Character(
            id = 0L,
            name = name.trim(),
            raceId = requireNotNull(raceId),
            classId = requireNotNull(classId),
            level = level,
            experience = 0,

            strength = abilities.getValue(
                Ability.STRENGTH
            ),

            dexterity = abilities.getValue(
                Ability.DEXTERITY
            ),

            constitution = abilities.getValue(
                Ability.CONSTITUTION
            ),

            intelligence = abilities.getValue(
                Ability.INTELLIGENCE
            ),

            wisdom = abilities.getValue(
                Ability.WISDOM
            ),

            charisma = abilities.getValue(
                Ability.CHARISMA
            ),

            currentHp = requireNotNull(maxHp),
            maxHp = requireNotNull(maxHp)
        )
    }
}
