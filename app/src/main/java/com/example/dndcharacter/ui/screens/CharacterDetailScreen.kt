
package com.example.dndcharacter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.example.dndcharacter.data.catalog.GameCatalog
import com.example.dndcharacter.domain.model.Character
import com.example.dndcharacter.domain.rules.AbilityRules
import com.example.dndcharacter.ui.theme.*
import com.example.dndcharacter.data.repository.FeatureRepository
import com.example.dndcharacter.ui.components.FeatureSection

@Composable
fun CharacterDetailScreen(
    character: Character,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onPlaySave: (Character) -> Unit,
    onDelete: () -> Unit,
    readOnly: Boolean = false,
    backLabel: String = "← К библиотеке",
    showManagement: Boolean = true
) {
    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    val racialFeatures = remember(
        character.raceId,
        character.subraceId,
        character.level
    ) {

        FeatureRepository.getAvailableRacialFeatures(
            raceId = character.raceId,
            subraceId = character.subraceId,
            level = character.level
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Удалить персонажа?") },
            text = {
                Text("Это действие нельзя отменить.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text("Удалить")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false }
                ) {
                    Text("Отмена")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onBack) {
            Text(backLabel, color = Gold)
        }

        Text(
            character.name,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Text(
            "${character.subraceId?.let { subraceId ->

                GameCatalog.findSubrace(
                    character.raceId,
                    subraceId
                )?.name

            } ?: GameCatalog.raceName(character.raceId)} · " +
                    GameCatalog.className(character.classId),
            color = Gold
        )

        PlayPanel(character, onPlaySave, readOnly) { liveCharacter ->
        val character = liveCharacter

        Text(
            "Характеристики",
            color = Gold,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        val race = GameCatalog.findRace(character.raceId)
        val subrace = race?.subraces?.firstOrNull { it.id == character.subraceId }
        val languages = race?.let { com.example.dndcharacter.domain.rules.RaceRules.getBaseLanguages(it, subrace) }.orEmpty() +
            character.extraLanguageIds.orEmpty().split(",").filter { it.isNotBlank() }
        Text("Языки: " + com.example.dndcharacter.data.catalog.RacialChoiceCatalog.languageNames(languages), color = TextPrimary)
        if (character.extraLanguageIds == null && ((race?.additionalLanguageCount ?: 0) + (subrace?.additionalLanguageCount ?: 0) > 0)) {
            Text("Дополнительные языки не указаны", color = TextPrimary)
        }
        if (character.raceId == "dragonborn") {
            val dragon = com.example.dndcharacter.data.catalog.RacialChoiceCatalog.dragon(character.dragonAncestryId)
            Text(dragon?.let { "${it.name}: ${it.description}; сопротивление: ${it.damage}" } ?: "Драконье наследие не указано", color = TextPrimary)
        }
        if (racialFeatures.isNotEmpty()) {

            Spacer(Modifier.height(24.dp))

            FeatureSection(
                title = "Расовые особенности",
                features = FeatureRepository.getAvailableRacialFeatures(character.raceId, character.subraceId, character.level)
            )
        }

        com.example.dndcharacter.data.catalog.ClassFeatureCatalog.find(character.classId, character.subclassId)?.let { Text("Подкласс: ${it.name}", color = TextPrimary) }
        com.example.dndcharacter.data.catalog.FightingStyleCatalog.find(character.fightingStyleId)?.let { Text("Боевой стиль: ${it.name}", color = TextPrimary) }
        val choiceCatalog = com.example.dndcharacter.data.catalog.ClassChoiceCatalog
        val choices = choiceCatalog.decode(character.classChoiceIds)
        choiceCatalog.choices(character.classId, character.subclassId, character.level, character.fightingStyleId).forEach { c ->
            c.options.firstOrNull { it.first == choices[c.id] }?.let { Text("${c.title}: ${it.second}", color = TextPrimary) }
        }
        val classFeatures = com.example.dndcharacter.data.catalog.ClassFeatureCatalog.allFeatures(character.classId, character.subclassId)
        if (classFeatures.isNotEmpty()) FeatureSection(title = "Классовые особенности", features = classFeatures.filter { it.requiredLevel <= character.level })
        FeatureSection(title = "Будущие классовые особенности", features = classFeatures.filter { it.requiredLevel > character.level }, locked = true)

        com.example.dndcharacter.ui.components.ProficiencySummary(character)
        val abilities = listOf(
            "Сила" to character.strength,
            "Ловкость" to character.dexterity,
            "Телосложение" to character.constitution,
            "Интеллект" to character.intelligence,
            "Мудрость" to character.wisdom,
            "Харизма" to character.charisma
        )

        abilities.forEach { (name, score) ->
            val modifier = AbilityRules.modifier(score)
            val sign = if (modifier >= 0) "+" else ""

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Surface
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {
                    Text(name, color = TextPrimary)

                    Text(
                        "$score  ($sign$modifier)",
                        color = Gold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        }

        if (!readOnly && showManagement) {
        Button(
            onClick = onEdit,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Gold,
                contentColor = Background
            )
        ) {
            Text("Редактировать")
        }

        OutlinedButton(
            onClick = { showDeleteDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Удалить персонажа")
        }
        }
    }
}
