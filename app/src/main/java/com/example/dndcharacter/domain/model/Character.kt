package com.example.dndcharacter.domain.model

data class Character(
    val id: Long = 0,
    val name: String,
    val raceId: String,
    val classId: String,
    val level: Int = 1,
    val experience: Int = 0,
    val strength: Int,
    val dexterity: Int,
    val constitution: Int,
    val intelligence: Int,
    val wisdom: Int,
    val charisma: Int,
    val currentHp: Int,
    val maxHp: Int,

    val subraceId: String? = null,

    val racialStrengthBonus: Int = 0,
    val racialDexterityBonus: Int = 0,
    val racialConstitutionBonus: Int = 0,
    val racialIntelligenceBonus: Int = 0,
    val racialWisdomBonus: Int = 0,
    val racialCharismaBonus: Int = 0,
    val extraLanguageIds: String? = null,
    val dragonAncestryId: String? = null,
    val subclassId: String? = null,
    val fightingStyleId: String? = null,
    val classChoiceIds: String? = null,
    val skillIds: String? = null,
    val featId: String? = null,
    val playState: String? = null,
    val journal: String = ""
)