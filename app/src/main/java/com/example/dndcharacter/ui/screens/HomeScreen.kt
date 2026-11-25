package com.example.dndcharacter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dndcharacter.ui.theme.*
import com.example.dndcharacter.domain.model.Character
import com.example.dndcharacter.data.catalog.GameCatalog


@Composable
fun HomeScreen(
    onCreateClick: () -> Unit = {},
    recentCharacters: List<Character>,
    onGenerateClick: () -> Unit = {},
    onCharactersClick: () -> Unit = {},
    latestCharacter: Character?,
    onCharacterClick: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(28.dp))

        Text(
            text = "Генератор героев",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(Modifier.height(32.dp))

        Text(
            text = "ВАША СЛЕДУЮЩАЯ ИСТОРИЯ",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Gold
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "С возвращением",
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(Modifier.height(24.dp))

        // Здесь позже появится последний открытый герой.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Surface,
                    RoundedCornerShape(16.dp)
                )
                .padding(20.dp)
        ) {
            Text(
                text = "ПРОДОЛЖИТЬ ПРИКЛЮЧЕНИЕ",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Gold
            )

            Spacer(Modifier.height(14.dp))

            if (latestCharacter == null) {
                Text(
                    text = "Пока нет персонажей",
                    color = TextSecondary
                )
            } else {
                Column {
                    Text(
                        text = latestCharacter.name,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "${GameCatalog.raceName(latestCharacter.raceId)} · " +
                                GameCatalog.className(latestCharacter.classId),
                        color = TextSecondary
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "Уровень ${latestCharacter.level}",
                        color = Gold
                    )

                    Spacer(Modifier.height(10.dp))

                    TextButton(
                        onClick = {
                            onCharacterClick(latestCharacter.id)
                        }
                    ) {
                        Text("Открыть лист персонажа →", color = Gold)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (latestCharacter == null) {
                Text(
                    text = "Создайте своего первого героя, чтобы начать приключение.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(26.dp))

        Text(
            text = "Быстрый старт",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(Modifier.height(14.dp))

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
                "+  Создать персонажа",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = onGenerateClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SurfaceLight,
                contentColor = TextPrimary
            )
        ) {
            Text(
                "Случайный герой",
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Недавно открытые",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                text = "Все герои",
                fontSize = 13.sp,
                color = Gold,
                modifier = Modifier.clickable {
                    onCharactersClick()
                }
            )
        }

        Spacer(Modifier.height(14.dp))


        if (recentCharacters.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface, RoundedCornerShape(16.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Здесь появятся недавно открытые герои",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                recentCharacters.forEach { character ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Surface, RoundedCornerShape(12.dp))
                            .clickable {
                                onCharacterClick(character.id)
                            }
                            .padding(16.dp)
                    ) {
                        Text(
                            text = character.name,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(5.dp))

                        Text(
                            text = "${GameCatalog.raceName(character.raceId)} · " +
                                    GameCatalog.className(character.classId),
                            color = TextSecondary,
                            fontSize = 13.sp
                        )

                        Text(
                            text = "Уровень ${character.level}",
                            color = Gold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}