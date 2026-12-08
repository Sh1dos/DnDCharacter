package com.example.dndcharacter.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.sp
import com.example.dndcharacter.domain.model.CoinRules
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.Alignment
import com.example.dndcharacter.domain.model.PlayActions
import com.example.dndcharacter.ui.theme.SurfaceLight
import com.example.dndcharacter.ui.theme.TextSecondary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.dndcharacter.domain.model.Character
import com.example.dndcharacter.domain.model.PlayState
import com.example.dndcharacter.domain.rules.AbilityRules
import com.example.dndcharacter.ui.theme.Gold
import com.example.dndcharacter.ui.theme.TextPrimary

@Composable
fun PlayPanel(character: Character, onSave: (Character) -> Unit, readOnly: Boolean = false, mainContent: @Composable (Character) -> Unit) {
    var live by remember(character.id) { mutableStateOf(character) }
    LaunchedEffect(character, readOnly) { live = character }
    val rawState = PlayState.decode(live.playState)
    val state = runCatching { CoinRules.withoutElectrum(rawState) }.getOrDefault(rawState)
    LaunchedEffect(live.id, rawState.electrum) { if (!readOnly && state != rawState) { live = live.copy(playState = state.encode()); onSave(live) } }
    fun save(next: Character = live, play: PlayState = state) {
        if (readOnly) return
        live = next.copy(playState = play.encode())
        onSave(live)
    }
    val hp = live.currentHp
    val temp = state.temporaryHp
    val xp = live.experience
    var tab by rememberSaveable(character.id) { mutableStateOf(0) }
    var amount by rememberSaveable(character.id) { mutableStateOf("") }
    var tempAmount by rememberSaveable(character.id) { mutableStateOf("") }
    var xpAmount by rememberSaveable(character.id) { mutableStateOf("") }
    Text("Игровой лист", color = Gold, style = MaterialTheme.typography.titleLarge)
    if (readOnly) {
        Text("КД: ${state.armorClass ?: (10 + AbilityRules.modifier(live.dexterity))} · Инициатива: ${state.initiative ?: AbilityRules.modifier(live.dexterity)} · Вдохновение: ${state.inspiration}")
    } else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatFrame("КД", (state.armorClass ?: (10 + AbilityRules.modifier(live.dexterity))).toString(), Modifier.weight(1f)) {
            save(play = state.copy(armorClass = it.toIntOrNull()))
        }
        StatFrame("Инициатива", (state.initiative ?: AbilityRules.modifier(live.dexterity)).toString(), Modifier.weight(1f), signed = true) {
            save(play = state.copy(initiative = it.toIntOrNull()))
        }
        StatFrame("Вдохновение", state.inspiration.toString(), Modifier.weight(1f)) {
            save(play = state.copy(inspiration = it.toIntOrNull() ?: 0))
        }
    }
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Основное", "Здоровье", "Вещи", "Магия", "Личность").forEachIndexed { index, label ->
            FilterChip(selected = tab == index, onClick = { tab = index }, label = { Text(label, maxLines = 1, softWrap = false) })
        }
    }
    when (tab) {
        1 -> {
            PlayCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Здоровье", color = Gold)
                    Row(verticalAlignment = Alignment.CenterVertically) { Text("$hp / ${live.maxHp}", style = MaterialTheme.typography.headlineSmall, color = TextPrimary); if (temp > 0) Text(" + $temp", color = androidx.compose.ui.graphics.Color(0xFF80B9E6), style = MaterialTheme.typography.headlineSmall) }
                }
                LinearProgressIndicator(progress = { (hp.toFloat() / live.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = Gold, trackColor = SurfaceLight)
                if (temp > 0) TemporaryBar(temp)
                if (!readOnly) {
                NumberField("Количество HP", amount) { amount = it }
                val n = amount.toIntOrNull()?.takeIf { it > 0 }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(modifier = Modifier.weight(1f), enabled = n != null, onClick = {
                        val result = PlayActions.damage(hp, temp, n ?: 0)
                        save(live.copy(currentHp = result.hp), state.copy(temporaryHp = result.temporary)); amount = ""
                    }) { Text("Урон") }
                    Button(modifier = Modifier.weight(1f), enabled = n != null, onClick = {
                        save(live.copy(currentHp = PlayActions.heal(hp, live.maxHp, n ?: 0))); amount = ""
                    }) { Text("Лечение") }
                }
                HorizontalDivider()
                Text("Дополнительный запас", color = Gold)
                Text("Поглощают урон первыми. Не суммируются и не восстанавливаются лечением.", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                NumberField("Новый запас", tempAmount) { tempAmount = it }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(modifier = Modifier.weight(1f), enabled = (tempAmount.toIntOrNull() ?: 0) > 0, onClick = { save(play = state.copy(temporaryHp = tempAmount.toInt())); tempAmount = "" }) { Text("Заменить") }
                    TextButton(modifier = Modifier.weight(1f), enabled = temp != 0, onClick = { save(play = state.copy(temporaryHp = 0)) }) { Text("Сбросить") }
                }
                }
            }
        }
        0 -> {
            PlayCard {
                Text("Опыт", color = Gold)
                Text("Уровень ${live.level} · $xp XP", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                com.example.dndcharacter.domain.model.PlayActions.nextThreshold(live.level)?.let { Text("До следующего уровня: ${(it - xp).coerceAtLeast(0)} XP", color = TextSecondary) }
                if (!readOnly) {
                NumberField("Полученный опыт", xpAmount) { xpAmount = it }
                Button(modifier = Modifier.fillMaxWidth(), enabled = (xpAmount.toIntOrNull() ?: 0) > 0, onClick = {
                    save(PlayActions.advance(live, xpAmount.toInt())); xpAmount = ""
                }) { Text("Добавить опыт") }
                }
            }
            mainContent(live)
        }
        2 -> {
            if (readOnly) { Text("Монеты: ${state.copper} мм · ${state.silver} см · ${state.gold} зм · ${state.platinum} пм"); Text(state.inventory.ifBlank { "Нет предметов" }) } else {
            CoinPanel(state) { save(play = it) }
            EntryList("Инвентарь", state.inventory) { save(play = state.copy(inventory = it)) }
            }
        }
        3 -> if (readOnly) Text(state.spells.ifBlank { "Нет заклинаний" }) else EntryList("Заклинания", state.spells) { save(play = state.copy(spells = it)) }
        4 -> if (readOnly) { Text(state.background); Text(state.notes) } else { PlayField("Предыстория и личность", state.background, 4) { save(play = state.copy(background = it)) }; PlayField("Заметки и состояния", state.notes, 4) { save(play = state.copy(notes = it)) }; PrivateJournal(character) }
    }

}

