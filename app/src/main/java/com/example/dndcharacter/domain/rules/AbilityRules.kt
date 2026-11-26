package com.example.dndcharacter.domain.rules

import com.example.dndcharacter.domain.model.DiceRoll
import kotlin.random.Random

enum class RollMode(
    val title: String,
    val description: String
) {
    CLASSIC(
        "Классический",
        "4d6, отбросить минимальный. " +
                "Свободное распределение."
    ),

    HARDCORE(
        "Хардкор",
        "3d6. Учитываются все кубики. " +
                "Свободное распределение."
    ),

    ULTRA_HARDCORE(
        "Ультра-хардкор",
        "4d6, отбросить минимальный. " +
                "Строго по порядку."
    )
}

enum class Ability(val title: String) {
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

    fun rollDetailed(
        mode: RollMode,
        random: Random = Random.Default
    ): DiceRoll {

        val diceCount = when (mode) {
            RollMode.HARDCORE -> 3
            RollMode.CLASSIC,
            RollMode.ULTRA_HARDCORE -> 4
        }

        val dice = List(diceCount) {
            random.nextInt(1, 7)
        }

        val droppedIndex =
            if (mode == RollMode.HARDCORE) {
                null
            } else {
                dice.indices.minByOrNull { dice[it] }
            }

        return DiceRoll(
            dice = dice,
            droppedIndex = droppedIndex
        )
    }

    fun rollAllDetailed(
        mode: RollMode = RollMode.CLASSIC,
        random: Random = Random.Default
    ): List<DiceRoll> {

        return List(Ability.entries.size) {
            rollDetailed(mode, random)
        }
    }

    fun rollAbilityScore(
        random: Random = Random.Default
    ): Int {
        return rollDetailed(
            RollMode.CLASSIC,
            random
        ).result
    }

    fun rollAllAbilities(
        mode: RollMode = RollMode.CLASSIC,
        random: Random = Random.Default
    ): List<Int> {

        return rollAllDetailed(mode, random)
            .map { it.result }
    }

    fun assignAbilities(
        values: List<Int>,
        mode: RollMode,
        assignment: List<Int> =
            values.indices.toList()
    ): Map<Ability, Int> {

        require(values.size == Ability.entries.size) {
            "Должно быть ровно 6 значений"
        }

        require(values.all { it in 3..18 }) {
            "Некорректный результат броска"
        }

        require(
            assignment.size == Ability.entries.size
        ) {
            "Должно быть ровно 6 назначений"
        }

        require(
            assignment.toSet() == values.indices.toSet()
        ) {
            "Каждый результат должен использоваться один раз"
        }

        if (mode == RollMode.ULTRA_HARDCORE) {
            require(
                assignment == values.indices.toList()
            ) {
                "В ультра-хардкоре нельзя менять порядок"
            }
        }

        return Ability.entries.mapIndexed { index, ability ->
            ability to values[assignment[index]]
        }.toMap()
    }
}
