package com.example.dndcharacter.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,
    val raceId: String,
    val classId: String,

    val level: Int,
    val experience: Int,

    val strength: Int,
    val dexterity: Int,
    val constitution: Int,
    val intelligence: Int,
    val wisdom: Int,
    val charisma: Int,

    val currentHp: Int,
    val maxHp: Int,
    val lastViewedAt: Long = 0L,

    val subraceId: String? = null,

    @ColumnInfo(defaultValue = "0")
    val racialStrengthBonus: Int = 0,

    @ColumnInfo(defaultValue = "0")
    val racialDexterityBonus: Int = 0,

    @ColumnInfo(defaultValue = "0")
    val racialConstitutionBonus: Int = 0,

    @ColumnInfo(defaultValue = "0")
    val racialIntelligenceBonus: Int = 0,

    @ColumnInfo(defaultValue = "0")
    val racialWisdomBonus: Int = 0,

    @ColumnInfo(defaultValue = "0")
    val racialCharismaBonus: Int = 0,
    val extraLanguageIds: String? = null,
    val dragonAncestryId: String? = null,
    val subclassId: String? = null,
    val fightingStyleId: String? = null,
    val classChoiceIds: String? = null,
    val skillIds: String? = null,
    val featId: String? = null,
    val playState: String? = null,
    @ColumnInfo(defaultValue = "''") val journal: String = "",
    @ColumnInfo(defaultValue = "''") val appliedActions: String = ""

)
