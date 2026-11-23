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
    val maxHp: Int
)