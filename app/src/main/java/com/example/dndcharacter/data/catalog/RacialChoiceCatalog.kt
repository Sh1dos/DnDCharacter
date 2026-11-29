package com.example.dndcharacter.data.catalog

data class DragonAncestry(val id: String, val name: String, val damage: String, val area: String, val save: String) {
    val description get() = "$damage · $area · спасбросок: $save"
}

object RacialChoiceCatalog {
    val languages = linkedMapOf(
        "common" to "Общий", "dwarvish" to "Дварфский", "elvish" to "Эльфийский",
        "giant" to "Великаний", "gnomish" to "Гномий", "goblin" to "Гоблинский",
        "halfling" to "Полуросликов", "orc" to "Орочий", "abyssal" to "Бездны",
        "celestial" to "Небесный", "draconic" to "Драконий", "deep_speech" to "Глубинная речь",
        "infernal" to "Инфернальный", "primordial" to "Первичный", "sylvan" to "Сильван", "undercommon" to "Подземный общий"
    )
    val dragons = listOf(
        DragonAncestry("black", "Чёрный", "Кислота", "Линия 5 × 30 фт.", "Ловкость"),
        DragonAncestry("blue", "Синий", "Молния", "Линия 5 × 30 фт.", "Ловкость"),
        DragonAncestry("brass", "Латунный", "Огонь", "Линия 5 × 30 фт.", "Ловкость"),
        DragonAncestry("bronze", "Бронзовый", "Молния", "Линия 5 × 30 фт.", "Ловкость"),
        DragonAncestry("copper", "Медный", "Кислота", "Линия 5 × 30 фт.", "Ловкость"),
        DragonAncestry("gold", "Золотой", "Огонь", "Конус 15 фт.", "Ловкость"),
        DragonAncestry("green", "Зелёный", "Яд", "Конус 15 фт.", "Телосложение"),
        DragonAncestry("red", "Красный", "Огонь", "Конус 15 фт.", "Ловкость"),
        DragonAncestry("silver", "Серебряный", "Холод", "Конус 15 фт.", "Телосложение"),
        DragonAncestry("white", "Белый", "Холод", "Конус 15 фт.", "Телосложение")
    )
    fun dragon(id: String?) = dragons.firstOrNull { it.id == id }
    fun languageNames(ids: Iterable<String>) = ids.joinToString(", ") { languages[it] ?: it }
}
