package com.example.dndcharacter.ui.creation

import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.dndcharacter.data.catalog.ClassFeatureCatalog
import com.example.dndcharacter.ui.components.FeatureSection
import com.example.dndcharacter.ui.theme.TextSecondary

@Composable
internal fun ClassSelection(draft: CharacterDraft, onSelected: (String) -> Unit) {
    val cls = draft.characterClass ?: return
    Spacer(Modifier.height(16.dp))
    if (draft.level >= cls.subclassSelectionLevel) {
        CreationDropdown("Подкласс", ClassFeatureCatalog.find(cls.id, draft.subclassId)?.name,
            ClassFeatureCatalog.options(cls.id).map { it.id to it.name }, onSelected)
    } else {
        Text("Подклассы с уровня ${cls.subclassSelectionLevel}: " + ClassFeatureCatalog.options(cls.id).joinToString { it.name }, color = TextSecondary)
    }
}

@Composable
internal fun FightingStyleSelection(classId: String?, level: Int, selected: String?, onSelected: (String) -> Unit) {
    val catalog = com.example.dndcharacter.data.catalog.FightingStyleCatalog
    val options = catalog.options(classId, level)
    if (options.isEmpty()) return
    Spacer(Modifier.height(16.dp))
    CreationDropdown("Боевой стиль", options.firstOrNull { it.id == selected }?.name, options.map { it.id to it.name }, onSelected)
    options.firstOrNull { it.id == selected }?.let { Text(it.description, color = TextSecondary) }
}

@Composable
internal fun ClassSummary(draft: CharacterDraft) {
    ClassFeatureCatalog.find(draft.classId, draft.subclassId)?.let { Text("Подкласс: ${it.name}", color = TextSecondary) }
    com.example.dndcharacter.data.catalog.FightingStyleCatalog.find(draft.fightingStyleId)?.let { Text("Боевой стиль: ${it.name}", color = TextSecondary) }
    draft.choiceDefinitions.forEach { c -> c.options.firstOrNull { it.first == draft.classChoices[c.id] }?.let { Text("${c.title}: ${it.second}", color = TextSecondary) } }
    val features = ClassFeatureCatalog.allFeatures(draft.classId, draft.subclassId)
    if (features.isNotEmpty()) {
        Spacer(Modifier.height(20.dp))
        FeatureSection(title = "Классовые особенности", features = features.filter { it.requiredLevel <= draft.level })
        FeatureSection(title = "Будущие классовые особенности", features = features.filter { it.requiredLevel > draft.level }, locked = true)
    }
}

@Composable
internal fun ClassChoiceFields(definitions: List<com.example.dndcharacter.data.catalog.ClassChoiceCatalog.Choice>, values: Map<String, String>, onSelect: (String, String) -> Unit) {
    definitions.forEach { choice ->
        val options = choice.options.filter { option -> !choice.id.startsWith("meta_") || values.none { it.key != choice.id && it.key.startsWith("meta_") && it.value == option.first } }
        Spacer(Modifier.height(16.dp))
        CreationDropdown(choice.title, options.firstOrNull { it.first == values[choice.id] }?.second, options, onSelected = { onSelect(choice.id, it) })
    }
}
