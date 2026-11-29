
package com.example.dndcharacter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.example.dndcharacter.data.catalog.GameCatalog
import com.example.dndcharacter.domain.model.Character
import com.example.dndcharacter.ui.theme.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun CharacterEditorScreen(
    character: Character,
    onSave: (Character) -> Unit,
    onBack: () -> Unit
) {
    val classes = GameCatalog.classes

    var name by rememberSaveable(character.id) {
        mutableStateOf(character.name)
    }

    var classId by rememberSaveable(character.id) {
        mutableStateOf(character.classId)
    }

    var fightingStyleId by rememberSaveable(character.id) { mutableStateOf(character.fightingStyleId) }
    var rawChoices by rememberSaveable(character.id) { mutableStateOf(character.classChoiceIds.orEmpty()) }
    var subclassId by rememberSaveable(character.id) { mutableStateOf(character.subclassId) }

    var level by rememberSaveable(character.id) {
        mutableStateOf((character.level).toString())
    }

    var experience by rememberSaveable(character.id) {
        mutableStateOf((character.experience).toString())
    }

    var strength by rememberSaveable(character.id) {
        mutableStateOf((character.strength).toString())
    }

    var dexterity by rememberSaveable(character.id) {
        mutableStateOf((character.dexterity).toString())
    }

    var constitution by rememberSaveable(character.id) {
        mutableStateOf((character.constitution).toString())
    }

    var intelligence by rememberSaveable(character.id) {
        mutableStateOf((character.intelligence).toString())
    }

    var wisdom by rememberSaveable(character.id) {
        mutableStateOf((character.wisdom).toString())
    }

    var charisma by rememberSaveable(character.id) {
        mutableStateOf((character.charisma).toString())
    }

    var maxHp by rememberSaveable(character.id) {
        mutableStateOf((character.maxHp).toString())
    }

    var currentHp by rememberSaveable(character.id) {
        mutableStateOf((character.currentHp).toString())
    }

    val abilityValues = listOf(
        strength, dexterity, constitution,
        intelligence, wisdom, charisma
    ).map { it.toIntOrNull() }

    val choiceCatalog = com.example.dndcharacter.data.catalog.ClassChoiceCatalog
    val definitions = choiceCatalog.choices(classId, subclassId, level.toIntOrNull() ?: 0, fightingStyleId)
    val choices = choiceCatalog.normalize(definitions, choiceCatalog.decode(rawChoices))
    val unchangedChoices = classId == character.classId && subclassId == character.subclassId && level.toIntOrNull() == character.level && fightingStyleId == character.fightingStyleId && rawChoices == character.classChoiceIds.orEmpty()
    val valid = (unchangedChoices || choiceCatalog.valid(definitions, choices)) && name.isNotBlank() &&
            (level.toIntOrNull()?.let { n -> (classId == character.classId && n == character.level && fightingStyleId == character.fightingStyleId) || com.example.dndcharacter.data.catalog.FightingStyleCatalog.valid(classId, n, fightingStyleId?.takeIf { id -> com.example.dndcharacter.data.catalog.FightingStyleCatalog.options(classId, n).any { it.id == id } }) } == true) &&
            level.toIntOrNull()?.let { it in 1..20 && ((classId == character.classId && it == character.level) || com.example.dndcharacter.data.catalog.ClassFeatureCatalog.valid(classId, subclassId?.takeIf { id -> com.example.dndcharacter.data.catalog.ClassFeatureCatalog.valid(classId, id, it) }, it)) } == true &&
            experience.toIntOrNull()?.let { it >= 0 } == true &&
            abilityValues.all { it != null && it in 1..20 } &&
            maxHp.toIntOrNull()?.let { it > 0 } == true &&
            currentHp.toIntOrNull()?.let {
                it >= 0 && it <= (maxHp.toIntOrNull() ?: 0)
            } == true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Назад", color = Gold)
        }

        Text(
            "Редактирование",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Имя персонажа") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text
            )
        )

        Text("Раса", color = TextSecondary, fontSize = 13.sp)
        Text(
            character.subraceId?.let { GameCatalog.findSubrace(character.raceId, it)?.name }
                ?: GameCatalog.raceName(character.raceId),
            color = Gold
        )
        Text("Раса сохраняется без изменений", color = TextSecondary, fontSize = 12.sp)

        CatalogDropdown(
            title = "Класс",
            selectedId = classId,
            options = classes.map { it.id to it.name },
            onSelected = { if (classId != it) { classId = it; subclassId = null; fightingStyleId = null; rawChoices = "" } }
        )

        Text(
            "Прогресс",
            color = Gold,
            fontWeight = FontWeight.Bold
        )

        NumberField("Уровень", level) { level = it }
        com.example.dndcharacter.ui.creation.FightingStyleSelection(classId, level.toIntOrNull() ?: 0, fightingStyleId) { fightingStyleId = it }
        val cls = GameCatalog.findClass(classId)
        if (cls != null && (level.toIntOrNull() ?: 0) >= cls.subclassSelectionLevel) {
            com.example.dndcharacter.ui.creation.CreationDropdown("Подкласс", com.example.dndcharacter.data.catalog.ClassFeatureCatalog.find(classId, subclassId)?.name,
                com.example.dndcharacter.data.catalog.ClassFeatureCatalog.options(classId).map { it.id to it.name }, { if (subclassId != it) { subclassId = it; rawChoices = "" } })
        }
        com.example.dndcharacter.ui.creation.ClassChoiceFields(definitions, choices) { key, value -> rawChoices = choiceCatalog.encode(choices + (key to value)) }
        NumberField("Опыт", experience) { experience = it }

        Text(
            "Характеристики",
            color = Gold,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp
        )

        NumberField("Сила", strength) { strength = it }
        NumberField("Ловкость", dexterity) { dexterity = it }
        NumberField("Телосложение", constitution) {
            constitution = it
        }
        NumberField("Интеллект", intelligence) {
            intelligence = it
        }
        NumberField("Мудрость", wisdom) { wisdom = it }
        NumberField("Харизма", charisma) { charisma = it }

        Text(
            "Здоровье",
            color = Gold,
            fontWeight = FontWeight.Bold
        )

        NumberField("Максимальные HP", maxHp) {
            maxHp = it
        }

        NumberField("Текущие HP", currentHp) {
            currentHp = it
        }

        Button(
            enabled = valid,
            onClick = {
                onSave(
                    character.copy(
                        name = name.trim(),
                        classId = classId,
                        skillIds = character.skillIds.takeIf { classId == character.classId },
                        classChoiceIds = if (unchangedChoices) character.classChoiceIds else choiceCatalog.encode(choices),
                        fightingStyleId = fightingStyleId?.takeIf { com.example.dndcharacter.data.catalog.FightingStyleCatalog.valid(classId, level.toInt(), it) },
                        subclassId = subclassId?.takeIf { com.example.dndcharacter.data.catalog.ClassFeatureCatalog.valid(classId, it, level.toInt()) },
                        level = level.toInt(),
                        experience = experience.toInt(),
                        strength = strength.toInt(),
                        dexterity = dexterity.toInt(),
                        constitution = constitution.toInt(),
                        intelligence = intelligence.toInt(),
                        wisdom = wisdom.toInt(),
                        charisma = charisma.toInt(),
                        currentHp = currentHp.toInt(),
                        maxHp = maxHp.toInt()
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Gold,
                contentColor = Background
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Сохранить персонажа")
        }

        if (!valid) {
            Text(
                "Проверьте имя и числовые значения. " +
                        "Характеристики: 1–20, уровень: 1–20.",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun NumberField(
    label: String,
    value: String,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = { newValue ->
            if (newValue.all { it.isDigit() }) {
                onChange(newValue)
            }
        },
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions =
            androidx.compose.foundation.text.KeyboardOptions(
                keyboardType =
                    androidx.compose.ui.text.input.KeyboardType.Number
            )
    )
}

@Composable
private fun CatalogDropdown(
    title: String,
    selectedId: String,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedName = options.find {
        it.first == selectedId
    }?.second ?: ""

    Column {
        Text(
            title,
            color = TextSecondary,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(6.dp))

        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "$selectedName  ▾",
                    color = Gold
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { (id, name) ->
                    DropdownMenuItem(
                        text = { Text(name) },
                        onClick = {
                            onSelected(id)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