@Composable
private fun PlayField(label: String, value: String, lines: Int = 1, onChange: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = onChange, label = { Text(label) },
        modifier = Modifier.fillMaxWidth(), minLines = lines, singleLine = lines == 1)
}

@Composable
private fun PlayCard(content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = com.example.dndcharacter.ui.theme.Surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
private fun NumberField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = { if (it.isEmpty() || (it.all { c -> c in '0'..'9' } && it.toIntOrNull() != null)) onChange(it) }, label = { Text(label) }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
}

@Composable
private fun TemporaryBar(points: Int) {
    androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(9.dp)) {
        val cells = points.coerceIn(1, 200)
        val step = size.width / cells
        val gap = minOf(2.dp.toPx(), step * 0.25f)
        repeat(cells) { index ->
            drawRect(androidx.compose.ui.graphics.Color(0xFF80B9E6),
                topLeft = androidx.compose.ui.geometry.Offset(index * step, 0f),
                size = androidx.compose.ui.geometry.Size(step - gap, size.height))
        }
    }
}

@Composable
private fun StatFrame(label: String, value: String, modifier: Modifier = Modifier, signed: Boolean = false, wide: Boolean = false, onChange: (String) -> Unit) {
    var input by remember { mutableStateOf(value) }
    // Keep an empty or minus-only intermediate input while the user is typing.
    LaunchedEffect(value) { if (input.isNotEmpty() && input != "-" && input != value) input = value }
    Column(modifier.border(1.dp, Gold, RoundedCornerShape(12.dp)).padding(horizontal = 4.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BasicTextField(value = input, onValueChange = { next ->
            if (next.isEmpty() || (signed && next == "-") || ((if (wide) next.toLongOrNull() != null else next.toIntOrNull() != null) && (signed || next.all { it in '0'..'9' }))) {
                input = next
                if (next.isEmpty() || next.toLongOrNull() != null) onChange(next)
            }
        }, modifier = Modifier.fillMaxWidth(), singleLine = true,
            textStyle = TextStyle(color = TextPrimary, fontSize = 23.sp, textAlign = TextAlign.Center),
            cursorBrush = SolidColor(Gold), keyboardOptions = KeyboardOptions(keyboardType = if (signed) KeyboardType.Text else KeyboardType.Number))
        Text(label, color = Gold, fontSize = 11.sp, maxLines = 1, softWrap = false)
    }
}

@Composable
private fun CoinPanel(state: PlayState, onSave: (PlayState) -> Unit) {
    var coin by remember { mutableStateOf(CoinRules.Coin.SILVER) }
    var amount by rememberSaveable { mutableStateOf("") }
    var convert by rememberSaveable { mutableStateOf(true) }
    var error by remember { mutableStateOf(false) }
    PlayCard {
        Text("Монеты", color = Gold)
        CoinRules.Coin.entries.chunked(3).forEach { group ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                group.forEach { c ->
                    key(c) { StatFrame(c.label, CoinRules.balance(state, c).toString(), Modifier.weight(1f), wide = true) {
                        runCatching { CoinRules.normalize(CoinRules.set(state, c, it.toLongOrNull() ?: 0), platinum = true) }.onSuccess { onSave(it) }.onFailure { error = true }
                    } }
                }
                repeat(3 - group.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        Text("Полученные монеты", color = Gold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CoinRules.Coin.entries.forEach { c -> FilterChip(selected = coin == c, onClick = { coin = c }, label = { Text(c.label) }) }
        }
        OutlinedTextField(value = amount, onValueChange = { if (it.isEmpty() || (it.all { c -> c in '0'..'9' } && it.toLongOrNull() != null)) amount = it },
            label = { Text("Количество") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = convert, onCheckedChange = { convert = it }); Text("Автообмен до платины", color = TextPrimary)
        }
        Button(modifier = Modifier.fillMaxWidth(), enabled = (amount.toLongOrNull() ?: 0) > 0, onClick = {
            runCatching { CoinRules.receive(state, coin, amount.toLong(), convert).let { if (convert) CoinRules.normalize(it, platinum = true) else it } }.onSuccess { onSave(it); amount = ""; error = false }.onFailure { error = true }
        }) { Text("Добавить монеты") }
        OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = {
            runCatching { CoinRules.normalize(state, platinum = true) }.onSuccess { onSave(it); error = false }.onFailure { error = true }
        }) { Text("Обменять до платины") }
        if (error) Text("Слишком большое количество монет", color = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun EntryList(title: String, raw: String, onChange: (String) -> Unit) {
    val entries = raw.lines().filter { it.isNotBlank() }
    PlayCard {
        Text(title, color = Gold)
        (entries + "").forEachIndexed { index, entry ->
            key(index) {
                OutlinedTextField(value = entry, onValueChange = { value ->
                    val next = entries.toMutableList()
                    val clean = value.replace('\n', ' ').replace('\r', ' ')
                    if (index == entries.size) { if (clean.isNotBlank()) next.add(clean) }
                    else if (clean.isBlank()) next.removeAt(index) else next[index] = clean
                    onChange(next.joinToString("\n"))
                }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Добавить запись") }, minLines = 1)
            }
        }
    }
}
