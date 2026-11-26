
package com.example.dndcharacter.domain.rules

import com.example.dndcharacter.domain.model.Feature

object FeatureRules {

    fun availableFeatures(
        features: List<Feature>,
        level: Int
    ): List<Feature> {

        require(level in 1..20)

        return features
            .filter { feature ->
                feature.requiredLevel <= level
            }
            .distinctBy { feature ->
                feature.id
            }
    }

    fun upcomingFeatures(
        features: List<Feature>,
        level: Int
    ): List<Feature> {

        require(level in 1..20)

        return features
            .filter { feature ->
                feature.requiredLevel > level
            }
            .distinctBy { feature ->
                feature.id
            }
            .sortedBy { feature ->
                feature.requiredLevel
            }
    }
}
