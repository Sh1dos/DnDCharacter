package com.example.dndcharacter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dndcharacter.domain.rules.Ability
import com.example.dndcharacter.domain.rules.AbilityRules
import com.example.dndcharacter.domain.rules.RollMode
import com.example.dndcharacter.ui.generator.GeneratorViewModel
import com.example.dndcharacter.ui.theme.Background
import com.example.dndcharacter.ui.theme.Gold
import com.example.dndcharacter.ui.theme.Surface
import com.example.dndcharacter.ui.theme.SurfaceLight
import com.example.dndcharacter.ui.theme.TextPrimary
import com.example.dndcharacter.ui.theme.TextSecondary
import com.example.dndcharacter.ui.components.DiceRollCard
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextDecoration

@Composable
fun GeneratorScreen(
    onContinue: (Map<Ability, Int>) -> Unit = {},
    generatorViewModel: GeneratorViewModel = viewModel(),
    embedded: Boolean = false
) {
    val state by generatorViewModel.uiState.collectAsState()

    var showRerollDialog by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = if (embedded) {
            Modifier.fillMaxWidth()
        } else {
            Modifier
                .fillMaxSize()
                .background(Background)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        }
    ) {
        Spacer(Modifier.height(28.dp))

        if (!embedded) {
            Text(
                text = "Создание героя",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Судьба начинается с броска кубиков.",
                fontSize = 14.sp,
                color = TextSecondary
            )

            Spacer(Modifier.height(28.dp))
        }

        GeneratorSectionTitle("Режим генерации")

        Spacer(Modifier.height(12.dp))

        RollMode.entries.forEach { mode ->
            RollModeCard(
                mode = mode,
                selected = state.mode == mode,
                onClick = {
                    generatorViewModel.selectMode(mode)
                }
            )

            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                if (state.hasRolled) {
                    showRerollDialog = true
                } else {
                    generatorViewModel.rollAbilities()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Gold,
                contentColor = Background
            )
        ) {
            Text(
                text = if (state.hasRolled) {
                    "Перебросить кубики"
                } else {
                    "Бросить кубики"
                },
                fontWeight = FontWeight.Bold
            )
        }

        if (state.hasRolled) {

            Spacer(Modifier.height(28.dp))

            GeneratorSectionTitle("Результаты бросков")

            Spacer(Modifier.height(12.dp))


            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.detailedRolls.forEachIndexed { index, roll ->

                    val label =
                        if (state.canAssignManually) {
                            "Бросок №${index + 1}"
                        } else {
                            Ability.entries[index].title
                        }

                    DiceRollCard(
                        label = label,
                        roll = roll,
                        selected = false,
                        used = false,
                        enabled = false,
                        onClick = {}
                    )
                }
            }


            Spacer(Modifier.height(24.dp))

            GeneratorSectionTitle(
                "Распределение характеристик"
            )

            Spacer(Modifier.height(8.dp))


            if (state.hasRolled && state.canAssignManually) {

                Text(
                    text = "Выбери значение, затем характеристику",
                    color = TextSecondary,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    state.rolls.forEachIndexed { index, value ->

                        CompactRollCard(
                            value = value,
                            selected = state.selectedRollIndex == index,
                            used = state.isRollUsed(index),
                            onClick = {
                                generatorViewModel.selectRoll(index)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
            }


            Ability.entries.chunked(2).forEach { abilities ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {
                    abilities.forEach { ability ->

                        AbilityAssignmentCard(
                            ability = ability,
                            score = state.scoreFor(ability),
                            enabled = state.canAssignManually,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                generatorViewModel
                                    .assignAbility(ability)
                            }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Распределено: " +
                        "${state.assignments.size} / " +
                        "${Ability.entries.size}",
                color = if (state.isComplete) {
                    Gold
                } else {
                    TextSecondary
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(16.dp))

            if (!embedded) {
                Button(
                    onClick = {
                        generatorViewModel
                            .getAssignedAbilities()
                            ?.let(onContinue)
                    },
                    enabled = state.isComplete,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold,
                        contentColor = Background,
                        disabledContainerColor = SurfaceLight,
                        disabledContentColor = TextSecondary
                    )
                ) {
                    Text(
                        text = if (embedded) {
                            "Подтвердить характеристики"
                        } else {
                            "Продолжить создание"
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(28.dp))
    }

    if (showRerollDialog) {
        AlertDialog(
            onDismissRequest = {
                showRerollDialog = false
            },
            title = {
                Text("Перебросить кубики?")
            },
            text = {
                Text(
                    "Текущие результаты и распределение " +
                            "характеристик будут потеряны."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        generatorViewModel.rollAbilities()
                        showRerollDialog = false
                    }
                ) {
                    Text("Перебросить", color = Gold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showRerollDialog = false
                    }
                ) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun GeneratorSectionTitle(
    text: String
) {
    Text(
        text = text,
        fontSize = 19.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )
}

@Composable
private fun RollModeCard(
    mode: RollMode,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface, shape)
            .border(
                width = 1.dp,
                color = if (selected) Gold else SurfaceLight,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = mode.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Gold else TextPrimary
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = mode.description,
                fontSize = 12.sp,
                color = TextSecondary
            )
        }

        Spacer(Modifier.width(10.dp))

        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(
                selectedColor = Gold,
                unselectedColor = TextSecondary
            )
        )
    }
}

@Composable
private fun AbilityAssignmentCard(
    ability: Ability,
    score: Int?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)

    val abilityModifier = score?.let {
        AbilityRules.modifier(it)
    }

    Column(
        modifier = modifier
            .background(Surface, shape)
            .border(
                width = 1.dp,
                color = if (score != null) {
                    Gold.copy(alpha = 0.5f)
                } else {
                    SurfaceLight
                },
                shape = shape
            )
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = ability.title,
            color = TextSecondary,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = score?.toString() ?: "—",
            color = Gold,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = abilityModifier?.let {
                if (it >= 0) "+$it" else it.toString()
            } ?: "—",
            color = TextSecondary,
            fontSize = 14.sp
        )
    }
}


@Composable
private fun CompactRollCard(
    value: Int,
    selected: Boolean,
    used: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)

    val backgroundColor = when {
        selected -> Gold
        used -> Background
        else -> SurfaceLight
    }

    val textColor = when {
        selected -> Background
        used -> TextSecondary.copy(alpha = 0.4f)
        else -> Gold
    }

    Box(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = if (selected) Gold else SurfaceLight,
                shape = shape
            )
            .clickable(
                enabled = !used,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value.toString(),
            color = textColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textDecoration = if (used) {
                TextDecoration.LineThrough
            } else {
                TextDecoration.None
            }
        )
    }
}

