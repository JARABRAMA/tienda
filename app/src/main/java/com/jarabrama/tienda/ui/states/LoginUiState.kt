package com.jarabrama.tienda.ui.states

import com.jarabrama.tienda.domain.model.User

data class LoginUiState(
    val isLoading: Boolean = false,
    val fromError: String? = null,
    val usernameInput: String = "",
    val passwordInput: String = "",
    val usernameErrorMessage: String? = null,
    val passwordErrorMessage: String? = null,
    val isSuccessLogin: Boolean = false,
    val rememberUser: Boolean = false,
    val trustedUsers: List<User> = emptyList(),
)