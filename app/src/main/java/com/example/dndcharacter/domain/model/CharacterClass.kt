package com.example.dndcharacter.domain.model

data class CharacterClass(
    val id: String,
    val name: String,
    val hitDie: Int,
    val description: String
)
