package com.example.dndcharacter.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import com.example.dndcharacter.data.catalog.GameCatalog
import com.example.dndcharacter.domain.model.PlayActions
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.dndcharacter.data.local.DatabaseProvider
import com.example.dndcharacter.domain.model.Character
import com.example.dndcharacter.ui.theme.Gold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun CharacterProfileHeader(character: Character, readOnly: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("character_profiles", 0) }
    val key = character.id.toString()
    val file = remember(key) { File(context.filesDir, "portrait_$key.jpg") }
    var portrait by remember(key, readOnly) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(key, readOnly) {
        portrait = if (readOnly) null else withContext(Dispatchers.IO) { BitmapFactory.decodeFile(file.path) }
    }
    var editing by remember(key) { mutableStateOf(false) }
    var expanded by remember(key) { mutableStateOf(false) }
    var name by remember(key) { mutableStateOf(character.name) }
    var age by remember(key) { mutableStateOf("") }
    var appearance by remember(key) { mutableStateOf("") }
    var pending by remember(key) { mutableStateOf<Bitmap?>(null) }
    var changed by remember(key) { mutableStateOf(false) }
    var busy by remember(key) { mutableStateOf(false) }
    var error by remember(key) { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null && editing) {
            busy = true
            scope.launch {
                val result = withContext(Dispatchers.IO) { runCatching {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                    require(bounds.outWidth > 0 && bounds.outHeight > 0)
                    var sample = 1
                    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1600) sample *= 2
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) } ?: throw IllegalArgumentException("Image unavailable")
                } }
                result.onSuccess { pending = it; changed = true; error = "" }.onFailure { error = "Не удалось открыть изображение" }
                busy = false
            }
        }
    }
    var savedAge by remember(key) { mutableStateOf(prefs.getString("age_$key", "").orEmpty()) }
    var savedAppearance by remember(key) { mutableStateOf(prefs.getString("appearance_$key", "").orEmpty()) }
    val shape = RoundedCornerShape(14.dp)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!readOnly) portrait?.let { bitmap ->
            Image(bitmap.asImageBitmap(), "Портрет персонажа", Modifier.size(100.dp, 132.dp).clip(shape).border(1.dp, Gold, shape).clickable { expanded = true }, contentScale = ContentScale.Crop)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(character.name, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                if (!readOnly) IconButton(onClick = {
                    name = character.name; age = savedAge; appearance = savedAppearance
                    pending = portrait; changed = false; error = ""; editing = true
                }) { Text("✎", color = Gold, style = MaterialTheme.typography.headlineMedium) }
            }
            Text("${character.subraceId?.let { GameCatalog.findSubrace(character.raceId, it)?.name } ?: GameCatalog.raceName(character.raceId)} · ${GameCatalog.className(character.classId)}", color = Gold, style = MaterialTheme.typography.bodyMedium)
            if (!readOnly && savedAge.isNotBlank()) Text("Возраст: $savedAge", style = MaterialTheme.typography.bodySmall)
            Text("${character.level} уровень", color = Gold, style = MaterialTheme.typography.titleMedium)
            val next = PlayActions.nextThreshold(character.level)
            val previous = PlayActions.nextThreshold(character.level - 1) ?: 0
            val progress = if (next == null) 1f else ((character.experience - previous).toFloat() / (next - previous).coerceAtLeast(1)).coerceIn(0f, 1f)
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp)), color = Gold)
            Text(if (next == null) "${character.experience} XP · Максимальный уровень" else "${character.experience} / $next XP", style = MaterialTheme.typography.bodySmall)
        }
    }
    if (!readOnly && savedAppearance.isNotBlank()) Text(savedAppearance)
    if (expanded && !readOnly) portrait?.let { bitmap -> Dialog(onDismissRequest = { expanded = false }) { Surface { Image(bitmap.asImageBitmap(), "Портрет", Modifier.fillMaxWidth().clickable { expanded = false }, contentScale = ContentScale.Fit) } } }
    if (editing && !readOnly) AlertDialog(
        onDismissRequest = { if (!busy) editing = false },
        title = { Text("Редактирование персонажа") },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            pending?.let { Image(it.asImageBitmap(), "Портрет", Modifier.height(140.dp).fillMaxWidth(), contentScale = ContentScale.Fit) }
            OutlinedButton(onClick = { picker.launch("image/*") }, enabled = !busy) { Text("Выбрать изображение") }
            if (pending != null) TextButton(onClick = { pending = null; changed = true }, enabled = !busy) { Text("Удалить изображение") }
            OutlinedTextField(name, { name = it }, label = { Text("Имя персонажа") }, singleLine = true)
            OutlinedTextField(age, { age = it }, label = { Text("Возраст") }, singleLine = true)
            OutlinedTextField(appearance, { appearance = it }, label = { Text("Внешность") }, minLines = 3)
            if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
        } },
        confirmButton = { TextButton(enabled = !busy && name.isNotBlank(), onClick = {
            busy = true
            scope.launch {
                val result = runCatching {
                    if (changed) withContext(Dispatchers.IO) {
                        val atomic = android.util.AtomicFile(file)
                        val bitmap = pending
                        if (bitmap == null) atomic.delete() else {
                            val stream = atomic.startWrite()
                            try { check(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)); atomic.finishWrite(stream) }
                            catch (e: Exception) { atomic.failWrite(stream); throw e }
                        }
                    }
                    DatabaseProvider.getDatabase(context).characterDao().rename(character.id, name.trim())
                    prefs.edit().putString("age_$key", age.trim()).putString("appearance_$key", appearance.trim()).apply()
                }
                result.onSuccess { portrait = pending; savedAge = age.trim(); savedAppearance = appearance.trim(); editing = false }.onFailure { error = "Не удалось сохранить изменения" }
                busy = false
            }
        }) { Text("Сохранить") } },
        dismissButton = { TextButton(enabled = !busy, onClick = { editing = false }) { Text("Отмена") } }
    )
}
