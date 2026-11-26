package com.example.dndcharacter.domain.model

data class DiceRoll(
    val dice: List<Int>,
    val droppedIndex: Int? = null
) {
    init {
        require(dice.isNotEmpty()) {
            "Список кубиков не может быть пустым"
        }

        require(dice.all { it in 1..6 }) {
            "Значение d6 должно быть от 1 до 6"
        }

        require(
            droppedIndex == null ||
                    droppedIndex in dice.indices
        ) {
            "Некорректный индекс отброшенного кубика"
        }
    }

    val total: Int
        get() = dice.sum()

    val droppedValue: Int?
        get() = droppedIndex?.let { dice[it] }

    val result: Int
        get() = total - (droppedValue ?: 0)

    fun isDropped(index: Int): Boolean {
        return index == droppedIndex
    }
}
