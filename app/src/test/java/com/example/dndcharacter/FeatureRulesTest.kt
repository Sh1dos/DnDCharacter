
package com.example.dndcharacter

import com.example.dndcharacter.data.catalog.GameCatalog
import com.example.dndcharacter.data.repository.FeatureRepository
import com.example.dndcharacter.domain.rules.FeatureRules
import org.junit.Assert.*
import org.junit.Test

class FeatureRulesTest {

    @Test
    fun elfReceivesRacialFeatures() {

        val features =
            FeatureRepository.getAvailableRacialFeatures(
                raceId = "elf",
                subraceId = "wood_elf",
                level = 1
            )

        assertTrue(features.any {
            it.id == "elf_darkvision"
        })

        assertTrue(features.any {
            it.id == "wood_elf_fleet"
        })
    }

    @Test
    fun drowReplacesNormalDarkvision() {

        val features =
            FeatureRepository.getAvailableRacialFeatures(
                raceId = "elf",
                subraceId = "drow",
                level = 1
            )

        assertTrue(features.any {
            it.id == "drow_darkvision"
        })

        assertFalse(features.any {
            it.id == "elf_darkvision"
        })
    }

    @Test
    fun tieflingDoesNotReceiveHigherLevelSpellsEarly() {

        val features =
            FeatureRepository.getAvailableRacialFeatures(
                raceId = "tiefling",
                subraceId = null,
                level = 1
            )

        assertTrue(features.any {
            it.id == "tiefling_thaumaturgy"
        })

        assertFalse(features.any {
            it.id == "tiefling_hellish_rebuke"
        })

        assertFalse(features.any {
            it.id == "tiefling_darkness"
        })
    }

    @Test
    fun tieflingUnlocksFeaturesAtCorrectLevels() {

        val features =
            FeatureRepository.getAvailableRacialFeatures(
                raceId = "tiefling",
                subraceId = null,
                level = 3
            )

        assertTrue(features.any {
            it.id == "tiefling_hellish_rebuke"
        })

        assertFalse(features.any {
            it.id == "tiefling_darkness"
        })
    }

    @Test
    fun upcomingFeaturesAreSortedByLevel() {

        val features =
            FeatureRepository.getUpcomingRacialFeatures(
                raceId = "tiefling",
                subraceId = null,
                level = 1
            )

        assertEquals(
            listOf(3, 5),
            features.map {
                it.requiredLevel
            }
        )
    }

    @Test
    fun foreignSubraceDoesNotGrantFeatures() {

        val features =
            FeatureRepository.getRacialFeatures(
                raceId = "human",
                subraceId = "drow"
            )

        assertTrue(features.isEmpty())
    }

    @Test
    fun unknownRaceReturnsEmptyList() {

        val features =
            FeatureRepository.getRacialFeatures(
                raceId = "unknown",
                subraceId = null
            )

        assertTrue(features.isEmpty())
    }

    @Test
    fun duplicateFeaturesAreRemoved() {

        val features =
            FeatureRepository.getRacialFeatures(
                raceId = "elf",
                subraceId = "wood_elf"
            )

        val duplicated = features + features

        val result =
            FeatureRules.availableFeatures(
                features = duplicated,
                level = 1
            )

        assertEquals(features.size, result.size)
    }

    @Test
    fun allNonHumanRacesHaveFeatures() {

        GameCatalog.races
            .filterNot {
                it.id == "human"
            }
            .forEach { race ->

                assertTrue(
                    "Нет особенностей для ${race.id}",

                    FeatureRepository.getRacialFeatures(
                        raceId = race.id,
                        subraceId = null
                    ).isNotEmpty()
                )
            }
    }

    @Test
    fun allSubracesHaveFeatures() {

        GameCatalog.races.forEach { race ->

            val baseFeatures =
                FeatureRepository.getRacialFeatures(
                    raceId = race.id,
                    subraceId = null
                )

            race.subraces.forEach { subrace ->

                val features =
                    FeatureRepository.getRacialFeatures(
                        raceId = race.id,
                        subraceId = subrace.id
                    )

                assertTrue(
                    "Нет особенностей для ${subrace.id}",

                    features.any { feature ->
                        baseFeatures.none {
                            it.id == feature.id
                        }
                    }
                )
            }
        }
    }
}
