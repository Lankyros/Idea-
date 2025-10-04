package com.lucas.notasapp.ui.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lucas.notasapp.data.models.Nota
import com.lucas.notasapp.utils.DateUtils
import com.lucas.notasapp.viewmodel.NoteViewModel

@Composable
fun HomeScreen(
    onNoteClick: (Nota) -> Unit,
    onNewNote: () -> Unit,
    viewModel: NoteViewModel
) {
    val notas by viewModel.notas.collectAsState()
    val sortField by viewModel.sortField.collectAsState(initial = NoteViewModel.SortField.FECHA_MODIFICACION)
    val sortDirection by viewModel.sortDirection.collectAsState(initial = NoteViewModel.SortDirection.DESC)

    LaunchedEffect(Unit) {
        viewModel.loadNotes()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SortBar(
            sortField = sortField,
            sortDirection = sortDirection,
            onChangeField = { field -> viewModel.changeSort(field, sortDirection) },
            onChangeDirection = {
                val newDirection =
                    if (sortDirection == NoteViewModel.SortDirection.ASC)
                        NoteViewModel.SortDirection.DESC
                    else
                        NoteViewModel.SortDirection.ASC
                viewModel.changeSort(sortField, newDirection)
            }
        )

        LazyColumn {
            items(notas) { nota ->
                NoteItem(
                    nota = nota,
                    onClick = { onNoteClick(nota) }
                )
            }
        }
    }
}

@Composable
fun NoteItem(nota: Nota, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(nota.titulo, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(nota.contenido, style = MaterialTheme.typography.bodyMedium)

            nota.fechaCreacion?.toDate()?.let {
                Text(
                    "Creado: ${DateUtils.formatDate(it)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            nota.fechaModificacion?.toDate()?.let {
                Text(
                    "Modificado: ${DateUtils.formatDate(it)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun SortBar(
    sortField: NoteViewModel.SortField,
    sortDirection: NoteViewModel.SortDirection,
    onChangeField: (NoteViewModel.SortField) -> Unit,
    onChangeDirection: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = Icons.Default.Sort,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )

        Spacer(modifier = Modifier.width(4.dp))

        Box {
            TextButton(onClick = { expanded = true }) {
                Text(
                    text = when (sortField) {
                        NoteViewModel.SortField.FECHA_CREACION -> "Fecha de creación"
                        NoteViewModel.SortField.FECHA_MODIFICACION -> "Fecha de modificación"
                    }
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Fecha de creación") },
                    onClick = {
                        onChangeField(NoteViewModel.SortField.FECHA_CREACION)
                        expanded = false
                    }
                )
                DropdownMenuItem(
                    text = { Text("Fecha de modificación") },
                    onClick = {
                        onChangeField(NoteViewModel.SortField.FECHA_MODIFICACION)
                        expanded = false
                    }
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(onClick = { onChangeDirection() }) {
            Icon(
                imageVector = if (sortDirection == NoteViewModel.SortDirection.ASC)
                    Icons.Default.ArrowUpward
                else
                    Icons.Default.ArrowDownward,
                contentDescription = "Cambiar dirección"
            )
        }
    }
}

