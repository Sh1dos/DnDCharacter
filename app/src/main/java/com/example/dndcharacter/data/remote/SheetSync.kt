package com.example.dndcharacter.data.remote

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.dndcharacter.domain.model.Character
import com.example.dndcharacter.domain.model.PlayState
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.delay
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

class SheetSync(context: Context) {
    private val prefs = context.getSharedPreferences("campaign_sheets", Context.MODE_PRIVATE)
    private val visibilityPrefs = context.getSharedPreferences("npc_visibility", Context.MODE_PRIVATE)
    fun visibility(code: String, doc: String): String = visibilityPrefs.getString("$code|$doc", "hidden") ?: "hidden"
    fun setVisibility(code: String, doc: String, uid: String, c: Character, mode: String, done: (Result<Unit>) -> Unit) {
        visibilityPrefs.edit().putString("$code|$doc", mode).apply()
        publish(if (doc == uid) code else "$code|${c.id}", uid, c, done)
    }
    private val db get() = FirebaseFirestore.getInstance()
    var bindings by mutableStateOf(prefs.all.mapNotNull { (k,v) -> (v as? Long)?.let { k to it } }.toMap())
        private set
    private val acknowledged = mutableMapOf<String, Map<String, Any>>()
    private val busy = mutableSetOf<String>()
    var status by mutableStateOf("")
        private set
    fun forgetCampaign(code: String) {
        acknowledged.keys.removeAll { it.startsWith("$code|") }
        val keys = bindings.keys.filter { it.substringBefore("|") == code }
        val edit = prefs.edit(); keys.forEach { edit.remove(it) }; edit.apply()
        bindings = bindings - keys.toSet()
    }
    fun isBound(code: String, id: Long): Boolean =
        bindings.any { (key, value) -> key.substringBefore("|") == code && value == id }

    fun bind(code: String, id: Long) {
        if (isBound(code, id)) return
        val key = "$code|$id"
        prefs.edit().putLong(key, id).apply()
        bindings = bindings + (key to id)
    }
    fun publish(code: String, uid: String, c: Character, done: (Result<Unit>) -> Unit) {
        val campaign = code.substringBefore("|")
        val docId = if (code.contains("|")) "${uid}_${c.id}" else uid
        val p = PlayState.decode(c.playState)
        val data = mapOf("name" to c.name, "race" to c.raceId, "class" to c.classId,
            "level" to c.level, "xp" to c.experience, "hp" to c.currentHp, "maxHp" to c.maxHp,
            "stats" to listOf(c.strength,c.dexterity,c.constitution,c.intelligence,c.wisdom,c.charisma),
            "state" to p.encode(), "ownerUid" to uid,
            "subraceId" to c.subraceId.orEmpty(), "subclassId" to c.subclassId.orEmpty(),
            "extraLanguageIds" to c.extraLanguageIds.orEmpty(), "dragonAncestryId" to c.dragonAncestryId.orEmpty(),
            "fightingStyleId" to c.fightingStyleId.orEmpty(), "classChoiceIds" to c.classChoiceIds.orEmpty(),
            "skillIds" to c.skillIds.orEmpty(), "featId" to c.featId.orEmpty())
        val key = "$campaign|$docId"
        val mode = visibility(campaign, docId)
        val signature = data + ("localVisibility" to mode)
        if (acknowledged[key] == signature) { done(Result.success(Unit)); return }
        if (!busy.add(key)) { done(Result.failure(IllegalStateException("Лист уже синхронизируется"))); return }
        val previous = acknowledged[key]?.filterKeys { it != "localVisibility" }
        status = "Синхронизация…"
        fun finish(result: Result<Unit>) {
            busy.remove(key)
            if (result.isSuccess && bindings[code] == c.id) acknowledged[key] = signature
            status = if (result.isSuccess) "Синхронизировано" else "Ошибка синхронизации: ${result.exceptionOrNull()?.localizedMessage}"
            done(result)
        }
        val base = db.collection("campaigns").document(campaign)
        // Only the master can write public NPC projections. Player sheets stay unchanged.
        db.runTransaction { transaction ->
            val snapshot = transaction.get(base)
            val sheet = base.collection("sheets").document(docId)
            val remote = transaction.get(sheet).data
            // Firestore represents integer fields as Long; normalize before comparison.
            fun normalized(value: Any?): Any? = when (value) {
                is Number -> value.toLong()
                is List<*> -> value.map { normalized(it) }
                is Map<*, *> -> value.mapValues { normalized(it.value) }
                else -> value
            }
            if (previous != null && normalized(remote) != normalized(previous) && normalized(remote) != normalized(data)) {
                throw IllegalStateException("Конфликт листа: данные на сервере изменились")
            }
            transaction.set(sheet, data)
            if (snapshot.getString("owner") == uid) {
                val publicDoc = base.collection("publicNpcs").document(docId)
                when (mode) {
                    "full" -> transaction.set(publicDoc, data + ("visibility" to "full"))
                    "basic" -> transaction.set(publicDoc, data.filterKeys { it in setOf("name", "race", "class", "level", "ownerUid") } + ("visibility" to "basic"))
                    else -> transaction.delete(publicDoc)
                }
            }
            Unit
        }.addOnSuccessListener { finish(Result.success(Unit)) }
            .addOnFailureListener { finish(Result.failure(it)) }
    }
    fun remove(code: String, docId: String, uid: String, done: (Result<Unit>) -> Unit) {
        val key = if (docId == uid) code else "$code|${docId.substringAfterLast('_')}"
        val cacheKey = "$code|$docId"
        if (!busy.add(cacheKey)) { done(Result.failure(IllegalStateException("Дождитесь синхронизации листа"))); return }
        val base = db.collection("campaigns").document(code)
        base.get().addOnSuccessListener { snapshot ->
            val batch = db.batch()
            batch.delete(base.collection("sheets").document(docId))
            if (snapshot.getString("owner") == uid) batch.delete(base.collection("publicNpcs").document(docId))
            batch.commit()
            .addOnSuccessListener {
                prefs.edit().remove(key).apply()
                bindings = bindings - key
                acknowledged.remove(cacheKey)
                busy.remove(cacheKey)
                done(Result.success(Unit))
            }.addOnFailureListener { busy.remove(cacheKey); done(Result.failure(it)) }
        }.addOnFailureListener { busy.remove(cacheKey); done(Result.failure(it)) }
    }
    fun observe(code: String, owner: String, uid: String, done: (Result<Map<String, Map<String, Any>>>) -> Unit): ListenerRegistration {
        val base = db.collection("campaigns").document(code)
        val master = owner == uid
        var privateSheets = emptyMap<String, Map<String, Any>>()
        var publicSheets = emptyMap<String, Map<String, Any>>()
        val query = if (master) base.collection("sheets") else base.collection("sheets").whereNotEqualTo("ownerUid", owner)
        val first = query.addSnapshotListener { s,e ->
            if (e != null) done(Result.failure(e)) else {
                privateSheets = s?.documents.orEmpty().associate { it.id to it.data.orEmpty() }
                done(Result.success(privateSheets + publicSheets))
            }
        }
        val second = if (master) null else base.collection("publicNpcs").addSnapshotListener { s,e ->
            if (e != null) done(Result.failure(e)) else {
                publicSheets = s?.documents.orEmpty().associate { it.id to it.data.orEmpty() }
                done(Result.success(privateSheets + publicSheets))
            }
        }
        return ListenerRegistration { first.remove(); second?.remove() }
    }
}

