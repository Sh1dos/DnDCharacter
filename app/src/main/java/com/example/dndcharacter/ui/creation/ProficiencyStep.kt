package com.example.dndcharacter.ui.creation

import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.dndcharacter.domain.rules.ProficiencyRules as Rules
import com.example.dndcharacter.data.catalog.FeatCatalog
import com.example.dndcharacter.ui.theme.*

@Composable
internal fun ProficiencyStep(draft: CharacterDraft, toggle: (String, Boolean) -> Unit, feat: (String) -> Unit) {
    Text("Бонус мастерства: +${Rules.bonus(draft.level)}", color = Gold)
    Text("Спасброски: " + draft.characterClass?.savingThrows.orEmpty().joinToString { it.title }, color = TextPrimary)
    Text("Расовые владения: " + Rules.skills.filter { it.id in draft.fixedSkills }.joinToString { it.name }.ifEmpty { "—" }, color = TextSecondary)
    for (racial in listOf(false, true)) {
        val selected = if (racial) draft.racialSkills else draft.classSkills
        val other = if (racial) draft.classSkills else draft.racialSkills
        val count = if (racial) draft.racialSkillCount else draft.skillChoice.count
        if (count == 0) continue
        val options = Rules.skills.filter { (racial || it.id in draft.skillChoice.ids) && it.id !in draft.fixedSkills && it.id !in other }
        Spacer(Modifier.height(16.dp))
        CreationDropdown(label = "${if (racial) "Расовые навыки" else "Навыки класса"}: ${selected.size}/$count", selectedName = options.filter { it.id in selected }.joinToString { it.name }.takeIf { it.isNotEmpty() }, options = options.map { it.id to it.name }, onSelected = { toggle(it, racial) }, selectedIds = selected, selectionLimitReached = selected.size >= count)
    }
    if (draft.raceId == "variant_human") {
        Spacer(Modifier.height(16.dp))
        CreationDropdown("Черта", FeatCatalog.options[draft.featId], FeatCatalog.options.toList(), feat)
        Text(FeatCatalog.descriptions[draft.featId].orEmpty(), color = TextSecondary)
        if (draft.featId != null && draft.featId != "tough") Text("Механика черты пока не применяется автоматически.", color = TextSecondary)
    }
}
