package com.lucas.notasapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lucas.notasapp.data.models.Nota
import com.lucas.notasapp.data.preferences.PreferencesManager
import com.lucas.notasapp.data.repository.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NoteViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val noteRepository = NoteRepository()
    private val prefs = PreferencesManager(application)
    private var allNotes: List<Nota> = emptyList()

    private val _notas = MutableStateFlow<List<Nota>>(emptyList())
    val notas: StateFlow<List<Nota>> = _notas

    private val _sortField = MutableStateFlow(prefs.getSort().first)
    val sortField: StateFlow<SortField> = _sortField

    private val _sortDirection = MutableStateFlow(prefs.getSort().second)
    val sortDirection: StateFlow<SortDirection> = _sortDirection

    enum class SortField { FECHA_CREACION, FECHA_MODIFICACION }
    enum class SortDirection { ASC, DESC }

    fun loadNotes() {
        viewModelScope.launch {
            allNotes = noteRepository.getNotes()
            applySort()
        }
    }

    private fun applySort() {
        val sorted = when (_sortField.value) {
            SortField.FECHA_CREACION ->
                if (_sortDirection.value == SortDirection.ASC)
                    allNotes.sortedBy { it.fechaCreacion }
                else allNotes.sortedByDescending { it.fechaCreacion }

            SortField.FECHA_MODIFICACION ->
                if (_sortDirection.value == SortDirection.ASC)
                    allNotes.sortedBy { it.fechaModificacion }
                else allNotes.sortedByDescending { it.fechaModificacion }
        }
        _notas.value = sorted
    }

    fun changeSort(field: SortField, direction: SortDirection) {
        _sortField.value = field
        _sortDirection.value = direction
        prefs.saveSort(field, direction)
        applySort()
    }

    fun searchNotesLocal(query: String) {
        if (query.isEmpty()) applySort()
        else _notas.value = allNotes.filter { it.titulo.contains(query, ignoreCase = true) }
    }

    fun saveNote(nota: Nota) {
        viewModelScope.launch {
            noteRepository.saveNote(nota)
            loadNotes()
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            noteRepository.deleteNote(noteId)
            loadNotes()
        }
    }
}