@Composable
fun rememberSheetSync(): SheetSync {
    val context = LocalContext.current.applicationContext
    return remember(context) { SheetSync(context) }
}

// Kept at activity level so edits made outside the sessions tab are published too.
@Composable
fun SyncSheets(sync: SheetSync, characters: List<Character>, repository: com.example.dndcharacter.data.repository.CharacterRepository, onStatus: (String) -> Unit) {
    val selected = sync.bindings.mapNotNull { (code,id) -> characters.find { it.id == id }?.let { code to it } }
    val latest by rememberUpdatedState(selected)
    val callback by rememberUpdatedState(onStatus)
    LaunchedEffect(sync) {
        while (true) {
            val pending = latest
            if (pending.isNotEmpty()) {
                val login = suspendCancellableCoroutine<Result<String>> { cont ->
                    MultiplayerRepository().login { if (cont.isActive) cont.resume(it) }
                }
                val uid = login.getOrNull()
                if (uid != null) {
                    var error: String? = null
                    for ((code, c) in pending) {
                        if (latest.none { it.first == code && it.second == c }) continue
                        val actions = suspendCancellableCoroutine<Result<List<com.google.firebase.firestore.DocumentSnapshot>>> { cont ->
                            val doc = if (code.contains("|")) "${uid}_${c.id}" else uid
                            com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("campaigns").document(code.substringBefore("|")).collection("sheets").document(doc).collection("actions").orderBy("created").get(com.google.firebase.firestore.Source.SERVER)
                                .addOnSuccessListener { if (cont.isActive) cont.resume(Result.success(it.documents)) }
                                .addOnFailureListener { if (cont.isActive) cont.resume(Result.failure(it)) }
                        }
                        if (actions.isFailure) { error = actions.exceptionOrNull()?.localizedMessage; continue }
                        var applied = false
                        try {
                            for (action in actions.getOrThrow()) {
                                if (repository.applyMasterAction(c.id, "${code.substringBefore("|")}/${action.id}", action.getString("kind").orEmpty(), action.getString("value").orEmpty())) applied = true
                            }
                        } catch (e: Exception) { error = e.localizedMessage; continue }
                        if (applied || latest.none { it.first == code && it.second == c }) continue
                        val result = suspendCancellableCoroutine<Result<Unit>> { cont ->
                            sync.publish(code, uid, c) { if (cont.isActive) cont.resume(it) }
                        }
                        result.exceptionOrNull()?.let { error = "Ошибка синхронизации: ${it.localizedMessage}" }
                    }
                    callback(error ?: "Синхронизировано")
                } else callback("Ошибка авторизации: ${login.exceptionOrNull()?.localizedMessage}")
            } else callback("")
            delay(2000)
        }
    }
}
