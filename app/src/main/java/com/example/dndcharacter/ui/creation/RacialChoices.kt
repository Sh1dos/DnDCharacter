package com.example.dndcharacter.ui.creation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dndcharacter.data.catalog.RacialChoiceCatalog
import com.example.dndcharacter.ui.theme.TextPrimary
import com.example.dndcharacter.ui.theme.TextSecondary

@Composable
internal fun RacialChoices(draft: CharacterDraft, onLanguageToggle: (String) -> Unit, onDragonSelected: (String) -> Unit) {
    Text("Языки", color = TextSecondary, fontSize = 14.sp)
    Spacer(Modifier.height(8.dp))
    Text(RacialChoiceCatalog.languageNames(draft.baseLanguages), color = TextPrimary)
    if (draft.languageCount > 0) {
        Spacer(Modifier.height(16.dp))
        CreationDropdown(
            label = "Дополнительные языки: ${draft.extraLanguages.size}/${draft.languageCount}",
            selectedName = if (draft.extraLanguages.isEmpty()) null else RacialChoiceCatalog.languageNames(draft.extraLanguages),
            options = draft.languageOptions.toList(),
            onSelected = onLanguageToggle,
            selectedIds = draft.extraLanguages.toSet(),
            selectionLimitReached = draft.extraLanguages.size >= draft.languageCount
        )
    }
    if (draft.needsDragon) {
        Spacer(Modifier.height(16.dp))
        CreationDropdown(
            label = "Драконье наследие",
            selectedName = draft.dragon?.name,
            options = RacialChoiceCatalog.dragons.map { it.id to it.name },
            onSelected = onDragonSelected
        )
        draft.dragon?.let {
            Spacer(Modifier.height(10.dp))
            Text(it.description, color = TextSecondary, fontSize = 14.sp)
        }
    }
}
