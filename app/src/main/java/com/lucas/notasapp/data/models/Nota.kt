package com.lucas.notasapp.data.models

import com.google.firebase.Timestamp

data class Nota(
    var id: String = "",
    var titulo: String = "",
    var contenido: String = "",
    var userId: String = "",
    var fechaCreacion: Timestamp? = null,
    var fechaModificacion: Timestamp? = null,
    val tituloLower: String = ""
)