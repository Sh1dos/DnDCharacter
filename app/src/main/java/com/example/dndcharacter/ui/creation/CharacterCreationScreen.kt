package com.example.dndcharacter.ui.creation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dndcharacter.data.catalog.GameCatalog
import com.example.dndcharacter.domain.model.Character
import com.example.dndcharacter.domain.rules.Ability
import com.example.dndcharacter.domain.rules.AbilityRules
import com.example.dndcharacter.domain.rules.HealthMode
import com.example.dndcharacter.ui.generator.GeneratorViewModel
import com.example.dndcharacter.ui.screens.GeneratorScreen
import com.example.dndcharacter.ui.theme.Background
import com.example.dndcharacter.ui.theme.Gold
import com.example.dndcharacter.ui.theme.Surface
import com.example.dndcharacter.ui.theme.SurfaceLight
import com.example.dndcharacter.ui.theme.TextPrimary
import com.example.dndcharacter.ui.theme.TextSecondary

@Composable
fun CharacterCreationScreen(
    onSave: (Character) -> Unit,
    onBack: () -> Unit,
    creationViewModel: CharacterCreationViewModel = viewModel(),
    generatorViewModel: GeneratorViewModel = viewModel(
        key = "character_creation_generator"
    )
) {
    val state by creationViewModel.uiState.collectAsState()

    val generatorState by
    generatorViewModel.uiState.collectAsState()

    val scrollState = rememberScrollState()

    var showExitDialog by remember {
        mutableStateOf(false)
    }

    var saving by remember {
        mutableStateOf(false)
    }

    fun handleBack() {
        if (saving) return

        if (state.step == CreationStep.BASIC_INFO) {
            showExitDialog = true
        } else {
            creationViewModel.previousStep()
        }
    }

    BackHandler {
        handleBack()
    }

    LaunchedEffect(state.step) {
        scrollState.scrollTo(0)
    }

    val generatedAbilities =
        remember(generatorState) {
            generatorViewModel.getAssignedAbilities()
        }

    val diceStep =
        state.step == CreationStep.ABILITIES &&
                state.draft.abilityInputMode ==
                AbilityInputMode.DICE

    val canContinue =
        if (diceStep) {
            generatedAbilities != null
        } else {
            state.canContinue
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp)
    ) {

        // Верхняя панель

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { handleBack() },
                enabled = !saving
            ) {
                Text(
                    text = "←",
                    color = Gold,
                    fontSize = 24.sp
                )
            }

            Text(
                text = "Создание персонажа",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(12.dp))

        CreationProgress(state.step)

        Spacer(Modifier.height(20.dp))

        // Прокручиваемая часть

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
        ) {

            Text(
                text = state.step.title,
                color = TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(20.dp))

            when (state.step) {

                CreationStep.BASIC_INFO -> {
                    BasicInfoStep(
                        draft = state.draft,
                        onNameChange =
                            creationViewModel::setName
                    )
                }

                CreationStep.RACE_AND_CLASS -> {
                    RaceAndClassStep(
                        draft = state.draft,
                        onRaceSelected =
                            creationViewModel::selectRace,
                        onClassSelected =
                            creationViewModel::selectClass
                    )
                }

                CreationStep.ABILITIES -> {
                    AbilitiesStep(
                        draft = state.draft,
                        onModeSelected = { mode ->
                            if (
                                mode !=
                                state.draft.abilityInputMode
                            ) {
                                generatorViewModel.reset()

                                creationViewModel
                                    .selectAbilityInputMode(mode)
                            }
                        },
                        onManualAbilityChange =
                            creationViewModel::setManualAbility,
                        generatorViewModel =
                            generatorViewModel,
                        onGeneratedAbilities =
                            creationViewModel::setGeneratedAbilities
                    )
                }

                CreationStep.HEALTH -> {
                    HealthStep(
                        state = state,
                        onModeSelected =
                            creationViewModel::selectHealthMode,
                        onRoll =
                            creationViewModel::rollHealth,
                        onManualHealthChange =
                            creationViewModel::setManualHealth
                    )
                }

                CreationStep.REVIEW -> {
                    ReviewStep(state.draft)
                }
            }

            Spacer(Modifier.height(20.dp))
        }

        // Нижняя панель не прокручивается

        HorizontalDivider(
            color = SurfaceLight
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { handleBack() },
                enabled = !saving,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = ButtonDefaults
                    .outlinedButtonColors(
                        contentColor = Gold
                    )
            ) {
                Text("Назад")
            }

            Button(
                onClick = {

                    if (state.step == CreationStep.REVIEW) {

                        creationViewModel
                            .buildCharacter()
                            ?.let { character ->

                                saving = true
                                onSave(character)
                            }

                    } else {

                        if (diceStep) {
                            generatedAbilities?.let {
                                creationViewModel
                                    .setGeneratedAbilities(it)
                            }
                        }

                        creationViewModel.nextStep()
                    }
                },
                enabled = canContinue && !saving,
                modifier = Modifier
                    .weight(1.5f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = Background,
                    disabledContainerColor = SurfaceLight,
                    disabledContentColor = TextSecondary
                )
            ) {
                Text(
                    text = when {
                        saving -> "Сохранение..."

                        state.step == CreationStep.REVIEW ->
                            "Создать героя"

                        else -> "Далее"
                    }
                )
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = {
                showExitDialog = false
            },
            title = {
                Text("Прервать создание?")
            },
            text = {
                Text(
                    "Несохранённые данные персонажа " +
                            "будут потеряны."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false

                        creationViewModel.reset()
                        generatorViewModel.reset()

                        onBack()
                    }
                ) {
                    Text("Выйти", color = Gold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                    }
                ) {
                    Text("Продолжить создание")
                }
            }
        )
    }
}

