package com.lucas.notasapp.data.preferences

import android.content.Context
import com.lucas.notasapp.viewmodel.NoteViewModel

class PreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences("notas_prefs", Context.MODE_PRIVATE)

    fun saveSort(field: NoteViewModel.SortField, direction: NoteViewModel.SortDirection){
        prefs.edit()
            .putString("sort_field", field.name)
            .putString("sort_direction", direction.name)
            .apply()
    }

    fun getSort(): Pair<NoteViewModel.SortField, NoteViewModel.SortDirection> {
        val field = prefs.getString("sort_field", NoteViewModel.SortField.FECHA_MODIFICACION.name)
        val direction = prefs.getString("sort_direction", NoteViewModel.SortDirection.DESC.name)

        return Pair(
            NoteViewModel.SortField.valueOf(field!!),
            NoteViewModel.SortDirection.valueOf(direction!!)
        )
    }

}