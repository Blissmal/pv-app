package com.powervault.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser
import com.powervault.data.AuthRepository
import com.powervault.domain.PVUser
import com.powervault.domain.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val user: PVUser? = null,
    val isAuthenticated: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val currentUser get() = authRepository.currentUser

    init {
        observeAuth()
    }

    private fun observeAuth() {
        viewModelScope.launch {
            authRepository.authState.collect { firebaseUser ->
                if (firebaseUser != null) {
                    loadUserProfile(firebaseUser.uid)
                } else {
                    _uiState.update { it.copy(isAuthenticated = false, user = null) }
                }
            }
        }
    }

    private fun loadUserProfile(uid: String) {
        viewModelScope.launch {
            when (val result = authRepository.getUser(uid)) {
                is Result.Success -> _uiState.update {
                    it.copy(isAuthenticated = true, user = result.data, isLoading = false)
                }
                is Result.Error -> _uiState.update {
                    it.copy(isAuthenticated = true, isLoading = false, error = result.message)
                }
                else -> {}
            }
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = authRepository.signIn(email, password)) {
                is Result.Success -> {} // Auth state listener handles redirect
                is Result.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
                else -> {}
            }
        }
    }

    fun signUp(email: String, password: String, displayName: String, phone: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = authRepository.signUp(email, password, displayName, phone)) {
                is Result.Success -> {} // Auth state listener handles redirect
                is Result.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
                else -> {}
            }
        }
    }

    fun signOut() {
        authRepository.signOut()
        _uiState.update { AuthUiState() }
    }

    fun clearError() = _uiState.update { it.copy(error = null) }
}
