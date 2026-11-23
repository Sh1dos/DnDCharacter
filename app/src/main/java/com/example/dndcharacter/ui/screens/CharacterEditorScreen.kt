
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
    character: Character?,
    onSave: (Character) -> Unit,
    onBack: () -> Unit
) {
    val races = GameCatalog.races
    val classes = GameCatalog.classes

    var name by rememberSaveable(character?.id) {
        mutableStateOf(character?.name ?: "")
    }

    var raceId by rememberSaveable(character?.id) {
        mutableStateOf(character?.raceId ?: races.first().id)
    }

    var classId by rememberSaveable(character?.id) {
        mutableStateOf(character?.classId ?: classes.first().id)
    }

    var level by rememberSaveable(character?.id) {
        mutableStateOf((character?.level ?: 1).toString())
    }

    var experience by rememberSaveable(character?.id) {
        mutableStateOf((character?.experience ?: 0).toString())
    }

    var strength by rememberSaveable(character?.id) {
        mutableStateOf((character?.strength ?: 10).toString())
    }

    var dexterity by rememberSaveable(character?.id) {
        mutableStateOf((character?.dexterity ?: 10).toString())
    }

    var constitution by rememberSaveable(character?.id) {
        mutableStateOf((character?.constitution ?: 10).toString())
    }

    var intelligence by rememberSaveable(character?.id) {
        mutableStateOf((character?.intelligence ?: 10).toString())
    }

    var wisdom by rememberSaveable(character?.id) {
        mutableStateOf((character?.wisdom ?: 10).toString())
    }

    var charisma by rememberSaveable(character?.id) {
        mutableStateOf((character?.charisma ?: 10).toString())
    }

    var maxHp by rememberSaveable(character?.id) {
        mutableStateOf((character?.maxHp ?: 10).toString())
    }

    var currentHp by rememberSaveable(character?.id) {
        mutableStateOf((character?.currentHp ?: 10).toString())
    }

    val abilityValues = listOf(
        strength, dexterity, constitution,
        intelligence, wisdom, charisma
    ).map { it.toIntOrNull() }

    val valid = name.isNotBlank() &&
            level.toIntOrNull()?.let { it in 1..20 } == true &&
            experience.toIntOrNull()?.let { it >= 0 } == true &&
            abilityValues.all { it != null && it in 3..20 } &&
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
            if (character == null) "Новый персонаж"
            else "Редактирование",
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

        CatalogDropdown(
            title = "Раса",
            selectedId = raceId,
            options = races.map { it.id to it.name },
            onSelected = { raceId = it }
        )

        CatalogDropdown(
            title = "Класс",
            selectedId = classId,
            options = classes.map { it.id to it.name },
            onSelected = { classId = it }
        )

        Text(
            "Прогресс",
            color = Gold,
            fontWeight = FontWeight.Bold
        )

        NumberField("Уровень", level) { level = it }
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
                    Character(
                        id = character?.id ?: 0L,
                        name = name.trim(),
                        raceId = raceId,
                        classId = classId,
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
                        "Характеристики: 3–20, уровень: 1–20.",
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
