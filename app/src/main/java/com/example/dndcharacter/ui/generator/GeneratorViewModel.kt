package com.example.dndcharacter.ui.generator

import androidx.lifecycle.ViewModel
import com.example.dndcharacter.domain.rules.Ability
import com.example.dndcharacter.domain.rules.AbilityRules
import com.example.dndcharacter.domain.rules.RollMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GeneratorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GeneratorUiState())

    val uiState = _uiState.asStateFlow()

    fun selectMode(mode: RollMode) {
        _uiState.update { state ->
            if (state.mode == mode) {
                state
            } else {
                GeneratorUiState(mode = mode)
            }
        }
    }


    fun rollAbilities() {

        val mode = _uiState.value.mode

        val detailedRolls =
            AbilityRules.rollAllDetailed(mode)

        val assignments =
            if (mode == RollMode.ULTRA_HARDCORE) {
                Ability.entries.mapIndexed { index, ability ->
                    ability to index
                }.toMap()
            } else {
                emptyMap()
            }

        _uiState.value = GeneratorUiState(
            mode = mode,
            detailedRolls = detailedRolls,
            assignments = assignments
        )
    }


    fun selectRoll(index: Int) {
        _uiState.update { state ->

            if (!state.canAssignManually ||
                index !in state.rolls.indices ||
                state.isRollUsed(index)
            ) {
                return@update state
            }

            state.copy(
                selectedRollIndex =
                    if (state.selectedRollIndex == index) {
                        null
                    } else {
                        index
                    }
            )
        }
    }

    fun assignAbility(ability: Ability) {
        _uiState.update { state ->

            if (!state.canAssignManually) {
                return@update state
            }

            val selectedIndex = state.selectedRollIndex

            if (selectedIndex == null) {
                return@update state.copy(
                    assignments = state.assignments - ability
                )
            }

            if (selectedIndex !in state.rolls.indices ||
                state.isRollUsed(selectedIndex)
            ) {
                return@update state
            }

            state.copy(
                assignments = state.assignments +
                        (ability to selectedIndex),
                selectedRollIndex = null
            )
        }
    }

    fun getAssignedAbilities(): Map<Ability, Int>? {
        val state = _uiState.value

        if (!state.isComplete) {
            return null
        }

        val assignment = Ability.entries.map { ability ->
            state.assignments.getValue(ability)
        }

        return AbilityRules.assignAbilities(
            values = state.rolls,
            mode = state.mode,
            assignment = assignment
        )
    }

    fun importState(state: GeneratorUiState) {
        _uiState.value = state.copy(selectedRollIndex = null)
    }

    fun reset() {
        _uiState.update { state ->
            GeneratorUiState(mode = state.mode)
        }
    }
}
