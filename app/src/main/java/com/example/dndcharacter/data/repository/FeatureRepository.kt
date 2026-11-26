package com.example.dndcharacter.data.repository

import com.example.dndcharacter.data.catalog.GameCatalog
import com.example.dndcharacter.data.catalog.RacialFeatureCatalog
import com.example.dndcharacter.domain.model.Feature
import com.example.dndcharacter.domain.rules.FeatureRules

object FeatureRepository {

    fun getRacialFeatures(
        raceId: String,
        subraceId: String?
    ): List<Feature> {

        val race = GameCatalog.findRace(raceId)
            ?: return emptyList()

        val subrace = race.subraces.firstOrNull {
            it.id == subraceId
        }

        val baseFeatures =
            RacialFeatureCatalog.getRaceFeatures(raceId)

        val additionalFeatures =
            RacialFeatureCatalog.getSubraceFeatures(
                subrace?.id
            )

        val hasSuperiorDarkvision =
            additionalFeatures.any {
                it.id == "drow_darkvision"
            }

        val resolvedBaseFeatures =
            if (hasSuperiorDarkvision) {

                baseFeatures.filterNot {
                    it.id == "elf_darkvision"
                }

            } else {
                baseFeatures
            }

        return (
                resolvedBaseFeatures + additionalFeatures
                ).distinctBy {
                it.id
            }
    }

    fun getAvailableRacialFeatures(
        raceId: String,
        subraceId: String?,
        level: Int
    ): List<Feature> {

        return FeatureRules.availableFeatures(
            features = getRacialFeatures(
                raceId,
                subraceId
            ),
            level = level
        )
    }

    fun getUpcomingRacialFeatures(
        raceId: String,
        subraceId: String?,
        level: Int
    ): List<Feature> {

        return FeatureRules.upcomingFeatures(
            features = getRacialFeatures(
                raceId,
                subraceId
            ),
            level = level
        )
    }
}
