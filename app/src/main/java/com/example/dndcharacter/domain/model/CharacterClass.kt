package com.example.dndcharacter.domain.model

import com.example.dndcharacter.domain.rules.Ability

data class CharacterClass(
    val id: String,
    val name: String,
    val hitDie: Int,
    val description: String,

    val savingThrows: Set<Ability> =
        emptySet(),

    val subclassSelectionLevel: Int = 3
)
