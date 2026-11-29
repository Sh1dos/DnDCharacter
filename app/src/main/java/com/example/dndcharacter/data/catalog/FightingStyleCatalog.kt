package com.example.dndcharacter.data.catalog

object FightingStyleCatalog {
    data class Style(val id: String, val name: String, val description: String)
    private val styles = listOf(
        Style("archery", "Стрельба", "+2 к броскам атаки дальнобойным оружием."),
        Style("defense", "Оборона", "+1 к КД при ношении доспехов."),
        Style("dueling", "Дуэлянт", "+2 к урону одноручным оружием, если в другой руке нет оружия."),
        Style("great_weapon", "Большое оружие", "Позволяет один раз перебросить 1 или 2 на костях урона подходящего двуручного оружия."),
        Style("protection", "Защита", "Со щитом можно реакцией помешать атаке по соседнему союзнику."),
        Style("two_weapon", "Два оружия", "Добавляет модификатор характеристики к урону дополнительной атаки вторым оружием.")
    )
    fun options(classId: String?, level: Int): List<Style> = when {
        classId == "fighter" && level >= 1 -> styles
        classId == "paladin" && level >= 2 -> styles.filter { it.id in setOf("defense", "dueling", "great_weapon", "protection") }
        classId == "ranger" && level >= 2 -> styles.filter { it.id in setOf("archery", "defense", "dueling", "two_weapon") }
        else -> emptyList()
    }
    fun find(id: String?) = styles.firstOrNull { it.id == id }
    fun valid(classId: String?, level: Int, id: String?): Boolean = options(classId, level).let { options ->
        if (options.isEmpty()) id == null else options.any { it.id == id }
    }
}
