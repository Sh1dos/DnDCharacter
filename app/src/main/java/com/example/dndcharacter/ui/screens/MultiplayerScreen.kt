package com.example.dndcharacter.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.dndcharacter.data.remote.Campaign
import com.example.dndcharacter.data.remote.MultiplayerRepository
import com.example.dndcharacter.ui.theme.Gold
import java.util.Locale
import com.example.dndcharacter.data.remote.SheetSync
import com.example.dndcharacter.domain.model.Character
import com.example.dndcharacter.domain.model.PlayState
import com.example.dndcharacter.data.catalog.GameCatalog

@Composable
fun MultiplayerScreen(characters: List<Character>, sync: SheetSync, syncStatus: String) {
    val repository = remember { MultiplayerRepository() }
    val clipboard = LocalClipboardManager.current
    var uid by remember { mutableStateOf<String?>(null) }
    var campaigns by remember { mutableStateOf(emptyList<Campaign>()) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Подключение…") }
    var retry by remember { mutableIntStateOf(0) }
    var mode by remember { mutableStateOf(0) }
    var input by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<String?>(null) }
    var sheets by remember(selected) { mutableStateOf(emptyMap<String, Map<String, Any>>()) }
    var sheetError by remember(selected) { mutableStateOf("") }
    var choosing by remember { mutableStateOf(false) }
    var viewing by remember { mutableStateOf<String?>(null) }
    val active = campaigns.firstOrNull { it.code == selected }
    DisposableEffect(active?.code, uid) {
        val listener = active?.code?.let { code -> sync.observe(code) { result ->
            result.onSuccess { sheets = it; sheetError = "" }.onFailure { sheetError = it.localizedMessage.orEmpty() }
        } }
        onDispose { listener?.remove() }
    }
    LaunchedEffect(retry) {
        busy = true
        repository.login { result ->
            busy = false
            result.onSuccess { uid = it; status = "" }.onFailure { status = "Ошибка: ${it.localizedMessage}" }
        }
    }
    DisposableEffect(uid, retry) {
        val listener = uid?.let { id -> repository.observe(id) { result ->
            result.onSuccess { campaigns = it }.onFailure { status = "Ошибка списка: ${it.localizedMessage}" }
        } }
        onDispose { listener?.remove() }
    }
    LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Сессии", style = MaterialTheme.typography.headlineMedium, color = Gold)
            if (status.isNotBlank()) Text(status)
            if (syncStatus.isNotBlank()) Text(syncStatus)
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (uid == null || status.startsWith("Ошибка")) TextButton(enabled = !busy, onClick = { retry++ }) { Text("Повторить подключение") }
            Button(modifier = Modifier.fillMaxWidth(), enabled = uid != null && !busy, onClick = { input = ""; mode = 1 }) { Text("Создать кампанию") }
            OutlinedButton(modifier = Modifier.fillMaxWidth(), enabled = uid != null && !busy, onClick = { input = ""; mode = 2 }) { Text("Присоединиться по коду") }
            Text("Мои кампании", style = MaterialTheme.typography.titleLarge)
            if (campaigns.isEmpty()) Text("Пока нет кампаний")
        }
        items(campaigns, key = { it.code }) { campaign ->
            Card(onClick = { selected = campaign.code }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(campaign.name, style = MaterialTheme.typography.titleMedium, color = Gold)
                    Text(if (campaign.owner == uid) "Мастер" else "Игрок")
                    Text("Игроков: ${campaign.members.size - 1}")
                }
            }
        }
    }
    if (mode != 0) {
        val creating = mode == 1
        val value = if (creating) input.trim() else input.trim().uppercase(Locale.ROOT)
        AlertDialog(onDismissRequest = { mode = 0 }, title = { Text(if (creating) "Новая кампания" else "Подключение") }, text = {
            OutlinedTextField(value = input, onValueChange = { input = it.take(if (creating) 80 else 12) }, label = { Text(if (creating) "Название" else "Код приглашения") }, singleLine = true)
        }, confirmButton = {
            Button(enabled = !busy && if (creating) value.isNotBlank() else value.matches(Regex("[A-HJ-NP-Z2-9]{12}")), onClick = {
                val id = uid ?: return@Button
                if (!creating && campaigns.any { it.code == value }) { selected = value; mode = 0; return@Button }
                busy = true; mode = 0; status = "Ожидание сервера…"
                val done: (Result<Unit>) -> Unit = { result ->
                    busy = false
                    status = result.fold({ if (creating) "Кампания создана" else "Вы подключились" }, { "Ошибка: ${it.localizedMessage}" })
                }
                if (creating) repository.create(id, value, done) else repository.join(id, value, done)
            }) { Text(if (creating) "Создать" else "Войти") }
        }, dismissButton = { TextButton(onClick = { mode = 0 }) { Text("Отмена") } })
    }
    active?.takeIf { !choosing && viewing == null }?.let { campaign ->
        AlertDialog(onDismissRequest = { selected = null }, title = { Text(campaign.name) }, text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Text("Код: ${campaign.code}")
                    TextButton(onClick = { clipboard.setText(AnnotatedString(campaign.code)) }) { Text("Копировать код") }
                    if (sheetError.isNotBlank()) Text(sheetError)
                    if (campaign.owner != uid) {
                        val bound = characters.find { it.id == sync.bindings[campaign.code] }
                        Text("Персонаж: ${bound?.name ?: "не выбран"}")
                        Button(onClick = { choosing = true }) { Text("Выбрать персонажа") }
                    }
                    Text("Участники", color = Gold)
                }
                items(campaign.members) { member ->
                    val sheet = sheets[member]
                    Text((if (member == campaign.owner) "Мастер" else "Игрок") + (if (member == uid) " (вы)" else "") + " · " + (sheet?.get("name") ?: member.takeLast(8)))
                    if (sheet != null) {
                        Text("${sheet["race"]} · ${sheet["class"]} · ур. ${sheet["level"]}")
                        TextButton(onClick = { viewing = member }) { Text("Открыть лист") }
                    }
                }
            }
        }, confirmButton = { TextButton(onClick = { selected = null }) { Text("Закрыть") } })
    }
    if (choosing && active != null) {
        AlertDialog(onDismissRequest = { choosing = false }, title = { Text("Выбор персонажа") }, text = {
            LazyColumn {
                if (characters.isEmpty()) item { Text("Сначала создай персонажа в библиотеке") }
                items(characters, key = { it.id }) { c ->
                    TextButton(onClick = { sync.bind(active.code, c.id); choosing = false }) { Text(c.name) }
                }
            }
        }, confirmButton = { TextButton(onClick = { choosing = false }) { Text("Назад") } })
    }
    viewing?.let { member ->
        val sheet = sheets[member]
        AlertDialog(onDismissRequest = { viewing = null }, title = { Text(sheet?.get("name")?.toString() ?: "Персонаж") }, text = {
            val p = PlayState.decode(sheet?.get("state") as? String)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Text("Уровень: ${sheet?.get("level")} · Опыт: ${sheet?.get("xp")}")
                    Text("HP: ${sheet?.get("hp")} / ${sheet?.get("maxHp")} + ${p.temporaryHp}")
                    Text("КД: ${p.armorClass ?: "—"} · Инициатива: ${p.initiative ?: "—"}")
                    Text("Вдохновение: ${p.inspiration}")
                    Text("Монеты: ${p.copper} мм · ${p.silver} см · ${p.gold} зм · ${p.platinum} пм")
                    val stats = sheet?.get("stats") as? List<*>
                    listOf("СИЛ", "ЛОВ", "ТЕЛ", "ИНТ", "МДР", "ХАР").forEachIndexed { i, label -> Text("$label: ${stats?.getOrNull(i) ?: "—"}") }
                    Text("Инвентарь", color = Gold); Text(p.inventory.ifBlank { "—" })
                    Text("Магия", color = Gold); Text(p.spells.ifBlank { "—" })
                    Text("Предыстория", color = Gold); Text(p.background.ifBlank { "—" })
                    Text("Заметки", color = Gold); Text(p.notes.ifBlank { "—" })
                }
            }
        }, confirmButton = { TextButton(onClick = { viewing = null }) { Text("Назад") } })
    }
}
