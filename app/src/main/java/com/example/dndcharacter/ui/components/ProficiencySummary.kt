package com.example.dndcharacter.ui.components
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.dndcharacter.domain.model.Character
import com.example.dndcharacter.domain.rules.Ability
import com.example.dndcharacter.domain.rules.ProficiencyRules as Rules
import com.example.dndcharacter.data.catalog.FeatCatalog
import com.example.dndcharacter.ui.theme.*

@Composable
fun ProficiencySummary(character: Character) {
    fun signed(n: Int) = if (n >= 0) "+$n" else "$n"
    Text("Бонус мастерства: +${Rules.bonus(character.level)}", color = Gold)
    if (character.skillIds == null) Text("Выбор навыков не указан (старый персонаж)", color = TextSecondary)
    FeatCatalog.options[character.featId]?.let { Text("Черта: $it", color = TextPrimary) }
    Text("Спасброски", color = Gold)
    Ability.entries.forEach { a -> Row(Modifier.fillMaxWidth()) { Text(a.title, color = TextPrimary); Spacer(Modifier.weight(1f)); Text(signed(Rules.saveBonus(character,a)), color = TextPrimary) } }
    Text("Навыки", color = Gold)
    Rules.skills.forEach { skill -> Row(Modifier.fillMaxWidth()) { Text((if(skill.id in Rules.trained(character)) "● " else "○ ") + skill.name, color = TextPrimary); Spacer(Modifier.weight(1f)); Text(signed(Rules.skillBonus(character,skill)), color = TextPrimary) } }
}
