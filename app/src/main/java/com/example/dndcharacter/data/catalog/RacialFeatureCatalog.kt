package com.example.dndcharacter.data.catalog

import com.example.dndcharacter.domain.model.Feature
import com.example.dndcharacter.domain.model.FeatureSource
import com.example.dndcharacter.domain.model.FeatureType

object RacialFeatureCatalog {

    private fun racial(
        id: String,
        name: String,
        description: String,
        type: FeatureType = FeatureType.PASSIVE,
        level: Int = 1,
        replaces: Set<String> = emptySet()
    ) = Feature(
        id = id,
        name = name,
        description = description,
        source = FeatureSource.RACE,
        type = type,
        requiredLevel = level,
        replaces = replaces
    )

    private fun subracial(
        id: String,
        name: String,
        description: String,
        type: FeatureType = FeatureType.PASSIVE,
        level: Int = 1,
        replaces: Set<String> = emptySet()
    ) = Feature(
        id = id,
        name = name,
        description = description,
        source = FeatureSource.SUBRACE,
        type = type,
        requiredLevel = level,
        replaces = replaces
    )

    private val raceFeatures =
        mapOf<String, List<Feature>>(

            "human" to emptyList(),
            "variant_human" to listOf(racial("variant_human_choice", "Разносторонность", "Две разные характеристики получают +1; выберите навык и черту.")),

            "elf" to listOf(

                racial(
                    "elf_darkvision",
                    "Тёмное зрение",
                    "Зрение в темноте на расстоянии 60 футов."
                ),

                racial(
                    "elf_keen_senses",
                    "Обострённые чувства",
                    "Владение навыком Внимательность.",
                    FeatureType.PROFICIENCY
                ),

                racial(
                    "elf_fey_ancestry",
                    "Наследие фей",
                    "Преимущество против очарования. " +
                            "Магический сон не действует."
                ),

                racial(
                    "elf_trance",
                    "Транс",
                    "Четырёхчасовая медитация вместо обычного сна."
                )
            ),

            "dwarf" to listOf(

                racial(
                    "dwarf_darkvision",
                    "Тёмное зрение",
                    "Зрение в темноте на расстоянии 60 футов."
                ),

                racial(
                    "dwarf_resilience",
                    "Дварфская устойчивость",
                    "Сопротивление урону ядом и преимущество " +
                            "при спасбросках против яда."
                ),

                racial(
                    "dwarf_armor_speed",
                    "Устойчивость к тяжёлым доспехам",
                    "Тяжёлые доспехи не уменьшают скорость."
                ),

                racial(
                    "dwarf_combat_training",
                    "Дварфская боевая подготовка",
                    "Дополнительные владения оружием.",
                    FeatureType.PROFICIENCY
                ),

                racial(
                    "dwarf_tool_proficiency",
                    "Владение ремеслом",
                    "Выбор одного набора ремесленных инструментов.",
                    FeatureType.PROFICIENCY
                ),

                racial(
                    "dwarf_stonecunning",
                    "Знание камня",
                    "Особый бонус к проверкам истории, " +
                            "связанным с каменной кладкой."
                )
            ),

            "halfling" to listOf(

                racial(
                    "halfling_lucky",
                    "Удачливость",
                    "Позволяет перебросить натуральную единицу " +
                            "на атаке, проверке или спасброске."
                ),

                racial(
                    "halfling_brave",
                    "Храбрость",
                    "Преимущество при спасбросках против испуга."
                ),

                racial(
                    "halfling_nimbleness",
                    "Проворство",
                    "Можно проходить через пространство " +
                            "существ большего размера."
                )
            ),

            "gnome" to listOf(

                racial(
                    "gnome_darkvision",
                    "Тёмное зрение",
                    "Зрение в темноте на расстоянии 60 футов."
                ),

                racial(
                    "gnome_cunning",
                    "Гномья хитрость",
                    "Преимущество на спасбросках Интеллекта, " +
                            "Мудрости и Харизмы против магии."
                )
            ),

            "half_elf" to listOf(

                racial(
                    "half_elf_darkvision",
                    "Тёмное зрение",
                    "Зрение в темноте на расстоянии 60 футов."
                ),

                racial(
                    "half_elf_fey_ancestry",
                    "Наследие фей",
                    "Преимущество против очарования. " +
                            "Магический сон не действует."
                ),

                racial(
                    "half_elf_skill_versatility",
                    "Универсальность навыков",
                    "Владение двумя навыками на выбор.",
                    FeatureType.PROFICIENCY
                )
            ),

            "half_orc" to listOf(

                racial(
                    "half_orc_darkvision",
                    "Тёмное зрение",
                    "Зрение в темноте на расстоянии 60 футов."
                ),

                racial(
                    "half_orc_menacing",
                    "Угрожающий вид",
                    "Владение навыком Запугивание.",
                    FeatureType.PROFICIENCY
                ),

                racial(
                    "half_orc_endurance",
                    "Непоколебимая стойкость",
                    "При определённых условиях позволяет " +
                            "остаться с 1 HP вместо падения до 0 HP.",
                    FeatureType.ACTIVE
                ),

                racial(
                    "half_orc_savage_attacks",
                    "Свирепые атаки",
                    "Дополнительная кость урона оружия " +
                            "при критическом попадании в ближнем бою."
                )
            ),

            "tiefling" to listOf(

                racial(
                    "tiefling_darkvision",
                    "Тёмное зрение",
                    "Зрение в темноте на расстоянии 60 футов."
                ),

                racial(
                    "tiefling_hellish_resistance",
                    "Адское сопротивление",
                    "Сопротивление урону огнём."
                ),

                racial(
                    "tiefling_thaumaturgy",
                    "Тауматургия",
                    "Врождённый магический заговор.",
                    FeatureType.SPELL
                ),

                racial(
                    "tiefling_hellish_rebuke",
                    "Адское возмездие",
                    "Дополнительное врождённое заклинание.",
                    FeatureType.SPELL,
                    level = 3
                ),

                racial(
                    "tiefling_darkness",
                    "Тьма",
                    "Дополнительное врождённое заклинание.",
                    FeatureType.SPELL,
                    level = 5
                )
            ),

            "dragonborn" to listOf(

                racial(
                    "dragonborn_ancestry",
                    "Драконье наследие",
                    "Определяет стихию дыхания " +
                            "и соответствующее сопротивление."
                ),

                racial(
                    "dragonborn_breath",
                    "Дыхание дракона",
                    "Расовая способность, зависящая " +
                            "от выбранного наследия.",
                    FeatureType.ACTIVE
                ),

                racial(
                    "dragonborn_resistance",
                    "Стихийное сопротивление",
                    "Сопротивление типу урона, " +
                            "соответствующему наследию."
                )
            )
        )

