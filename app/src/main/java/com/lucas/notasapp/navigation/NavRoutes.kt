package com.lucas.notasapp.navigation

sealed class NavRoutes(val route: String) {
    object Login : NavRoutes("login")
    object Register : NavRoutes("register")
    object Home : NavRoutes("home")
    object NoteDetail : NavRoutes("note_detail/{noteId}") {
        fun createRoute(noteId: String?) =
            if (noteId == null) "note_detail/null" else "note_detail/$noteId"
    }
    object ChangePassword : NavRoutes("changePassword")
}