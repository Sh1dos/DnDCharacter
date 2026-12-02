package com.example.dndcharacter.data.remote

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.dndcharacter.domain.model.Character
import com.example.dndcharacter.domain.model.PlayState
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class SheetSync(context: Context) {
    private val prefs = context.getSharedPreferences("campaign_sheets", Context.MODE_PRIVATE)
    private val db get() = FirebaseFirestore.getInstance()
    var bindings by mutableStateOf(prefs.all.mapNotNull { (k,v) -> (v as? Long)?.let { k to it } }.toMap())
        private set
    fun bind(code: String, id: Long) {
        prefs.edit().putLong(code, id).apply()
        bindings = bindings + (code to id)
    }
    fun publish(code: String, uid: String, c: Character, done: (Result<Unit>) -> Unit) {
        val p = PlayState.decode(c.playState)
        val data = mapOf("name" to c.name, "race" to c.raceId, "class" to c.classId,
            "level" to c.level, "xp" to c.experience, "hp" to c.currentHp, "maxHp" to c.maxHp,
            "stats" to listOf(c.strength,c.dexterity,c.constitution,c.intelligence,c.wisdom,c.charisma),
            "state" to p.encode())
        db.collection("campaigns").document(code).collection("sheets").document(uid).set(data)
            .addOnSuccessListener { done(Result.success(Unit)) }.addOnFailureListener { done(Result.failure(it)) }
    }
    fun observe(code: String, done: (Result<Map<String, Map<String, Any>>>) -> Unit): ListenerRegistration =
        db.collection("campaigns").document(code).collection("sheets").addSnapshotListener { s,e ->
            if (e != null) done(Result.failure(e)) else done(Result.success(s?.documents.orEmpty().associate { it.id to it.data.orEmpty() }))
        }
}

@Composable
fun rememberSheetSync(): SheetSync {
    val context = LocalContext.current.applicationContext
    return remember(context) { SheetSync(context) }
}

// Kept at activity level so edits made outside the sessions tab are published too.
@Composable
fun SyncSheets(sync: SheetSync, characters: List<Character>, onStatus: (String) -> Unit) {
    val selected = sync.bindings.mapNotNull { (code,id) -> characters.find { it.id == id }?.let { code to it } }
    LaunchedEffect(selected) {
        if (selected.isNotEmpty()) MultiplayerRepository().login { result ->
            result.onSuccess { uid -> selected.forEach { (code,c) ->
                sync.publish(code,uid,c) { r -> r.onFailure { onStatus("Ошибка синхронизации: ${it.localizedMessage}") } }
            } }.onFailure { onStatus("Ошибка авторизации: ${it.localizedMessage}") }
        }
    }
}
