package com.example.dndcharacter.data.catalog

/** Stable IDs for choices independent of UI and persistence. */
object ClassChoiceCatalog {
    data class Choice(val id: String, val title: String, val options: List<Pair<String, String>>)
    private fun choice(id: String, title: String, vararg options: Pair<String, String>) = Choice(id, title, options.toList())
    fun choices(classId: String?, subclassId: String?, level: Int, style: String?): List<Choice> = buildList {
        if (classId == "fighter" && subclassId == "fighter_champion" && level >= 10)
            add(Choice("champion_style", "Второй боевой стиль", FightingStyleCatalog.options(classId, level).filter { it.id != style }.map { it.id to it.name }))
        if (classId == "warlock" && level >= 3) add(choice("pact", "Дар договора", "chain" to "Цепь", "blade" to "Клинок", "tome" to "Книга"))
        if (classId == "sorcerer" && subclassId == "sorcerer_draconic" && level >= 1)
            add(Choice("bloodline", "Драконья кровь", RacialChoiceCatalog.dragons.map { it.id to "${it.name} — ${it.damage}" }))
        if (classId == "druid" && subclassId == "druid_land" && level >= 3)
            add(choice("land", "Местность круга", "arctic" to "Арктика", "coast" to "Побережье", "desert" to "Пустыня", "forest" to "Лес", "grassland" to "Равнина", "mountain" to "Горы", "swamp" to "Болото", "underdark" to "Подземье"))
        if (classId == "barbarian" && subclassId == "barbarian_totem") {
            for (n in listOf(3, 6, 14).filter { it <= level }) add(choice("totem_$n", "Тотем — уровень $n", "bear" to "Медведь", "eagle" to "Орёл", "wolf" to "Волк"))
        }
        if (classId == "sorcerer" && level >= 3) {
            val options = listOf("careful" to "Осторожное", "distant" to "Далёкое", "empowered" to "Усиленное", "extended" to "Продлённое", "heightened" to "Преодолевающее", "quickened" to "Ускоренное", "subtle" to "Неуловимое", "twinned" to "Сдвоенное")
            val count = 2 + (if (level >= 10) 1 else 0) + (if (level >= 17) 1 else 0)
            repeat(count) { add(Choice("meta_$it", "Метамагия ${it + 1}", options)) }
        }
    }
    fun decode(raw: String?): Map<String, String> = raw.orEmpty().split(';').mapNotNull { val p = it.split('=', limit = 2); if (p.size == 2) p[0] to p[1] else null }.toMap()
    fun encode(values: Map<String, String>) = values.toSortedMap().entries.joinToString(";") { "${it.key}=${it.value}" }
    fun normalize(choices: List<Choice>, values: Map<String, String>): Map<String, String> {
        val result = mutableMapOf<String, String>()
        for (c in choices) {
            val value = values[c.id] ?: continue
            if (c.options.none { it.first == value }) continue
            if (c.id.startsWith("meta_") && result.any { it.key.startsWith("meta_") && it.value == value }) continue
            result[c.id] = value
        }
        return result
    }
    fun valid(choices: List<Choice>, values: Map<String, String>) = normalize(choices, values).size == choices.size && values.size == choices.size
}
