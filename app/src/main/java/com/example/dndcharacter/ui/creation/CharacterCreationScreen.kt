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
import com.example.dndcharacter.data.catalog.RacialChoiceCatalog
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
import com.example.dndcharacter.ui.components.FeatureSection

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

            generatedAbilities?.let { abilities ->

                state.draft.copy(
                    abilities = abilities
                ).hasCompleteAbilities

            } ?: false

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
                            creationViewModel::selectClass,

                        onSubraceSelected =
                            creationViewModel::selectSubrace,

                        onRacialBonusToggle =
                            creationViewModel::toggleRacialBonus,
                        onLanguageToggle = creationViewModel::toggleLanguage,
                        onDragonSelected = creationViewModel::selectDragon,
                        onSubclassSelected = creationViewModel::selectSubclass,
                        onStyleSelected = creationViewModel::selectFightingStyle,
                        onClassChoice = creationViewModel::selectClassChoice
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
                    val previewAbilities =
                        if (
                            state.draft.abilityInputMode ==
                            AbilityInputMode.DICE
                        ) {

                            Ability.entries.mapNotNull { ability ->

                                generatorState.scoreFor(ability)?.let {
                                    ability to it
                                }

                            }.toMap()

                        } else {
                            state.draft.abilities
                        }

                    FinalAbilitiesPreview(
                        baseAbilities = previewAbilities,
                        bonuses = state.draft.racialBonuses
                    )
                }

                CreationStep.PROFICIENCIES -> {
                    ProficiencyStep(state.draft, creationViewModel::toggleSkill, creationViewModel::selectFeat)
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
    onClassSelected: (String) -> Unit,
    onSubraceSelected: (String) -> Unit,
    onRacialBonusToggle: (Ability) -> Unit,
    onLanguageToggle: (String) -> Unit,
    onDragonSelected: (String) -> Unit,
    onSubclassSelected: (String) -> Unit,
    onStyleSelected: (String) -> Unit,
    onClassChoice: (String, String) -> Unit
) {

    val race = draft.race
    val subrace = draft.subrace
    val characterClass = draft.characterClass

    CreationDropdown(
        label = "Раса",
        selectedName = race?.name,
        options = GameCatalog.races.map {
            it.id to it.name
        },
        onSelected = onRaceSelected
    )

    race?.let { selectedRace ->

        Spacer(Modifier.height(10.dp))

        Text(
            text = selectedRace.description,
            color = TextSecondary,
            fontSize = 14.sp
        )

        RacialBonusText(
            selectedRace.abilityBonuses
        )

        if (selectedRace.subraces.isNotEmpty()) {

            Spacer(Modifier.height(20.dp))

            CreationDropdown(
                label = "Подраса",
                selectedName = subrace?.name,

                options = selectedRace.subraces.map {
                    it.id to it.name
                },

                onSelected = onSubraceSelected
            )

            subrace?.let { selectedSubrace ->

                Spacer(Modifier.height(10.dp))

                Text(
                    text = selectedSubrace.description,
                    color = TextSecondary,
                    fontSize = 14.sp
                )

                RacialBonusText(
                    selectedSubrace.abilityBonuses
                )

                if (
                    selectedSubrace.bonusHpPerLevel > 0
                ) {

                    Text(
                        text = "+${selectedSubrace.bonusHpPerLevel} " +
                                "HP за уровень",
                        color = Gold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        selectedRace.abilityBonusChoice?.let { choice ->

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Дополнительные характеристики",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Выбери ${choice.count} " +
                        "характеристики для бонуса " +
                        "+${choice.amount}",
                color = TextSecondary,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(10.dp))

            choice.allowedAbilities.forEach { ability ->

                val selected =
                    ability in draft.selectedRacialBonuses

                val enabled = selected ||
                        draft.selectedRacialBonuses.size <
                        choice.count

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = enabled) {
                            onRacialBonusToggle(ability)
                        },
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Checkbox(
                        checked = selected,
                        enabled = enabled,
                        onCheckedChange = {
                            onRacialBonusToggle(ability)
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Gold,
                            checkmarkColor = Background
                        )
                    )

                    Text(
                        text = ability.title,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "+${choice.amount}",
                        color = Gold
                    )
                }
            }

            Text(
                text = "Выбрано: " +
                        "${draft.selectedRacialBonuses.size}" +
                        " / ${choice.count}",
                color = TextSecondary,
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(16.dp))

        CreationInfoCard(
            title = "Скорость передвижения",
            value = "${draft.speed} фт.",
            description =
                "Размер: ${selectedRace.size.title}"
        )

        Spacer(Modifier.height(16.dp))
        RacialChoices(draft, onLanguageToggle, onDragonSelected)
        if (draft.hasValidRaceSelection) {

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Итоговые расовые бонусы",
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            RacialBonusText(draft.racialBonuses)
        }
    }

    Spacer(Modifier.height(24.dp))

    CreationDropdown(
        label = "Класс",
        selectedName = characterClass?.name,
        options = GameCatalog.classes.map {
            it.id to it.name
        },
        onSelected = onClassSelected
    )

    characterClass?.let { selectedClass ->

        Spacer(Modifier.height(10.dp))

        Text(
            text = selectedClass.description,
            color = TextSecondary,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(12.dp))

        CreationInfoCard(
            title = "Кость хитов",
            value = "d${selectedClass.hitDie}",
            description =
                "Подкласс выбирается на уровне " +
                        "${selectedClass.subclassSelectionLevel}"
        )
    }

    ClassSelection(draft, onSubclassSelected)
    FightingStyleSelection(draft.classId, draft.level, draft.fightingStyleId, onStyleSelected)
    ClassChoiceFields(draft.choiceDefinitions, draft.classChoices, onClassChoice)
    ClassSummary(draft)
    if (draft.racialFeatures.isNotEmpty()) {

        Spacer(Modifier.height(24.dp))

        FeatureSection(
            title = "Расовые особенности",
            features = draft.racialFeatures
        )
    }

    if (draft.upcomingRacialFeatures.isNotEmpty()) {

        Spacer(Modifier.height(20.dp))

        FeatureSection(
            title = "Будущие особенности",
            features = draft.upcomingRacialFeatures,
            locked = true
        )
    }
}

@Composable
private fun RacialBonusText(
    bonuses: Map<Ability, Int>
) {

    bonuses.filterValues {
        it != 0
    }.forEach { (ability, bonus) ->

        Spacer(Modifier.height(4.dp))

        Text(
            text = "${ability.title}: " +
                    formatModifier(bonus),
            color = Gold,
            fontSize = 14.sp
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

                val racialBonus =
                    draft.racialBonuses[ability] ?: 0

                val maxBase = 20 - racialBonus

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

                        if (value != null && value in 1..maxBase) {

                            val finalValue = value + racialBonus

                            val modifier =
                                AbilityRules.modifier(finalValue)

                            Text(
                                "Итог: $finalValue " +
                                        "(${formatModifier(modifier)})"
                            )

                        } else {

                            Text(
                                "Базовое значение: 1–$maxBase"
                            )
                        }
                    },
                    isError =
                        value != null && value !in 1..maxBase,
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
        state.draft.finalAbilities[
            Ability.CONSTITUTION
        ] ?: return

    val constitutionModifier =
        AbilityRules.modifier(constitution)

    val racialHealthBonus =
        state.draft.racialHealthBonus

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
                "Самостоятельно задать итоговое здоровье"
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

    // Отображение расового бонуса здоровья

    if (
        racialHealthBonus > 0 &&
        state.healthMode != HealthMode.MANUAL
    ) {

        Text(
            text = "Расовый бонус здоровья: " +
                    "+$racialHealthBonus HP",
            color = Gold,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(10.dp))
    }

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
        draft.subrace?.name
            ?: draft.race?.name
            ?: "—"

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

    Text("Языки: " + RacialChoiceCatalog.languageNames(draft.baseLanguages + draft.extraLanguages), color = TextPrimary)
    draft.dragon?.let { Text("${it.name}: ${it.description}", color = TextPrimary) }
    Spacer(Modifier.height(20.dp))

    Ability.entries.chunked(2).forEach { abilities ->

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            abilities.forEach { ability ->

                val score = draft.finalAbilities[ability]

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

    ClassSummary(draft)
    if (draft.racialFeatures.isNotEmpty()) {

        Spacer(Modifier.height(24.dp))

        FeatureSection(
            title = "Расовые особенности",
            features = draft.racialFeatures
        )
    }

    if (draft.upcomingRacialFeatures.isNotEmpty()) {

        Spacer(Modifier.height(20.dp))

        FeatureSection(
            title = "Будущие особенности",
            features = draft.upcomingRacialFeatures,
            locked = true
        )
    }
}

// Общие компоненты

@Composable
internal fun CreationDropdown(
    label: String,
    selectedName: String?,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
    selectedIds: Set<String>? = null,
    selectionLimitReached: Boolean = false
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
                        Text(if (selectedIds != null && id in selectedIds) "✓ $name" else name)
                    },
                    enabled = selectedIds == null || !selectionLimitReached || id in selectedIds,
                    onClick = {
                        onSelected(id)
                        if (selectedIds == null) expanded = false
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


@Composable
private fun FinalAbilitiesPreview(
    baseAbilities: Map<Ability, Int>,
    bonuses: Map<Ability, Int>
) {

    Spacer(Modifier.height(20.dp))

    Text(
        text = "Итоговые характеристики",
        color = TextPrimary,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(12.dp))

    Ability.entries.chunked(2).forEach { abilities ->

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            abilities.forEach { ability ->

                val base = baseAbilities[ability]

                val bonus =
                    bonuses[ability] ?: 0

                val final =
                    base?.let { it + bonus }

                val valid =
                    final == null || final in 1..20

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
                        text = final?.toString() ?: "—",

                        color = if (valid) {
                            Gold
                        } else {
                            MaterialTheme.colorScheme.error
                        },

                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = if (base == null) {
                            "Не назначено"
                        } else {
                            "$base ${formatModifier(bonus)}"
                        },

                        color = TextSecondary,
                        fontSize = 13.sp
                    )

                    final?.let { score ->

                        Text(
                            text = formatModifier(
                                AbilityRules.modifier(score)
                            ),
                            color = TextPrimary
                        )
                    }

                    if (!valid) {

                        Text(
                            text = "Максимум 20",
                            color =
                                MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
    }
}
