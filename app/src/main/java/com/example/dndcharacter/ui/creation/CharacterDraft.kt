
package com.example.dndcharacter.ui.creation

import com.example.dndcharacter.data.catalog.GameCatalog
import com.example.dndcharacter.domain.model.Character
import com.example.dndcharacter.domain.rules.Ability
import com.example.dndcharacter.domain.rules.RaceRules
import com.example.dndcharacter.data.repository.FeatureRepository
import com.example.dndcharacter.domain.model.Feature

enum class AbilityInputMode {
    DICE,
    MANUAL
}

data class CharacterDraft(
    val name: String = "",
    val raceId: String? = null,
    val subraceId: String? = null,
    val classId: String? = null,
    val level: Int = 1,

    val selectedRacialBonuses: Set<Ability> =
        emptySet(),

    val abilityInputMode: AbilityInputMode =
        AbilityInputMode.DICE,

    // Только базовые характеристики
    val abilities: Map<Ability, Int> =
        emptyMap(),


    val maxHp: Int? = null
) {

    val race
        get() = raceId?.let {
            GameCatalog.findRace(it)
        }

    val subrace
        get() = race?.subraces?.firstOrNull {
            it.id == subraceId
        }

    val characterClass
        get() = classId?.let {
            GameCatalog.findClass(it)
        }

    val hasValidName: Boolean
        get() = name.isNotBlank()

    val racialHealthBonus: Int
        get() = (subrace?.bonusHpPerLevel ?: 0) * level

    val racialFeatures: List<Feature>
        get() = raceId?.let { id ->

            FeatureRepository.getAvailableRacialFeatures(
                raceId = id,
                subraceId = subraceId,
                level = level
            )

        }.orEmpty()

    val upcomingRacialFeatures: List<Feature>
        get() = raceId?.let { id ->

            FeatureRepository.getUpcomingRacialFeatures(
                raceId = id,
                subraceId = subraceId,
                level = level
            )

        }.orEmpty()

    val hasValidRaceSelection: Boolean
        get() {

            val selectedRace = race
                ?: return false

            if (
                subraceId != null &&
                subrace == null
            ) return false

            return RaceRules.isSelectionValid(
                race = selectedRace,
                subrace = subrace,
                selectedBonuses =
                    selectedRacialBonuses
            )
        }

    val hasRaceAndClass: Boolean
        get() = hasValidRaceSelection &&
                characterClass != null

    val racialBonuses: Map<Ability, Int>
        get() {

            val selectedRace = race
                ?: return emptyMap()

            if (!hasValidRaceSelection) {
                return emptyMap()
            }

            return RaceRules.calculateBonuses(
                race = selectedRace,
                subrace = subrace,
                selectedBonuses =
                    selectedRacialBonuses
            )
        }

    val finalAbilities: Map<Ability, Int>
        get() = abilities.mapValues {
                (ability, baseValue) ->

            baseValue +
                    (racialBonuses[ability] ?: 0)
        }

    val hasCompleteAbilities: Boolean
        get() = hasValidRaceSelection &&
                Ability.entries.all { ability ->

                    val base = abilities[ability]
                    val final = finalAbilities[ability]

                    base != null &&
                            base in 1..20 &&
                            final != null &&
                            final in 1..20
                }

    val hasValidHealth: Boolean
        get() = (maxHp ?: 0) > 0

    val speed: Int?
        get() = race?.let {
            RaceRules.calculateSpeed(
                it,
                subrace
            )
        }

    val isComplete: Boolean
        get() = hasValidName &&
                hasRaceAndClass &&
                hasCompleteAbilities &&
                hasValidHealth

    fun toCharacter(): Character {

        require(isComplete) {
            "Создание персонажа не завершено"
        }

        val scores = finalAbilities
        val bonuses = racialBonuses
        val hp = requireNotNull(maxHp)

        return Character(
            id = 0L,
            name = name.trim(),

            raceId = requireNotNull(raceId),
            subraceId = subraceId,
            classId = requireNotNull(classId),

            level = level,
            experience = 0,

            strength =
                scores.getValue(Ability.STRENGTH),

            dexterity =
                scores.getValue(Ability.DEXTERITY),

            constitution =
                scores.getValue(Ability.CONSTITUTION),

            intelligence =
                scores.getValue(Ability.INTELLIGENCE),

            wisdom =
                scores.getValue(Ability.WISDOM),

            charisma =
                scores.getValue(Ability.CHARISMA),

            currentHp = hp,
            maxHp = hp,

            racialStrengthBonus =
                bonuses[Ability.STRENGTH] ?: 0,

            racialDexterityBonus =
                bonuses[Ability.DEXTERITY] ?: 0,

            racialConstitutionBonus =
                bonuses[Ability.CONSTITUTION] ?: 0,

            racialIntelligenceBonus =
                bonuses[Ability.INTELLIGENCE] ?: 0,

            racialWisdomBonus =
                bonuses[Ability.WISDOM] ?: 0,

            racialCharismaBonus =
                bonuses[Ability.CHARISMA] ?: 0
        )
    }
}
