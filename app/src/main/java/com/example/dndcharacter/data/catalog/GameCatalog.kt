package com.example.dndcharacter.data.catalog

import com.example.dndcharacter.domain.model.*
import com.example.dndcharacter.domain.rules.Ability
import com.example.dndcharacter.domain.rules.Ability.*

object GameCatalog {

    val races = listOf(

        // Человек

        Race(
            id = "human",
            name = "Человек",
            description =
                "Универсальный и приспосабливаемый народ.",

            abilityBonuses =
                Ability.entries.associateWith { 1 },

            languages = listOf("common"),

            additionalLanguageCount = 1
        ),

        Race(id = "variant_human", name = "Человек (вариант)", description = "Две характеристики, один навык и одна черта на выбор.", abilityBonusChoice = AbilityBonusChoice(2, 1, Ability.entries.toSet()), languages = listOf("common"), additionalLanguageCount = 1),

        // Эльф

        Race(
            id = "elf",
            name = "Эльф",
            description =
                "Долгоживущий народ с природной грацией.",

            abilityBonuses = mapOf(
                DEXTERITY to 2
            ),

            languages = listOf(
                "common", "elvish"
            ),

            subraces = listOf(

                Subrace(
                    id = "high_elf",
                    name = "Высший эльф",
                    description =
                        "Эльф с развитой магической культурой.",
                    additionalLanguageCount = 1,

                    abilityBonuses = mapOf(
                        INTELLIGENCE to 1
                    )
                ),

                Subrace(
                    id = "wood_elf",
                    name = "Лесной эльф",
                    description =
                        "Эльф, тесно связанный с природой.",

                    abilityBonuses = mapOf(
                        WISDOM to 1
                    ),

                    speedOverride = 35
                ),

                Subrace(
                    id = "drow",
                    name = "Дроу",
                    description =
                        "Эльф подземных земель.",

                    abilityBonuses = mapOf(
                        CHARISMA to 1
                    )
                )
            )
        ),

        // Дварф

        Race(
            id = "dwarf",
            name = "Дварф",
            description =
                "Выносливый народ гор и каменных городов.",

            speed = 25,

            abilityBonuses = mapOf(
                CONSTITUTION to 2
            ),

            languages = listOf(
                "common", "dwarvish"
            ),

            subraces = listOf(

                Subrace(
                    id = "hill_dwarf",
                    name = "Холмовой дварф",
                    description =
                        "Дварф с развитой стойкостью и мудростью.",
                    bonusHpPerLevel = 1,

                    abilityBonuses = mapOf(
                        WISDOM to 1
                    )
                ),

                Subrace(
                    id = "mountain_dwarf",
                    name = "Горный дварф",
                    description =
                        "Крепкий обитатель горных поселений.",

                    abilityBonuses = mapOf(
                        STRENGTH to 2
                    )
                )
            )
        ),

        // Полурослик

        Race(
            id = "halfling",
            name = "Полурослик",
            description =
                "Небольшой народ, известный ловкостью и удачей.",

            size = CreatureSize.SMALL,
            speed = 25,

            abilityBonuses = mapOf(
                DEXTERITY to 2
            ),

            languages = listOf(
                "common", "halfling"
            ),

            subraces = listOf(

                Subrace(
                    id = "lightfoot_halfling",
                    name = "Легконогий полурослик",
                    description =
                        "Общительный и незаметный путешественник.",

                    abilityBonuses = mapOf(
                        CHARISMA to 1
                    )
                ),

                Subrace(
                    id = "stout_halfling",
                    name = "Коренастый полурослик",
                    description =
                        "Полурослик с повышенной выносливостью.",

                    abilityBonuses = mapOf(
                        CONSTITUTION to 1
                    )
                )
            )
        ),

        // Полуорк

        Race(
            id = "half_orc",
            name = "Полуорк",
            description =
                "Народ, сочетающий силу и выносливость.",

            abilityBonuses = mapOf(
                STRENGTH to 2,
                CONSTITUTION to 1
            ),

            languages = listOf(
                "common", "orc"
            )
        ),

        // Тифлинг

        Race(
            id = "tiefling",
            name = "Тифлинг",
            description =
                "Народ с наследием нижних планов.",

            abilityBonuses = mapOf(
                INTELLIGENCE to 1,
                CHARISMA to 2
            ),

            languages = listOf(
                "common", "infernal"
            )
        ),

        // Драконорождённый

        Race(
            id = "dragonborn",
            name = "Драконорождённый",
            description =
                "Народ, обладающий драконьим наследием.",

            abilityBonuses = mapOf(
                STRENGTH to 2,
                CHARISMA to 1
            ),

            languages = listOf(
                "common", "draconic"
            )
        ),

        // Гном

        Race(
            id = "gnome",
            name = "Гном",
            description =
                "Любознательный народ изобретателей и магов.",

            size = CreatureSize.SMALL,
            speed = 25,

            abilityBonuses = mapOf(
                INTELLIGENCE to 2
            ),

            languages = listOf(
                "common", "gnomish"
            ),

            subraces = listOf(

                Subrace(
                    id = "forest_gnome",
                    name = "Лесной гном",
                    description =
                        "Гном, связанный с природой и иллюзиями.",

                    abilityBonuses = mapOf(
                        DEXTERITY to 1
                    )
                ),

                Subrace(
                    id = "rock_gnome",
                    name = "Скальный гном",
                    description =
                        "Гном, склонный к ремеслу и изобретательству.",

                    abilityBonuses = mapOf(
                        CONSTITUTION to 1
                    )
                )
            )
        ),

        // Полуэльф

        Race(
            id = "half_elf",
            name = "Полуэльф",
            description =
                "Народ, объединяющий человеческое и эльфийское наследие.",

            abilityBonuses = mapOf(
                CHARISMA to 2
            ),

            abilityBonusChoice = AbilityBonusChoice(
                count = 2,
                amount = 1,
                allowedAbilities =
                    Ability.entries.toSet() - CHARISMA
            ),

            languages = listOf(
                "common", "elvish"
            ),

            additionalLanguageCount = 1
        )
    )

