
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


    val maxHp: Int? = null,
    val extraLanguages: Set<String> = emptySet(),
    val dragonAncestryId: String? = null,
    val subclassId: String? = null,
    val fightingStyleId: String? = null,
    val classChoices: Map<String, String> = emptyMap(),
    val classSkills: Set<String> = emptySet(),
    val racialSkills: Set<String> = emptySet(),
    val featId: String? = null
) {

    val skillChoice get() = com.example.dndcharacter.domain.rules.ProficiencyRules.classChoice(classId)
    val fixedSkills get() = com.example.dndcharacter.domain.rules.ProficiencyRules.racialFixed(raceId)
    val racialSkillCount get() = com.example.dndcharacter.domain.rules.ProficiencyRules.racialCount(raceId)
    val hasValidSkills get() = classSkills.size == skillChoice.count && classSkills.all { it in skillChoice.ids && it !in fixedSkills } && racialSkills.size == racialSkillCount && racialSkills.all { id -> id !in fixedSkills && id !in classSkills && com.example.dndcharacter.domain.rules.ProficiencyRules.skills.any { it.id == id } } && (if (raceId == "variant_human") featId in com.example.dndcharacter.data.catalog.FeatCatalog.options else featId == null)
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
        get() = ((subrace?.bonusHpPerLevel ?: 0) + if (featId == "tough") 2 else 0) * level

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

    val baseLanguages get() = race?.let { RaceRules.getBaseLanguages(it, subrace) }.orEmpty()
    val languageCount get() = (race?.additionalLanguageCount ?: 0) + (subrace?.additionalLanguageCount ?: 0)
    val languageOptions get() = com.example.dndcharacter.data.catalog.RacialChoiceCatalog.languages.filterKeys { it !in baseLanguages }
    val needsDragon get() = raceId == "dragonborn"
    val dragon get() = com.example.dndcharacter.data.catalog.RacialChoiceCatalog.dragon(dragonAncestryId)
    val hasValidChoices get() = extraLanguages.size == languageCount &&
        extraLanguages.all { it in languageOptions } &&
        (if (needsDragon) dragon != null else dragonAncestryId == null)

    val choiceDefinitions get() = com.example.dndcharacter.data.catalog.ClassChoiceCatalog.choices(classId, subclassId, level, fightingStyleId)
    val hasRaceAndClass: Boolean
        get() = hasValidRaceSelection &&
                characterClass != null && hasValidChoices &&
                com.example.dndcharacter.data.catalog.ClassFeatureCatalog.valid(classId, subclassId, level) &&
                com.example.dndcharacter.data.catalog.FightingStyleCatalog.valid(classId, level, fightingStyleId) &&
                com.example.dndcharacter.data.catalog.ClassChoiceCatalog.valid(choiceDefinitions, classChoices)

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
                hasValidSkills &&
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
            extraLanguageIds = extraLanguages.sorted().joinToString(","),
            dragonAncestryId = dragonAncestryId,
            subclassId = subclassId,
            fightingStyleId = fightingStyleId,
            skillIds = com.example.dndcharacter.domain.rules.ProficiencyRules.encode(classSkills + racialSkills),
            featId = featId,
            classChoiceIds = com.example.dndcharacter.data.catalog.ClassChoiceCatalog.encode(classChoices),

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
