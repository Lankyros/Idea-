package com.lucas.notasapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.lucas.notasapp.data.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    var loading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var currentUser: FirebaseUser? = authRepository.currentUser
        private set

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            loading = true
            errorMessage = null
            val result = authRepository.login(email, password)
            loading = false
            result.onSuccess {
                currentUser = it
                onSuccess()
            }.onFailure {
                errorMessage = it.message
            }
        }
    }

    fun register(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            loading = true
            errorMessage = null
            val result = authRepository.register(email, password)
            loading = false
            result.onSuccess {
                currentUser = it
                onSuccess()
            }.onFailure {
                errorMessage = it.message
            }
        }
    }

    fun deleteAccount(onSuccess: () -> Unit, onError: (Exception) -> Unit = {}) {
        viewModelScope.launch {
            val result = authRepository.deleteAccount()
            result.onSuccess {
                currentUser = null
                onSuccess()
            }.onFailure { e ->
                errorMessage = e.message
                onError(e as Exception)
            }
        }
    }


    fun sendPasswordResetEmail(onSuccess: () -> Unit, onError: (Exception) -> Unit = {}) {
        viewModelScope.launch {
            val result = authRepository.sendPasswordResetEmail()
            result.onSuccess {
                onSuccess()
            }.onFailure { e ->
                errorMessage = e.message
                onError(e as Exception)
            }
        }
    }

    fun logout() {
        authRepository.logout()
        currentUser = null
    }
}
