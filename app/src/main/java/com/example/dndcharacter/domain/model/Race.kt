
package com.example.dndcharacter.domain.model

import com.example.dndcharacter.domain.rules.Ability

enum class CreatureSize(val title: String) {
    SMALL("Маленький"),
    MEDIUM("Средний")
}

data class AbilityBonusChoice(
    val count: Int,
    val amount: Int,
    val allowedAbilities: Set<Ability>
)

data class Subrace(
    val id: String,
    val name: String,
    val description: String,

    val abilityBonuses: Map<Ability, Int> =
        emptyMap(),

    val speedOverride: Int? = null,

    val languages: List<String> =
        emptyList(),

    val bonusHpPerLevel: Int = 0,
    val additionalLanguageCount: Int = 0
)

data class Race(
    val id: String,
    val name: String,
    val description: String,

    val size: CreatureSize =
        CreatureSize.MEDIUM,

    val speed: Int = 30,

    val abilityBonuses: Map<Ability, Int> =
        emptyMap(),

    val abilityBonusChoice: AbilityBonusChoice? =
        null,

    val languages: List<String> =
        emptyList(),

    val additionalLanguageCount: Int = 0,

    val subraces: List<Subrace> =
        emptyList()
)
