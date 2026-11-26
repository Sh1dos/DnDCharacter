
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
    onDelete: () -> Unit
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
            Text("← К библиотеке", color = Gold)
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

        Text(
            "Уровень ${character.level} · " +
                    "Опыт ${character.experience}",
            color = TextSecondary
        )

        HorizontalDivider()

        Text(
            "Здоровье: ${character.currentHp} / ${character.maxHp}",
            color = TextPrimary,
            fontSize = 18.sp
        )

        Text(
            "Характеристики",
            color = Gold,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        if (racialFeatures.isNotEmpty()) {

            Spacer(Modifier.height(24.dp))

            FeatureSection(
                title = "Расовые особенности",
                features = racialFeatures
            )
        }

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
