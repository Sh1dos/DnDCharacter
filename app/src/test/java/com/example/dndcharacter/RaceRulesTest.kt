package com.example.dndcharacter

import com.example.dndcharacter.data.catalog.GameCatalog
import com.example.dndcharacter.domain.rules.Ability
import com.example.dndcharacter.domain.rules.Ability.*
import com.example.dndcharacter.domain.rules.RaceRules
import com.example.dndcharacter.ui.creation.CharacterDraft
import org.junit.Assert.*
import org.junit.Test


class RaceRulesTest {

    @Test
    fun catalogContainsAllBaseRacesAndClasses() {

        assertEquals(9, GameCatalog.races.count { it.id != "variant_human" })
        assertEquals(12, GameCatalog.classes.size)
    }

    @Test
    fun humanReceivesBonusToEveryAbility() {

        val race =
            requireNotNull(GameCatalog.findRace("human"))

        val bonuses =
            RaceRules.calculateBonuses(race)

        entries.forEach { ability ->
            assertEquals(1, bonuses.getValue(ability))
        }
    }

    @Test
    fun woodElfReceivesCorrectBonuses() {

        val race =
            requireNotNull(GameCatalog.findRace("elf"))

        val subrace = requireNotNull(
            GameCatalog.findSubrace(
                "elf",
                "wood_elf"
            )
        )

        val bonuses = RaceRules.calculateBonuses(
            race,
            subrace
        )

        assertEquals(2, bonuses.getValue(DEXTERITY))
        assertEquals(1, bonuses.getValue(WISDOM))

        assertEquals(
            35,
            RaceRules.calculateSpeed(race, subrace)
        )
    }

    @Test
    fun halfElfReceivesSelectedBonuses() {

        val race = requireNotNull(
            GameCatalog.findRace("half_elf")
        )

        val bonuses = RaceRules.calculateBonuses(
            race = race,
            selectedBonuses = setOf(
                STRENGTH,
                CONSTITUTION
            )
        )

        assertEquals(2, bonuses.getValue(CHARISMA))
        assertEquals(1, bonuses.getValue(STRENGTH))
        assertEquals(1, bonuses.getValue(CONSTITUTION))
    }

    @Test
    fun halfElfCannotSelectCharismaAgain() {

        val race = requireNotNull(
            GameCatalog.findRace("half_elf")
        )

        assertFalse(
            RaceRules.isSelectionValid(
                race = race,
                subrace = null,
                selectedBonuses = setOf(
                    CHARISMA,
                    STRENGTH
                )
            )
        )
    }

    @Test
    fun elfRequiresSubrace() {

        val race =
            requireNotNull(GameCatalog.findRace("elf"))

        assertFalse(
            RaceRules.isSelectionValid(
                race,
                null,
                emptySet()
            )
        )
    }

    @Test
    fun racialBonusesDoNotModifyBaseAbilities() {

        val race =
            requireNotNull(GameCatalog.findRace("human"))

        val base = entries.associateWith {
            10
        }

        val result = RaceRules.applyBonuses(
            baseAbilities = base,
            race = race
        )

        entries.forEach { ability ->

            assertEquals(10, base.getValue(ability))
            assertEquals(11, result.getValue(ability))
        }
    }


    @Test
    fun draftCalculatesFinalAbilities() {

        val draft = CharacterDraft(
            raceId = "elf",
            subraceId = "wood_elf",

            abilities = Ability.entries.associateWith {
                10
            }
        )

        assertEquals(
            12,
            draft.finalAbilities.getValue(DEXTERITY)
        )

        assertEquals(
            11,
            draft.finalAbilities.getValue(WISDOM)
        )

        assertEquals(
            10,
            draft.abilities.getValue(DEXTERITY)
        )
    }

    @Test
    fun changingRaceDoesNotChangeBaseAbilities() {

        val base = Ability.entries.associateWith {
            10
        }

        val elf = CharacterDraft(
            raceId = "elf",
            subraceId = "wood_elf",
            abilities = base
        )

        val human = elf.copy(
            raceId = "human",
            subraceId = null
        )

        assertEquals(base, human.abilities)

        assertEquals(
            11,
            human.finalAbilities.getValue(DEXTERITY)
        )
    }

    @Test
    fun hillDwarfReceivesAdditionalHealth() {

        val draft = CharacterDraft(
            raceId = "dwarf",
            subraceId = "hill_dwarf",
            level = 1
        )

        assertEquals(1, draft.racialHealthBonus)
    }

    @Test
    fun finalAbilityCannotExceedTwenty() {

        val draft = CharacterDraft(
            raceId = "elf",
            subraceId = "wood_elf",

            abilities = Ability.entries.associateWith {
                20
            }
        )

        assertFalse(draft.hasCompleteAbilities)
    }

}
