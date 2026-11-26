package com.example.dndcharacter.domain.rules

import com.example.dndcharacter.domain.model.Race
import com.example.dndcharacter.domain.model.Subrace

object RaceRules {

    fun isSelectionValid(
        race: Race,
        subrace: Subrace?,
        selectedBonuses: Set<Ability>
    ): Boolean {

        if (race.subraces.isNotEmpty()) {

            if (subrace == null) {
                return false
            }

            if (subrace !in race.subraces) {
                return false
            }

        } else if (subrace != null) {
            return false
        }

        val choice = race.abilityBonusChoice

        if (choice == null) {
            return selectedBonuses.isEmpty()
        }

        return selectedBonuses.size == choice.count &&
                selectedBonuses.all {
                    it in choice.allowedAbilities
                }
    }

    fun calculateBonuses(
        race: Race,
        subrace: Subrace? = null,
        selectedBonuses: Set<Ability> = emptySet()
    ): Map<Ability, Int> {

        require(
            isSelectionValid(
                race,
                subrace,
                selectedBonuses
            )
        ) {
            "Некорректный выбор расовых особенностей"
        }

        return Ability.entries.associateWith { ability ->

            val raceBonus =
                race.abilityBonuses[ability] ?: 0

            val subraceBonus =
                subrace?.abilityBonuses?.get(ability)
                    ?: 0

            val chosenBonus =
                if (ability in selectedBonuses) {
                    race.abilityBonusChoice?.amount ?: 0
                } else {
                    0
                }

            raceBonus + subraceBonus + chosenBonus
        }
    }

    fun applyBonuses(
        baseAbilities: Map<Ability, Int>,
        race: Race,
        subrace: Subrace? = null,
        selectedBonuses: Set<Ability> = emptySet()
    ): Map<Ability, Int> {

        require(
            Ability.entries.all { ability ->
                baseAbilities[ability]?.let {
                    it in 1..20
                } == true
            }
        ) {
            "Базовые характеристики заполнены некорректно"
        }

        val bonuses = calculateBonuses(
            race,
            subrace,
            selectedBonuses
        )

        return Ability.entries.associateWith { ability ->

            baseAbilities.getValue(ability) +
                    bonuses.getValue(ability)
        }
    }

    fun calculateSpeed(
        race: Race,
        subrace: Subrace? = null
    ): Int {

        require(
            subrace == null ||
                    subrace in race.subraces
        )

        return subrace?.speedOverride ?: race.speed
    }

    fun getBaseLanguages(
        race: Race,
        subrace: Subrace? = null
    ): Set<String> {

        require(
            subrace == null ||
                    subrace in race.subraces
        )

        return (
                race.languages +
                        subrace?.languages.orEmpty()
                ).toSet()
    }
}
