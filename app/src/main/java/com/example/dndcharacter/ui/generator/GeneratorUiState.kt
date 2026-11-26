
package com.example.dndcharacter.ui.generator

import com.example.dndcharacter.domain.model.DiceRoll
import com.example.dndcharacter.domain.rules.Ability
import com.example.dndcharacter.domain.rules.RollMode

data class GeneratorUiState(
    val mode: RollMode = RollMode.CLASSIC,
    val detailedRolls: List<DiceRoll> = emptyList(),
    val assignments: Map<Ability, Int> = emptyMap(),
    val selectedRollIndex: Int? = null
) {

    val rolls: List<Int>
        get() = detailedRolls.map { it.result }

    val hasRolled: Boolean
        get() = detailedRolls.size == Ability.entries.size

    val isComplete: Boolean
        get() = hasRolled &&
                assignments.size == Ability.entries.size &&
                assignments.values.toSet() ==
                detailedRolls.indices.toSet()

    val canAssignManually: Boolean
        get() = mode != RollMode.ULTRA_HARDCORE

    fun scoreFor(ability: Ability): Int? {
        return assignments[ability]?.let { index ->
            detailedRolls.getOrNull(index)?.result
        }
    }

    fun isRollUsed(index: Int): Boolean {
        return index in assignments.values
    }
}

