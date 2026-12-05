package com.example.dndcharacter.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.FieldValue
import java.security.SecureRandom

data class Campaign(val code: String, val name: String, val owner: String, val members: List<String>, val nicknames: Map<String, String> = emptyMap())

class MultiplayerRepository {
    private val auth get() = FirebaseAuth.getInstance()
    private val db get() = FirebaseFirestore.getInstance()
    fun login(done: (Result<String>) -> Unit) {
        try {
            auth.currentUser?.let { done(Result.success(it.uid)); return }
            auth.signInAnonymously().addOnSuccessListener {
                val uid = it.user?.uid
                done(if (uid != null) Result.success(uid) else Result.failure(IllegalStateException("Нет ID")))
            }.addOnFailureListener { done(Result.failure(it)) }
        } catch (e: Exception) { done(Result.failure(e)) }
    }
    fun observe(uid: String, done: (Result<List<Campaign>>) -> Unit): ListenerRegistration =
        db.collection("campaigns").whereArrayContains("members", uid).addSnapshotListener { snapshot, error ->
            if (error != null) done(Result.failure(error))
            else done(Result.success(snapshot?.documents.orEmpty().mapNotNull { doc ->
                if (doc.getBoolean("deleted") == true) return@mapNotNull null
                val name = doc.getString("name") ?: return@mapNotNull null
                val owner = doc.getString("owner") ?: return@mapNotNull null
                Campaign(doc.id, name, owner, (doc.get("members") as? List<*>)?.filterIsInstance<String>().orEmpty(), (doc.get("nicknames") as? Map<*, *>)?.entries?.mapNotNull { (k,v) -> if (k is String && v is String) k to v else null }?.toMap().orEmpty())
            }.sortedBy { it.name }))
        }
    fun create(uid: String, name: String, done: (Result<Unit>) -> Unit) {
        val random = SecureRandom()
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val code = (1..12).map { alphabet[random.nextInt(alphabet.length)] }.joinToString("")
        db.collection("campaigns").document(code).set(mapOf("name" to name, "owner" to uid, "members" to listOf(uid)))
            .addOnSuccessListener { done(Result.success(Unit)) }.addOnFailureListener { done(Result.failure(it)) }
    }
    fun join(uid: String, code: String, done: (Result<Unit>) -> Unit) {
        db.collection("campaigns").document(code).update("members", FieldValue.arrayUnion(uid))
            .addOnSuccessListener { done(Result.success(Unit)) }.addOnFailureListener { done(Result.failure(it)) }
    }
    fun rename(code: String, name: String, done: (Result<Unit>) -> Unit) = finish(db.collection("campaigns").document(code).update("name", name), done)
    fun nickname(code: String, uid: String, name: String, done: (Result<Unit>) -> Unit) = finish(db.collection("campaigns").document(code).update(com.google.firebase.firestore.FieldPath.of("nicknames", uid), name), done)
    fun leave(code: String, uid: String, done: (Result<Unit>) -> Unit) = finish(db.collection("campaigns").document(code).update("members", FieldValue.arrayRemove(uid)), done)
    fun delete(code: String, done: (Result<Unit>) -> Unit) = finish(db.collection("campaigns").document(code).update("deleted", true), done)
    private fun finish(task: com.google.android.gms.tasks.Task<Void>, done: (Result<Unit>) -> Unit) {
        task.addOnSuccessListener { done(Result.success(Unit)) }.addOnFailureListener { done(Result.failure(it)) }
    }
}