    private val subraceFeatures =
        mapOf<String, List<Feature>>(

            "high_elf" to listOf(

                subracial(
                    "high_elf_training",
                    "Эльфийская боевая подготовка",
                    "Дополнительные владения оружием.",
                    FeatureType.PROFICIENCY
                ),

                subracial(
                    "high_elf_cantrip",
                    "Высшая магия",
                    "Один заговор из списка волшебника.",
                    FeatureType.SPELL
                ),

                subracial(
                    "high_elf_language",
                    "Дополнительный язык",
                    "Один язык на выбор."
                )
            ),

            "wood_elf" to listOf(

                subracial(
                    "wood_elf_training",
                    "Эльфийская боевая подготовка",
                    "Дополнительные владения оружием.",
                    FeatureType.PROFICIENCY
                ),

                subracial(
                    "wood_elf_fleet",
                    "Быстрые ноги",
                    "Базовая скорость составляет 35 футов."
                ),

                subracial(
                    "wood_elf_mask",
                    "Маскировка в природе",
                    "Расширенные возможности скрытности " +
                            "в естественной среде."
                )
            ),

            "drow" to listOf(

                subracial(
                    "drow_darkvision",
                    "Превосходное тёмное зрение",
                    "Зрение в темноте на расстоянии 120 футов.",
                    replaces = setOf("elf_darkvision")
                ),

                subracial(
                    "drow_sunlight",
                    "Чувствительность к солнцу",
                    "Прямой солнечный свет мешает атакам " +
                            "и зрительным проверкам Внимательности."
                ),

                subracial(
                    "drow_training",
                    "Боевая подготовка дроу",
                    "Дополнительные владения оружием.",
                    FeatureType.PROFICIENCY
                ),

                subracial(
                    "drow_dancing_lights",
                    "Пляшущие огоньки",
                    "Врождённый магический заговор.",
                    FeatureType.SPELL
                ),

                subracial(
                    "drow_faerie_fire",
                    "Огонь фей",
                    "Дополнительное врождённое заклинание.",
                    FeatureType.SPELL,
                    level = 3
                ),

                subracial(
                    "drow_darkness",
                    "Тьма",
                    "Дополнительное врождённое заклинание.",
                    FeatureType.SPELL,
                    level = 5
                )
            ),

            "hill_dwarf" to listOf(

                subracial(
                    "hill_dwarf_toughness",
                    "Дварфская крепость",
                    "Дополнительный 1 HP за каждый уровень."
                )
            ),

            "mountain_dwarf" to listOf(

                subracial(
                    "mountain_dwarf_armor",
                    "Дварфская подготовка в доспехах",
                    "Владение лёгкими и средними доспехами.",
                    FeatureType.PROFICIENCY
                )
            ),

            "lightfoot_halfling" to listOf(

                subracial(
                    "lightfoot_stealth",
                    "Природная скрытность",
                    "Можно прятаться за существами " +
                            "большего размера."
                )
            ),

            "stout_halfling" to listOf(

                subracial(
                    "stout_resilience",
                    "Коренастая устойчивость",
                    "Сопротивление урону ядом и преимущество " +
                            "при спасбросках против яда."
                )
            ),

            "forest_gnome" to listOf(

                subracial(
                    "forest_gnome_illusion",
                    "Природная иллюзия",
                    "Врождённый заговор Малый образ.",
                    FeatureType.SPELL
                ),

                subracial(
                    "forest_gnome_animals",
                    "Общение с маленькими зверями",
                    "Возможность передавать простые мысли " +
                            "небольшим животным."
                )
            ),

            "rock_gnome" to listOf(

                subracial(
                    "rock_gnome_lore",
                    "Знания изобретателя",
                    "Особый бонус к проверкам истории, " +
                            "связанным с магическими и техническими предметами."
                ),

                subracial(
                    "rock_gnome_tinker",
                    "Мастеровой",
                    "Владение инструментами жестянщика " +
                            "и создание небольших механизмов.",
                    FeatureType.PROFICIENCY
                )
            )
        )

    fun getRaceFeatures(
        raceId: String
    ): List<Feature> =
        raceFeatures[raceId].orEmpty()

    fun getSubraceFeatures(
        subraceId: String?
    ): List<Feature> =
        subraceFeatures[subraceId].orEmpty()
}
