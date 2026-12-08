package com.example.dndcharacter.ui.screens

import androidx.compose.foundation.layout.*
import androidx.activity.compose.BackHandler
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
fun MultiplayerScreen(characters: List<Character>, sync: SheetSync, syncStatus: String, onPlaySave: (Character) -> Unit) {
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
    var menu by remember { mutableStateOf(false) }
    var action by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var editText by remember { mutableStateOf("") }
    var managing by remember { mutableStateOf(false) }
    var viewing by remember { mutableStateOf<String?>(null) }
    val active = campaigns.firstOrNull { it.code == selected }
    DisposableEffect(active?.code, uid) {
        val listener = active?.code?.let { code -> sync.observe(code, active.owner, uid.orEmpty()) { result ->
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
    LaunchedEffect(active?.code, selected) {
        if (selected != null && active == null) { sync.forgetCampaign(selected!!); selected = null; viewing = null; choosing = false; action = "" }
    }
    BackHandler(active != null) { if (managing) managing = false else if (viewing != null) viewing = null else selected = null }
    if (active != null && !choosing) {
        val me = uid.orEmpty()
        val masterRole = active.owner == me
        val resultHandler: (Result<Unit>) -> Unit = { it.onFailure { e -> sheetError = e.localizedMessage.orEmpty() } }
        if (action.isNotEmpty()) AlertDialog(onDismissRequest = { action = "" }, title = { Text(action) }, text = {
            if (action == "Никнейм" || action == "Переименовать кампанию") OutlinedTextField(editText, { editText = it.take(80) }, singleLine = true)
            else Text(when (action) {
                "Удалить кампанию" -> "Удалить «${active.name}» для всех участников? Войти снова по этому коду будет нельзя. Локальные персонажи сохранятся."
                "Выйти из кампании" -> "Выйти из «${active.name}»? Позже можно вернуться по прежнему коду. Локальные персонажи сохранятся."
                else -> "Исключить ${active.nicknames[target] ?: "игрока"}? Он сможет вернуться по коду."
            })
        }, confirmButton = { Button(enabled = (action != "Никнейм" && action != "Переименовать кампанию") || editText.isNotBlank(), onClick = {
            when (action) {
                "Никнейм" -> repository.nickname(active.code, me, editText.trim(), resultHandler)
                "Переименовать кампанию" -> repository.rename(active.code, editText.trim(), resultHandler)
                "Исключить игрока" -> repository.leave(active.code, target, resultHandler)
                "Выйти из кампании" -> repository.leave(active.code, me) { result -> result.onSuccess { sync.forgetCampaign(active.code); selected = null }; resultHandler(result) }
                "Удалить кампанию" -> repository.delete(active.code) { result -> result.onSuccess { sync.forgetCampaign(active.code); selected = null }; resultHandler(result) }
            }; action = ""
        }) { Text(when (action) { "Удалить кампанию" -> "Удалить"; "Выйти из кампании" -> "Выйти"; "Исключить игрока" -> "Исключить"; else -> "Сохранить" }) } }, dismissButton = { TextButton(onClick = { action = "" }) { Text("Отмена") } })

        val campaign = active
        val doc = viewing
        if (doc != null) {
            val localId = sync.bindings[if (doc == uid) campaign.code else "${campaign.code}|${doc.substringAfterLast('_')}"]
            val own = doc == uid || doc.startsWith("${uid}_")
            val local = if (own) characters.find { it.id == localId } else null
            val c = local ?: sheets[doc]?.let(::remoteCharacter)
            if (c != null && sheets[doc]?.get("visibility") != "basic") key(doc) {
                if (managing && masterRole && !own) MasterPanel(campaign.code, doc, c) { managing = false }
                else Column {
                    if (masterRole && !own) Button(onClick = { managing = true }, modifier = Modifier.fillMaxWidth()) { Text("Действия мастера") }
                    Box(Modifier.weight(1f)) { CharacterDetailScreen(c, { viewing = null; managing = false }, {}, onPlaySave, {}, readOnly = local == null, backLabel = "← К кампании", showManagement = false) }
                }
            } else Column(Modifier.padding(20.dp)) { TextButton(onClick = { viewing = null }) { Text("Назад") }; Text("Лист недоступен") }
        } else LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                TextButton(onClick = { selected = null }) { Text("← К сессиям") }
                Row {
                    Text(campaign.name, style = MaterialTheme.typography.headlineMedium, color = Gold, modifier = Modifier.weight(1f))
                    Box {
                        OutlinedButton(onClick = { menu = true }, modifier = Modifier.size(48.dp), contentPadding = PaddingValues(0.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Gold)) { Text("⋮", style = MaterialTheme.typography.titleLarge) }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(text = { Text("Никнейм") }, onClick = { menu = false; editText = campaign.nicknames[me].orEmpty(); action = "Никнейм" })
                            if (masterRole) {
                                DropdownMenuItem(text = { Text("Переименовать кампанию") }, onClick = { menu = false; editText = campaign.name; action = "Переименовать кампанию" })
                                DropdownMenuItem(text = { Text("Удалить кампанию") }, onClick = { menu = false; action = "Удалить кампанию" })
                            } else DropdownMenuItem(text = { Text("Выйти из кампании") }, onClick = { menu = false; action = "Выйти из кампании" })
                        }
                    }
                }
                Text(if (campaign.owner == uid) "Мастер" else "Игрок")
                TextButton(onClick = { clipboard.setText(AnnotatedString(campaign.code)) }) { Text("Копировать код: ${campaign.code}") }
                if (sheetError.isNotBlank()) Text(sheetError)
                if (syncStatus.isNotBlank()) Text(syncStatus)
                Button(onClick = { choosing = true }, modifier = Modifier.fillMaxWidth()) { Text("Добавить персонажа") }
            }
            for (master in listOf(false, true)) {
                item { Text(if (master) "Персонажи мастера" else "Персонажи игроков", color = Gold, style = MaterialTheme.typography.titleLarge) }
                val group = sheets.entries.filter { (id, data) -> (data["ownerUid"] ?: id) in campaign.members && ((data["ownerUid"] ?: id) == campaign.owner) == master }
                items(group, key = { it.key }) { (id, data) ->
                    val c = remoteCharacter(data)
                    Card(onClick = { if (data["visibility"] != "basic") viewing = id }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(c.name, color = Gold, style = MaterialTheme.typography.titleLarge)
                            Text("${GameCatalog.raceName(c.raceId)} · ${GameCatalog.className(c.classId)} · ур. ${c.level}")
                            Text(campaign.nicknames[data["ownerUid"] as? String ?: id] ?: if (master) "Мастер" else "Игрок")
                            if (data["visibility"] != "basic") {
                            Text("HP ${c.currentHp}/${c.maxHp}")
                            LinearProgressIndicator(progress = { (c.currentHp.toFloat()/c.maxHp.coerceAtLeast(1)).coerceIn(0f,1f) }, modifier = Modifier.fillMaxWidth())
                            }
                            if (masterRole && master) {
                                var visibilityMenu by remember { mutableStateOf(false) }
                                var visibilityMode by remember(id) { mutableStateOf(sync.visibility(campaign.code, id)) }
                                val localId = sync.bindings[if (id == me) campaign.code else "${campaign.code}|${id.substringAfterLast('_')}"]
                                val local = characters.find { it.id == localId }
                                Box {
                                    OutlinedButton(enabled = local != null, onClick = { visibilityMenu = true }) { Text("Видимость: " + when (visibilityMode) { "full" -> "Полная"; "basic" -> "Базовая"; else -> "Скрыт" }) }
                                    DropdownMenu(expanded = visibilityMenu, onDismissRequest = { visibilityMenu = false }) {
                                        listOf("hidden" to "Скрыть", "basic" to "Основная информация", "full" to "Полный лист").forEach { (mode, label) ->
                                            DropdownMenuItem(text = { Text(label) }, onClick = {
                                                visibilityMenu = false
                                                if (local != null) { visibilityMode = mode; sync.setVisibility(campaign.code, id, me, local, mode, resultHandler) }
                                            })
                                        }
                                    }
                                }
                            }
                            if (id == uid || id.startsWith("${uid}_")) TextButton(onClick = { uid?.let { sync.remove(campaign.code, id, it) { r -> r.onFailure { sheetError = it.localizedMessage.orEmpty() } } } }) { Text("Убрать из кампании") }
                        }
                    }
                }
            }
            item { Text("Участников: ${campaign.members.size}") }
            items(campaign.members, key = { "member_$it" }) { member ->
                Row { Text(campaign.nicknames[member] ?: if (member == campaign.owner) "Мастер" else "Игрок", Modifier.weight(1f))
                    if (masterRole && member != me) TextButton(onClick = { target = member; action = "Исключить игрока" }) { Text("Исключить") }
                }
            }
        }
        return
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
    if (choosing && active != null) {
        AlertDialog(onDismissRequest = { choosing = false }, title = { Text("Выбор персонажа") }, text = {
            LazyColumn {
                val available = characters.filterNot { sync.isBound(active.code, it.id) }
                if (available.isEmpty()) item { Text(if (characters.isEmpty()) "Сначала создай персонажа в библиотеке" else "Все персонажи уже добавлены") }
                items(available, key = { it.id }) { c ->
                    TextButton(onClick = { sync.bind(active.code, c.id); choosing = false }) { Text(c.name) }
                }
            }
        }, confirmButton = { TextButton(onClick = { choosing = false }) { Text("Назад") } })
    }
}

private fun remoteCharacter(s: Map<String, Any>): Character {
    val stats = s["stats"] as? List<*>
    fun stat(i: Int) = (stats?.getOrNull(i) as? Number)?.toInt() ?: 10
    fun n(k: String, fallback: Int = 0) = (s[k] as? Number)?.toInt() ?: fallback
    fun str(k: String) = (s[k] as? String)?.takeIf { it.isNotBlank() }
    return Character(name = str("name") ?: "Персонаж", raceId = str("race").orEmpty(), classId = str("class").orEmpty(),
        level = n("level", 1), experience = n("xp"), currentHp = n("hp"), maxHp = n("maxHp", 1),
        strength = stat(0), dexterity = stat(1), constitution = stat(2), intelligence = stat(3), wisdom = stat(4), charisma = stat(5),
        subraceId = str("subraceId"), subclassId = str("subclassId"), extraLanguageIds = str("extraLanguageIds"),
        dragonAncestryId = str("dragonAncestryId"), fightingStyleId = str("fightingStyleId"), classChoiceIds = str("classChoiceIds"),
        skillIds = str("skillIds"), featId = str("featId"), playState = str("state"))
}
