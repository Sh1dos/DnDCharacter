
package com.example.dndcharacter.data.catalog

import com.example.dndcharacter.domain.model.Race
import com.example.dndcharacter.domain.model.CharacterClass

object GameCatalog {

    val races = listOf(
        Race("human", "Человек", "Универсальная раса"),
        Race("elf", "Эльф", "Ловкость и долголетие"),
        Race("dwarf", "Дварф", "Стойкость и выносливость"),
        Race("dragonborn", "Драконорождённый", "Драконье наследие"),
        Race("halfling", "Полурослик", "Ловкость и удача"),
        Race("half_orc", "Полуорк", "Сила и упорство"),
        Race("tiefling", "Тифлинг", "Наследие иных миров")
    )

    val classes = listOf(
        CharacterClass("fighter", "Воин", 10, "Мастер оружия"),
        CharacterClass("wizard", "Волшебник", 6, "Мастер магии"),
        CharacterClass("rogue", "Плут", 8, "Ловкость и хитрость"),
        CharacterClass("cleric", "Жрец", 8, "Божественная магия"),
        CharacterClass("barbarian", "Варвар", 12, "Ярость и сила"),
        CharacterClass("ranger", "Следопыт", 10, "Исследователь и охотник"),
        CharacterClass("paladin", "Паладин", 10, "Священный воин"),
        CharacterClass("bard", "Бард", 8, "Магия и вдохновение")
    )

    fun raceName(id: String): String =
        races.find { it.id == id }?.name ?: "Неизвестная раса"

    fun className(id: String): String =
        classes.find { it.id == id }?.name ?: "Неизвестный класс"
}
