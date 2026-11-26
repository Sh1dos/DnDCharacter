package com.example.dndcharacter.domain.rules

import kotlin.random.Random

enum class HealthMode(val title: String) {
    STANDARD("По правилам D&D"),
    RANDOM("Случайный бросок"),
    MANUAL("Ручной ввод")
}

object HealthRules {

    fun firstLevelHp(
        hitDie: Int,
        constitution: Int
    ): Int {

        requireValidHitDie(hitDie)

        val modifier =
            AbilityRules.modifier(constitution)

        return (hitDie + modifier)
            .coerceAtLeast(1)
    }

    fun rollHitDie(
        hitDie: Int,
        random: Random = Random.Default
    ): Int {

        requireValidHitDie(hitDie)

        return random.nextInt(1, hitDie + 1)
    }

    fun hpFromRoll(
        hitDie: Int,
        rolledValue: Int,
        constitution: Int
    ): Int {

        requireValidHitDie(hitDie)

        require(rolledValue in 1..hitDie)

        val modifier =
            AbilityRules.modifier(constitution)

        return (rolledValue + modifier)
            .coerceAtLeast(1)
    }

    fun fixedLevelIncrease(
        hitDie: Int,
        constitution: Int
    ): Int {

        requireValidHitDie(hitDie)

        val fixedValue = hitDie / 2 + 1

        return (
                fixedValue +
                        AbilityRules.modifier(constitution)
                ).coerceAtLeast(1)
    }

    private fun requireValidHitDie(hitDie: Int) {
        require(hitDie in setOf(6, 8, 10, 12)) {
            "Некорректная кость хитов"
        }
    }
}
