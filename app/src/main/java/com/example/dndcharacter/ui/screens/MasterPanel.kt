package com.example.dndcharacter.ui.screens

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.example.dndcharacter.domain.model.*
import com.example.dndcharacter.ui.theme.Gold

@Composable
fun MasterPanel(code: String, doc: String, character: Character, back: () -> Unit) {
    val ref = remember(code,doc) { FirebaseFirestore.getInstance().collection("campaigns").document(code).collection("sheets").document(doc).collection("actions") }
    var kind by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var coins by remember { mutableStateOf(List(4) { "" }) }
    var status by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(emptyList<String>()) }
    val state = PlayState.decode(character.playState)
    val rows = listOf(listOf("heal" to "♥", "damage" to "⚔"), listOf("xp" to "★", "coins" to "◉"), listOf("item" to "▣", "inspiration" to "✦"))
    val titles = mapOf("heal" to "Лечение", "damage" to "Урон", "xp" to "Начислить опыт", "coins" to "Выдать монеты", "item" to "Выдать предмет", "inspiration" to "Вдохновение")
    val payload = when(kind) {
        "coins" -> coins.joinToString(",") { it.ifBlank { "0" }.toLongOrNull()?.toString() ?: "invalid" }
        "inspiration" -> "1"
        "item" -> if (quantity.toIntOrNull() == 1) value.trim() else "${value.trim()} × $quantity"
        else -> value
    }
    val valid = MasterActions.valid(kind,payload) && (kind != "item" || (value.isNotBlank() && (quantity.toIntOrNull() ?: 0) in 1..1000000))
    DisposableEffect(ref) {
        val listener = ref.orderBy("created", com.google.firebase.firestore.Query.Direction.DESCENDING).limit(50).addSnapshotListener { s,e ->
            if (e != null) status = e.localizedMessage.orEmpty()
            else history = s?.documents.orEmpty().map { val k=it.getString("kind").orEmpty(); "${MasterActions.labels[k] ?: k}: ${MasterActions.describe(k,it.getString("value").orEmpty())}" }
        }
        onDispose { listener.remove() }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick=back) { Text("← К листу") }
        Text("Управление персонажем", color=Gold, style=MaterialTheme.typography.titleLarge)
        Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Text(character.name, style=MaterialTheme.typography.titleLarge)
            Text("Уровень ${character.level} · ${character.experience} XP")
            Text("Здоровье: ${character.currentHp} / ${character.maxHp} HP" + if(state.temporaryHp>0) " (+${state.temporaryHp} временных)" else "")
            LinearProgressIndicator(progress={ (character.currentHp.toFloat()/character.maxHp.coerceAtLeast(1)).coerceIn(0f,1f) },modifier=Modifier.fillMaxWidth())
        } }
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                row.forEach { (k,symbol) ->
                    OutlinedButton(onClick={ kind=if(kind==k) "" else k; value=""; quantity="1"; coins=List(4){""}; status="" }, enabled=!busy, modifier=Modifier.weight(1f).heightIn(min=88.dp), colors=ButtonDefaults.outlinedButtonColors(containerColor=if(kind==k) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,contentColor=Gold)) {
                        Column(horizontalAlignment=Alignment.CenterHorizontally) {
                            Text(symbol,style=MaterialTheme.typography.headlineMedium,color=when(k){"heal"->Color(0xFF81BA89);"damage"->Color(0xFFD77C7C);else->Gold})
                            Text(titles.getValue(k),style=MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
            if(row.any { it.first==kind }) Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    Text(titles.getValue(kind),color=Gold,style=MaterialTheme.typography.titleMedium)
                    when(kind) {
                        "coins" -> listOf("Платиновые (ПМ)","Золотые (ЗМ)","Серебряные (СМ)","Медные (ММ)").forEachIndexed { i,label ->
                            NumberField(coins[i],{v->coins=coins.mapIndexed { j,old->if(i==j)v else old }},label,!busy)
                        }
                        "item" -> {
                            OutlinedTextField(value,{value=it.take(180)},label={Text("Название предмета")},singleLine=true,enabled=!busy,modifier=Modifier.fillMaxWidth())
                            NumberField(quantity,{quantity=it},"Количество экземпляров",!busy)
                        }
                        "inspiration" -> Text("Добавить 1 очко вдохновения. Сейчас: ${state.inspiration}")
                        else -> {
                            NumberField(value,{value=it},when(kind){"heal"->"Восстановить HP";"damage"->"Нанести урон (HP)";else->"Очки опыта (XP)"},!busy)
                            val n=value.toIntOrNull() ?: 0
                            if(kind=="heal") Text("Предварительно: ${character.currentHp} → ${PlayActions.heal(character.currentHp,character.maxHp,n)} HP")
                            if(kind=="damage") { val h=PlayActions.damage(character.currentHp,state.temporaryHp,n); Text("Предварительно: ${character.currentHp} → ${h.hp} HP; временные: ${h.temporary}") }
                            if(kind=="xp") Text("Уровень повысится автоматически при достижении порога.")
                        }
                    }
                    Button(enabled=!busy && valid,onClick={
                        busy=true;status="Отправка…"
                        ref.document().set(mapOf("kind" to kind,"value" to payload,"created" to FieldValue.serverTimestamp())).addOnSuccessListener { busy=false;kind="";status="Отправлено. Применится при подключении игрока." }.addOnFailureListener { busy=false;status=it.localizedMessage.orEmpty() }
                    },modifier=Modifier.fillMaxWidth()) { Text(when(kind){"heal"->"Восстановить HP";"damage"->"Нанести урон";"inspiration"->"Выдать вдохновение";else->titles.getValue(kind)}) }
                }
            }
        }
        if(status.isNotBlank()) Text(status)
        HorizontalDivider()
        Text("Журнал отправленных действий",color=Gold,style=MaterialTheme.typography.titleMedium)
        if(history.isEmpty()) Text("Действий пока нет")
        history.forEach { Text(it) }
    }
}

@Composable
private fun NumberField(value: String, change: (String)->Unit, label: String, enabled: Boolean) {
    OutlinedTextField(value,{ if(it.length<=7 && it.all { c->c in '0'..'9' }) change(it) },label={Text(label)},singleLine=true,enabled=enabled,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),modifier=Modifier.fillMaxWidth())
}
