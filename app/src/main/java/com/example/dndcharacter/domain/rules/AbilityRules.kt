
package com.example.dndcharacter.domain.rules

import kotlin.random.Random

enum class RollMode(
    val title: String,
    val description: String
) {
    CLASSIC(
        "Классический",
        "4d6, отбросить минимальный. Свободное распределение."
    ),
    HARDCORE(
        "Хардкор",
        "3d6. Свободное распределение."
    ),
    ULTRA_HARDCORE(
        "Ультра-хардкор",
        "4d6, отбросить минимальный. Строго по порядку."
    )
}

enum class Ability(
    val title: String
) {
    STRENGTH("Сила"),
    DEXTERITY("Ловкость"),
    CONSTITUTION("Телосложение"),
    INTELLIGENCE("Интеллект"),
    WISDOM("Мудрость"),
    CHARISMA("Харизма")
}

object AbilityRules {

    fun modifier(score: Int): Int {
        return Math.floorDiv(score - 10, 2)
    }

    fun rollAbilityScore(
        random: Random = Random.Default
    ): Int {
        return rollFourDropLowest(random)
    }

    private fun rollFourDropLowest(
        random: Random
    ): Int {
        val dice = List(4) {
            random.nextInt(1, 7)
        }

        return dice.sum() - dice.minOrNull()!!
    }

    private fun rollThreeDice(
        random: Random
    ): Int {
        return List(3) {
            random.nextInt(1, 7)
        }.sum()
    }

    fun rollAllAbilities(
        mode: RollMode = RollMode.CLASSIC,
        random: Random = Random.Default
    ): List<Int> {
        return List(Ability.entries.size) {
            when (mode) {
                RollMode.CLASSIC,
                RollMode.ULTRA_HARDCORE ->
                    rollFourDropLowest(random)

                RollMode.HARDCORE ->
                    rollThreeDice(random)
            }
        }
    }

    fun assignAbilities(
        values: List<Int>,
        mode: RollMode,
        assignment: List<Int> = values.indices.toList()
    ): Map<Ability, Int> {
        require(values.size == Ability.entries.size) {
            "Должно быть ровно 6 значений"
        }

        require(assignment.size == Ability.entries.size) {
            "Должно быть ровно 6 назначений"
        }

        require(assignment.toSet() == values.indices.toSet()) {
            "Каждый результат броска должен использоваться ровно один раз"
        }

        if (mode == RollMode.ULTRA_HARDCORE) {
            require(assignment == values.indices.toList()) {
                "В ультра-хардкоре нельзя менять порядок"
            }
        }

        return Ability.entries.mapIndexed { index, ability ->
            ability to values[assignment[index]]
        }.toMap()
    }
}