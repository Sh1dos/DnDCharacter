
package com.example.dndcharacter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
fun CharacterListScreen(
    characters: List<Character>,
    onCreateClick: () -> Unit,
    onCharacterClick: (Long) -> Unit
) {
    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    val filtered = characters.filter { character ->
        val query = searchQuery.trim()

        character.name.contains(query, ignoreCase = true) ||
                GameCatalog.raceName(character.raceId)
                    .contains(query, ignoreCase = true) ||
                GameCatalog.className(character.classId)
                    .contains(query, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(28.dp))

        Text(
            "Мои персонажи",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "${characters.size} героев · сохранено на устройстве",
            fontSize = 13.sp,
            color = TextSecondary
        )

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text("Поиск по имени, расе или классу")
            },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text
            ),
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(Modifier.height(20.dp))

        Text(
            "Все герои",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(Modifier.height(16.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Text(
                    if (characters.isEmpty())
                        "Пока нет персонажей"
                    else
                        "Ничего не найдено",
                    color = TextSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { character ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onCharacterClick(character.id)
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = Surface
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(Modifier.padding(18.dp)) {
                            Text(
                                character.name,
                                color = TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                "${GameCatalog.raceName(character.raceId)} · " +
                                        "${GameCatalog.className(character.classId)}",
                                color = TextSecondary
                            )

                            Spacer(Modifier.height(4.dp))

                            Text(
                                "Уровень ${character.level}",
                                color = Gold
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = onCreateClick,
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
                "+ Создать персонажа",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}