    val classes = listOf(

        CharacterClass(
            id = "fighter",
            name = "Воин",
            hitDie = 10,
            description =
                "Мастер оружия и боевых техник.",
            savingThrows = setOf(
                STRENGTH, CONSTITUTION
            ),
            subclassSelectionLevel = 3
        ),

        CharacterClass(
            id = "wizard",
            name = "Волшебник",
            hitDie = 6,
            description =
                "Исследователь и знаток магии.",
            savingThrows = setOf(
                INTELLIGENCE, WISDOM
            ),
            subclassSelectionLevel = 2
        ),

        CharacterClass(
            id = "rogue",
            name = "Плут",
            hitDie = 8,
            description =
                "Специалист по скрытности и точным действиям.",
            savingThrows = setOf(
                DEXTERITY, INTELLIGENCE
            ),
            subclassSelectionLevel = 3
        ),

        CharacterClass(
            id = "cleric",
            name = "Жрец",
            hitDie = 8,
            description =
                "Проводник божественной магии.",
            savingThrows = setOf(
                WISDOM, CHARISMA
            ),
            subclassSelectionLevel = 1
        ),

        CharacterClass(
            id = "barbarian",
            name = "Варвар",
            hitDie = 12,
            description =
                "Выносливый боец, использующий первобытную ярость.",
            savingThrows = setOf(
                STRENGTH, CONSTITUTION
            ),
            subclassSelectionLevel = 3
        ),

        CharacterClass(
            id = "ranger",
            name = "Следопыт",
            hitDie = 10,
            description =
                "Знаток дикой природы и путешествий.",
            savingThrows = setOf(
                STRENGTH, DEXTERITY
            ),
            subclassSelectionLevel = 3
        ),

        CharacterClass(
            id = "paladin",
            name = "Паладин",
            hitDie = 10,
            description =
                "Воин, черпающий силу из своей клятвы.",
            savingThrows = setOf(
                WISDOM, CHARISMA
            ),
            subclassSelectionLevel = 3
        ),

        CharacterClass(
            id = "bard",
            name = "Бард",
            hitDie = 8,
            description =
                "Маг, использующий искусство и вдохновение.",
            savingThrows = setOf(
                DEXTERITY, CHARISMA
            ),
            subclassSelectionLevel = 3
        ),

        CharacterClass(
            id = "druid",
            name = "Друид",
            hitDie = 8,
            description =
                "Хранитель природы и её магии.",
            savingThrows = setOf(
                INTELLIGENCE, WISDOM
            ),
            subclassSelectionLevel = 2
        ),

        CharacterClass(
            id = "monk",
            name = "Монах",
            hitDie = 8,
            description =
                "Мастер дисциплины и боевых искусств.",
            savingThrows = setOf(
                STRENGTH, DEXTERITY
            ),
            subclassSelectionLevel = 3
        ),

        CharacterClass(
            id = "warlock",
            name = "Колдун",
            hitDie = 8,
            description =
                "Маг, получающий силу благодаря договору.",
            savingThrows = setOf(
                WISDOM, CHARISMA
            ),
            subclassSelectionLevel = 1
        ),

        CharacterClass(
            id = "sorcerer",
            name = "Чародей",
            hitDie = 6,
            description =
                "Обладатель врождённой магической силы.",
            savingThrows = setOf(
                CONSTITUTION, CHARISMA
            ),
            subclassSelectionLevel = 1
        )
    )

    fun raceName(id: String): String {
        return races.firstOrNull {
            it.id == id
        }?.name ?: id
    }

    fun className(id: String): String {
        return classes.firstOrNull {
            it.id == id
        }?.name ?: id
    }

    fun findRace(id: String): Race? {
        return races.firstOrNull {
            it.id == id
        }
    }

    fun findClass(id: String): CharacterClass? {
        return classes.firstOrNull {
            it.id == id
        }
    }

    fun findSubrace(
        raceId: String,
        subraceId: String
    ): Subrace? {
        return findRace(raceId)
            ?.subraces
            ?.firstOrNull {
                it.id == subraceId
            }
    }
}

