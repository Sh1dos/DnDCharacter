package com.example.dndcharacter.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dndcharacter.domain.model.Feature
import com.example.dndcharacter.ui.theme.*

@Composable
fun FeatureCard(
    feature: Feature,
    locked: Boolean = false,
    modifier: Modifier = Modifier
) {

    var expanded by remember(feature.id) {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Surface)
            .border(
                width = 1.dp,
                color = SurfaceLight,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable {
                expanded = !expanded
            }
            .padding(14.dp)
    ) {

        Row(
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = feature.name,
                    color = if (locked) {
                        TextSecondary
                    } else {
                        TextPrimary
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = feature.source.title +
                            " • " + feature.type.title,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.width(10.dp))

            Text(
                text = if (expanded) "−" else "+",
                color = Gold,
                fontSize = 22.sp
            )
        }

        if (locked) {

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Доступно с ${feature.requiredLevel} уровня",
                color = Gold,
                fontSize = 12.sp
            )
        }

        if (expanded) {

            Spacer(Modifier.height(12.dp))

            Text(
                text = feature.description,
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun FeatureSection(
    title: String,
    features: List<Feature>,
    locked: Boolean = false,
    modifier: Modifier = Modifier
) {

    if (features.isEmpty()) return

    var show by androidx.compose.runtime.saveable.rememberSaveable(title) { mutableStateOf(false) }
    Column(
        modifier = modifier.fillMaxWidth().then(if (locked) Modifier.padding(top = 12.dp) else Modifier),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        if (locked) {
            androidx.compose.material3.OutlinedButton(onClick = { show = !show }, modifier = Modifier.fillMaxWidth()) {
                Text(if (show) "Скрыть: $title" else "Показать: $title (${features.size})", color = Gold)
            }
        } else Text(
            text = title,
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        if (!locked || show) features.forEach { feature ->

            FeatureCard(
                feature = feature,
                locked = locked
            )
        }
    }
}