// Индикатор этапов

@Composable
private fun CreationProgress(
    currentStep: CreationStep
) {
    Text(
        text = "Этап ${currentStep.ordinal + 1} " +
                "из ${CreationStep.entries.size}",
        color = TextSecondary,
        fontSize = 13.sp
    )

    Spacer(Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.spacedBy(5.dp)
    ) {
        CreationStep.entries.forEach { step ->

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .background(
                        color =
                            if (
                                step.ordinal <=
                                currentStep.ordinal
                            ) Gold else SurfaceLight,

                        shape = RoundedCornerShape(4.dp)
                    )
            )
        }
    }
}

// Этап 1. Основная информация

@Composable
private fun BasicInfoStep(
    draft: CharacterDraft,
    onNameChange: (String) -> Unit
) {
    Text(
        text = "Как зовут твоего героя?",
        color = TextSecondary,
        fontSize = 15.sp
    )

    Spacer(Modifier.height(16.dp))

    OutlinedTextField(
        value = draft.name,
        onValueChange = onNameChange,
        label = {
            Text("Имя персонажа")
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(Modifier.height(20.dp))

    CreationInfoCard(
        title = "Начальный уровень",
        value = draft.level.toString(),
        description =
            "Новый персонаж начинает приключение " +
                    "на первом уровне."
    )
}

// Этап 2. Раса и класс

@Composable
private fun RaceAndClassStep(
    draft: CharacterDraft,
    onRaceSelected: (String) -> Unit,
    onClassSelected: (String) -> Unit
) {
    val selectedRace =
        GameCatalog.races.firstOrNull {
            it.id == draft.raceId
        }

    val selectedClass =
        GameCatalog.classes.firstOrNull {
            it.id == draft.classId
        }

    CreationDropdown(
        label = "Раса",
        selectedName = selectedRace?.name,
        options = GameCatalog.races.map {
            it.id to it.name
        },
        onSelected = onRaceSelected
    )

    selectedRace?.let { race ->

        Spacer(Modifier.height(10.dp))

        Text(
            text = race.description,
            color = TextSecondary,
            fontSize = 14.sp
        )
    }

    Spacer(Modifier.height(24.dp))

    CreationDropdown(
        label = "Класс",
        selectedName = selectedClass?.name,
        options = GameCatalog.classes.map {
            it.id to it.name
        },
        onSelected = onClassSelected
    )

    selectedClass?.let { characterClass ->

        Spacer(Modifier.height(10.dp))

        Text(
            text = characterClass.description,
            color = TextSecondary,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(12.dp))

        CreationInfoCard(
            title = "Кость хитов",
            value = "d${characterClass.hitDie}",
            description =
                "Используется при расчёте здоровья."
        )
    }
}

// Этап 3. Характеристики

@Composable
private fun AbilitiesStep(
    draft: CharacterDraft,
    onModeSelected: (AbilityInputMode) -> Unit,
    onManualAbilityChange: (Ability, Int?) -> Unit,
    generatorViewModel: GeneratorViewModel,
    onGeneratedAbilities: (Map<Ability, Int>) -> Unit
) {
    CreationChoiceCard(
        title = "Бросок кубиков",
        description =
            "Классический, хардкор и ультра-хардкор",
        selected =
            draft.abilityInputMode == AbilityInputMode.DICE,
        onClick = {
            onModeSelected(AbilityInputMode.DICE)
        }
    )

    Spacer(Modifier.height(10.dp))

    CreationChoiceCard(
        title = "Ручной ввод",
        description =
            "Самостоятельно задать характеристики",
        selected =
            draft.abilityInputMode == AbilityInputMode.MANUAL,
        onClick = {
            onModeSelected(AbilityInputMode.MANUAL)
        }
    )

    Spacer(Modifier.height(24.dp))

    when (draft.abilityInputMode) {

        AbilityInputMode.DICE -> {

            GeneratorScreen(
                generatorViewModel = generatorViewModel,
                onContinue = onGeneratedAbilities,
                embedded = true
            )
        }

        AbilityInputMode.MANUAL -> {

            Ability.entries.forEach { ability ->

                val value = draft.abilities[ability]

                OutlinedTextField(
                    value = value?.toString() ?: "",
                    onValueChange = { input ->

                        if (input.isEmpty()) {

                            onManualAbilityChange(
                                ability,
                                null
                            )

                        } else if (
                            input.length <= 2 &&
                            input.all { it.isDigit() }
                        ) {

                            onManualAbilityChange(
                                ability,
                                input.toIntOrNull()
                            )
                        }
                    },
                    label = {
                        Text(ability.title)
                    },
                    supportingText = {
                        if (value != null && value in 1..20) {

                            val modifier =
                                AbilityRules.modifier(value)

                            Text(
                                "Модификатор: " +
                                        formatModifier(modifier)
                            )

                        } else {
                            Text("Допустимое значение: 1–20")
                        }
                    },
                    isError =
                        value != null && value !in 1..20,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

// Этап 4. Здоровье

@Composable
private fun HealthStep(
    state: CharacterCreationUiState,
    onModeSelected: (HealthMode) -> Unit,
    onRoll: () -> Unit,
    onManualHealthChange: (Int?) -> Unit
) {
    val hitDie =
        GameCatalog.classes.firstOrNull {
            it.id == state.draft.classId
        }?.hitDie ?: return

    val constitution =
        state.draft.abilities[
            Ability.CONSTITUTION
        ] ?: return

    val constitutionModifier =
        AbilityRules.modifier(constitution)

    CreationInfoCard(
        title = "Кость хитов класса",
        value = "d$hitDie",
        description =
            "Телосложение: $constitution " +
                    "(${formatModifier(constitutionModifier)})"
    )

    Spacer(Modifier.height(20.dp))

    HealthMode.entries.forEach { mode ->

        val description = when (mode) {

            HealthMode.STANDARD ->
                "Максимум кости хитов + модификатор"

            HealthMode.RANDOM ->
                "Бросок кости хитов + модификатор (Homebrew)"

            HealthMode.MANUAL ->
                "Самостоятельно задать здоровье"
        }

        CreationChoiceCard(
            title = mode.title,
            description = description,
            selected = state.healthMode == mode,
            onClick = {
                onModeSelected(mode)
            }
        )

        Spacer(Modifier.height(10.dp))
    }

    Spacer(Modifier.height(10.dp))

    when (state.healthMode) {

        HealthMode.STANDARD -> {

            Text(
                text = "$hitDie " +
                        formatModifier(constitutionModifier),
                color = TextSecondary
            )
        }

        HealthMode.RANDOM -> {

            Button(
                onClick = onRoll,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = Background
                )
            ) {
                Text(
                    if (state.healthRoll == null) {
                        "Бросить d$hitDie"
                    } else {
                        "Перебросить d$hitDie"
                    }
                )
            }

            state.healthRoll?.let { roll ->

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "Выпало: $roll " +
                            formatModifier(constitutionModifier),
                    color = Gold,
                    fontSize = 18.sp
                )
            }
        }

        HealthMode.MANUAL -> {

            OutlinedTextField(
                value = state.draft.maxHp
                    ?.toString() ?: "",

                onValueChange = { input ->

                    if (input.isEmpty()) {
                        onManualHealthChange(null)

                    } else if (
                        input.length <= 6 &&
                        input.all { it.isDigit() }
                    ) {
                        onManualHealthChange(
                            input.toIntOrNull()
                        )
                    }
                },

                label = {
                    Text("Максимальное здоровье")
                },

                isError =
                    state.draft.maxHp?.let {
                        it <= 0
                    } == true,

                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),

                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    Spacer(Modifier.height(20.dp))

    CreationInfoCard(
        title = "Максимальное здоровье",
        value = state.draft.maxHp?.let {
            "$it HP"
        } ?: "—",
        description =
            "При создании текущее здоровье " +
                    "равно максимальному."
    )
}

// Этап 5. Итоговая проверка

@Composable
private fun ReviewStep(
    draft: CharacterDraft
) {
    val raceName =
        GameCatalog.races.firstOrNull {
            it.id == draft.raceId
        }?.name ?: "—"

    val className =
        GameCatalog.classes.firstOrNull {
            it.id == draft.classId
        }?.name ?: "—"

    CreationInfoCard(
        title = "Твой герой",
        value = draft.name.trim(),
        description =
            "$raceName · $className · " +
                    "Уровень ${draft.level}"
    )

    Spacer(Modifier.height(20.dp))

    Ability.entries.chunked(2).forEach { abilities ->

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            abilities.forEach { ability ->

                val score = draft.abilities[ability]

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            Surface,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(14.dp),
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(
                        text = ability.title,
                        color = TextSecondary,
                        fontSize = 13.sp
                    )

                    Text(
                        text = score?.toString() ?: "—",
                        color = Gold,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = score?.let {
                            formatModifier(
                                AbilityRules.modifier(it)
                            )
                        } ?: "—",
                        color = TextPrimary
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
    }

    Spacer(Modifier.height(10.dp))

    CreationInfoCard(
        title = "Здоровье",
        value = "${draft.maxHp} / ${draft.maxHp} HP",
        description = "Персонаж готов к приключению."
    )
}

// Общие компоненты

@Composable
private fun CreationDropdown(
    label: String,
    selectedName: String?,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    Text(
        text = label,
        color = TextSecondary,
        fontSize = 14.sp
    )

    Spacer(Modifier.height(8.dp))

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Surface,
                    RoundedCornerShape(12.dp)
                )
                .clickable {
                    expanded = true
                }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = selectedName ?: "Выбрать",
                color = if (selectedName == null) {
                    TextSecondary
                } else {
                    TextPrimary
                },
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "⌄",
                color = Gold,
                fontSize = 20.sp
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            modifier = Modifier
                .heightIn(max = 320.dp)
        ) {

            options.forEach { (id, name) ->

                DropdownMenuItem(
                    text = {
                        Text(name)
                    },
                    onClick = {
                        onSelected(id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun CreationChoiceCard(
    title: String,
    description: String,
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
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = description,
                color = TextSecondary,
                fontSize = 12.sp
            )
        }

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
private fun CreationInfoCard(
    title: String,
    value: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Surface,
                RoundedCornerShape(12.dp)
            )
            .padding(16.dp)
    ) {

        Text(
            text = title,
            color = TextSecondary,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = value,
            color = Gold,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = description,
            color = TextSecondary,
            fontSize = 13.sp
        )
    }
}

private fun formatModifier(
    modifier: Int
): String {
    return if (modifier >= 0) {
        "+$modifier"
    } else {
        modifier.toString()
    }
}
