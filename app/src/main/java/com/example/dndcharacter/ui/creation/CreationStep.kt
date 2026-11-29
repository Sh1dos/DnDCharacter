package com.example.dndcharacter.ui.creation

enum class CreationStep(
    val title: String
) {
    BASIC_INFO("Основная информация"),
    RACE_AND_CLASS("Раса и класс"),
    ABILITIES("Характеристики"),
    PROFICIENCIES("Навыки и владения"),
    HEALTH("Здоровье"),
    REVIEW("Проверка персонажа");

    fun next(): CreationStep? {
        return entries.getOrNull(ordinal + 1)
    }

    fun previous(): CreationStep? {
        return entries.getOrNull(ordinal - 1)
    }
}
