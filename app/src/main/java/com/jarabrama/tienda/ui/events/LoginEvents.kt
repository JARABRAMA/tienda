package com.jarabrama.tienda.ui.events

import com.jarabrama.tienda.domain.model.User

sealed interface LoginEvents {
    data class OnInputUserName(val value: String) : LoginEvents
    data class OnInputPassword(val value: String) : LoginEvents
    data class OnRememberUserChange(val remember: Boolean) : LoginEvents
    data class OnSelectTrustedUser(val user: User) : LoginEvents
    data object OnSubmit : LoginEvents
}
