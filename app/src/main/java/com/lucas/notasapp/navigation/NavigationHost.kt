package com.lucas.notasapp.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lucas.notasapp.data.models.Nota
import com.lucas.notasapp.ui.screens.auth.ChangePasswordScreen
import com.lucas.notasapp.ui.screens.drawer.DrawerScreen
import com.lucas.notasapp.ui.screens.auth.LoginScreen
import com.lucas.notasapp.ui.screens.note.NoteDetailScreen
import com.lucas.notasapp.viewmodel.AuthViewModel
import com.lucas.notasapp.ui.screens.auth.RegisterScreen
import com.lucas.notasapp.viewmodel.NoteViewModel


@Composable
fun NavigationHost() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val noteViewModel: NoteViewModel = viewModel()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val isUserLoggedIn = authViewModel.currentUser != null
    val startDestination by remember { mutableStateOf(if (isUserLoggedIn) NavRoutes.Home.route else NavRoutes.Login.route) }

    NavHost(navController, startDestination = startDestination) {
        composable(NavRoutes.Login.route) {
            LoginScreen(
                email = email,
                password = password,
                onEmailChange = { email = it },
                onPasswordChange = { password = it },
                onLoginClick = {
                    authViewModel.login(email, password) {
                        email = ""
                        password = ""
                        navController.navigate(NavRoutes.Home.route) {
                            popUpTo(NavRoutes.Login.route) { inclusive = true }
                        }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(NavRoutes.Register.route)
                },
                isLoading = authViewModel.loading,
                errorMessage = authViewModel.errorMessage
            )
        }
        composable(NavRoutes.Register.route) {
            RegisterScreen(
                email = email,
                password = password,
                onEmailChange = { email = it },
                onPasswordChange = { password = it },
                onRegisterClick = {
                    authViewModel.register(email, password) {
                        email = ""
                        password = ""
                        navController.navigate(NavRoutes.Home.route) {
                            popUpTo(NavRoutes.Register.route) { inclusive = true }
                        }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                isLoading = authViewModel.loading,
                errorMessage = authViewModel.errorMessage
            )
        }

        composable(NavRoutes.ChangePassword.route) {
            ChangePasswordScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() }
            )
        }


        composable(NavRoutes.Home.route) {
            DrawerScreen(
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(NavRoutes.Login.route) {
                        popUpTo(NavRoutes.Home.route) { inclusive = true }
                    }
                },
                onChangePassword = { navController.navigate(NavRoutes.ChangePassword.route) },
                onDeleteAccount = {
                    authViewModel.deleteAccount(
                        onSuccess = {
                            navController.navigate(NavRoutes.Login.route) {
                                popUpTo(NavRoutes.Home.route) { inclusive = true }
                            }
                        },
                        onError = { e -> Log.e("Auth", "Error al eliminar cuenta", e) }
                    )
                },
                viewModel = noteViewModel,
                onNoteClick = { note ->
                    navController.navigate(NavRoutes.NoteDetail.createRoute(note.id))
                },
                onNewNote = {
                    navController.navigate(NavRoutes.NoteDetail.createRoute(null))
                }
            )
        }
        composable(
            NavRoutes.NoteDetail.route,
            arguments = listOf(navArgument("noteId") { nullable = true })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")
            val notas by noteViewModel.notas.collectAsState()
            val nota = notas.find { it.id == noteId }

            NoteDetailScreen(
                nota = nota,
                onSave = { titulo, contenido ->
                    noteViewModel.saveNote(
                        nota?.copy(titulo = titulo, contenido = contenido)
                            ?: Nota(titulo = titulo, contenido = contenido)
                    )
                    navController.popBackStack()
                },
                onDelete = {
                    nota?.let { noteViewModel.deleteNote(it.id) }
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}