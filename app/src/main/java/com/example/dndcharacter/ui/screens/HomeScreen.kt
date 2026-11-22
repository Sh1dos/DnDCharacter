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

@Composable
fun HomeScreen(
    onCreateClick: () -> Unit = {},
    onGenerateClick: () -> Unit = {},
    onCharactersClick: () -> Unit = {}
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

            Text(
                text = "Пока нет персонажей",
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Создайте своего первого героя, чтобы начать приключение.",
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 19.sp
            )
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Surface,
                    RoundedCornerShape(16.dp)
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Здесь появятся ваши герои",
                color = TextSecondary,
                fontSize = 14.sp
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}