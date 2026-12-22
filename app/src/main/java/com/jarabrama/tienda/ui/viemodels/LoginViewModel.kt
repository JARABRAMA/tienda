package com.jarabrama.tienda.ui.viemodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarabrama.tienda.R
import com.jarabrama.tienda.domain.model.User
import com.jarabrama.tienda.ui.events.LoginEvents
import com.jarabrama.tienda.ui.states.LoginUiState
import com.jarabrama.tienda.usecases.authentication.LoginUseCase
import com.jarabrama.tienda.usecases.user.LoadTrustedUsersUseCase
import com.jarabrama.tienda.usecases.user.SaveTrustedUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val loadTrustedUsersUseCase: LoadTrustedUsersUseCase,
    private val saveTrustedUserUseCase: SaveTrustedUserUseCase,
    @param:ApplicationContext private val context: Context,
) : ViewModel() {


    private val _state = MutableStateFlow(LoginUiState())
    val state = _state.asStateFlow()

    init {
        loadTrustedUsers()
    }

    private fun loadTrustedUsers() {
        viewModelScope.launch {
            loadTrustedUsersUseCase.execute().onSuccess { users ->
                _state.update { it.copy(trustedUsers = users) }
            }
        }
    }

    fun onEvent(event: LoginEvents) {
        when (event) {
            is LoginEvents.OnInputPassword -> {
                onInputPassword(value = event.value)
            }

            is LoginEvents.OnInputUserName -> {
                onInputUserName(event.value)
            }

            LoginEvents.OnSubmit -> {
                onSubmit()
            }

            is LoginEvents.OnRememberUserChange -> {
                _state.update { it.copy(rememberUser = event.remember) }
            }

            is LoginEvents.OnSelectTrustedUser -> {
                _state.update {
                    it.copy(
                        usernameInput = event.user.username,
                        passwordInput = event.user.password,
                        usernameErrorMessage = null,
                        passwordErrorMessage = null,
                        fromError = null,
                    )
                }
                onSubmit()
            }
        }
    }

    private fun onInputPassword(value: String) =
        _state.update {
            it.copy(
                passwordInput = value,
                passwordErrorMessage = null,
                fromError = null,
            )
        }

    private fun onInputUserName(value: String) =
        _state.update {
            it.copy(
                usernameInput = value,
                usernameErrorMessage = null,
                fromError = null,
            )
        }

    private fun onSubmit() {
        _state.update {
            it.copy(
                isLoading = false,
                fromError = null,
                usernameErrorMessage = null,
                passwordErrorMessage = null,
            )
        }
        if (usernameBlank()) return
        if (passwordBlank()) return
        if (passwordLengthLessThanSixDigits()) return

        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            loginUseCase.execute(
                username = _state.value.usernameInput,
                password = _state.value.passwordInput
            ).onSuccess { loggedUser ->
                if (_state.value.rememberUser) {
                    saveTrustedUserUseCase.execute(
                        User(
                            id = loggedUser.id,
                            name = loggedUser.name,
                            username = loggedUser.username,
                            password = _state.value.passwordInput,
                        )
                    )
                }
                _state.update { it.copy(isLoading = false, isSuccessLogin = true) }
            }.onFailure { error ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        fromError = error.message ?: context.getString(R.string.invalid_credentials),
                    )
                }
            }
        }
    }

    private fun passwordLengthLessThanSixDigits(): Boolean {
        if (_state.value.passwordInput.length < 6) {
            _state.update { it.copy(passwordErrorMessage = context.getString(R.string.password_length)) }
            return true
        }
        return false
    }

    private fun passwordBlank(): Boolean {
        if (_state.value.passwordInput.isBlank()) {
            _state.update { it.copy(passwordErrorMessage = context.getString(R.string.mandatory_password)) }
            return true
        }
        return false
    }

    private fun usernameBlank(): Boolean {
        if (_state.value.usernameInput.isBlank()) {
            _state.update { it.copy(usernameErrorMessage = context.getString(R.string.mandatory_username)) }
            return true
        }
        return false
    }
}
