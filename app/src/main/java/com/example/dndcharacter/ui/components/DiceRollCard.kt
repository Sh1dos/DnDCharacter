package com.example.dndcharacter.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dndcharacter.domain.model.DiceRoll
import com.example.dndcharacter.ui.theme.Gold
import com.example.dndcharacter.ui.theme.Surface
import com.example.dndcharacter.ui.theme.SurfaceLight
import com.example.dndcharacter.ui.theme.TextPrimary
import com.example.dndcharacter.ui.theme.TextSecondary

@Composable
fun DiceRollCard(
    label: String,
    roll: DiceRoll,
    selected: Boolean,
    used: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Surface, shape)
            .border(
                width = 1.dp,
                color = if (selected) Gold else SurfaceLight,
                shape = shape
            )
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = TextSecondary,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = roll.result.toString(),
                color = Gold,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            roll.dice.forEachIndexed { index, value ->

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {
                    DiceFace(
                        value = value,
                        dropped = roll.isDropped(index)
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = value.toString(),
                        fontSize = 12.sp,
                        color = if (roll.isDropped(index)) {
                            Color(0xFFCE7777)
                        } else {
                            TextPrimary
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = roll.droppedValue?.let { dropped ->
                "${roll.total} − $dropped = ${roll.result}"
            } ?: "Сумма всех кубиков: ${roll.result}",
            color = TextSecondary,
            fontSize = 13.sp
        )

        if (used || selected) {

            Spacer(Modifier.height(6.dp))

            Text(
                text = if (used) {
                    "Уже распределено"
                } else {
                    "Выбрано для распределения"
                },
                color = if (used) TextSecondary else Gold,
                fontSize = 12.sp
            )
        }
    }
}
