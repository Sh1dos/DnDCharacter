package com.example.dndcharacter.ui.screens

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.dndcharacter.data.local.DatabaseProvider
import com.example.dndcharacter.domain.model.Character
import kotlinx.coroutines.launch

@Composable
fun PrivateJournal(character: Character) {
    val dao = DatabaseProvider.getDatabase(LocalContext.current).characterDao()
    val scope = rememberCoroutineScope()
    var text by remember(character.id) { mutableStateOf(character.journal) }
    Text("Личный дневник")
    Text("Только на этом устройстве. Не передаётся в кампанию.")
    OutlinedTextField(text, { text = it; val saved = it; scope.launch { dao.updateJournal(character.id, saved) } }, modifier = Modifier.fillMaxWidth(), minLines = 6, label = { Text("Записи приключений") })
}
