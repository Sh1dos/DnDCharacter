package com.example.dndcharacter.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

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
    val lastViewedAt: Long = 0L
)
