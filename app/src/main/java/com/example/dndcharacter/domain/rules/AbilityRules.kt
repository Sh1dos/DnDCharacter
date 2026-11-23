package com.example.dndcharacter.domain.rules

import kotlin.random.Random

object AbilityRules {

    fun modifier(score: Int): Int {
        return Math.floorDiv(score - 10, 2)
    }

    fun rollAbilityScore(
        random: Random = Random.Default
    ): Int {
        val rolls = List(4) {
            random.nextInt(1, 7)
        }

        return rolls.sortedDescending()
            .take(3)
            .sum()
    }

    fun rollAllAbilities(
        random: Random = Random.Default
    ): List<Int> {
        return List(6) {
            rollAbilityScore(random)
        }
    }
}
