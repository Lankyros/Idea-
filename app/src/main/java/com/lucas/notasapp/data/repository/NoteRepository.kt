package com.lucas.notasapp.data.repository

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.lucas.notasapp.data.models.Nota
import kotlinx.coroutines.tasks.await

class NoteRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    suspend fun getNotes(): List<Nota> {
        val userId = auth.currentUser?.uid ?: return emptyList()
        return try {
            db.collection("notas")
                .whereEqualTo("userId", userId)
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(Nota::class.java) }
        } catch (e: Exception) {
            Log.e("Firestore", "Error al obtener notas", e)
            emptyList()
        }
    }

    suspend fun saveNote(nota: Nota) {
        val now = Timestamp.now()
        val userId = auth.currentUser?.uid ?: return
        val docRef = if (nota.id.isEmpty()) db.collection("notas").document() else db.collection("notas").document(nota.id)

        val nuevaNota = nota.copy(
            id = docRef.id,
            userId = userId,
            fechaCreacion = nota.fechaCreacion ?: now,
            fechaModificacion = now,
            tituloLower = nota.titulo.lowercase()
        )

        docRef.set(nuevaNota).await()
    }

    suspend fun deleteNote(noteId: String) {
        db.collection("notas").document(noteId).delete().await()
    }
}
