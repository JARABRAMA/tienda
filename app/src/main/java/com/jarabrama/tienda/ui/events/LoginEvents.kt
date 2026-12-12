package com.jarabrama.tienda.ui.events

sealed interface LoginEvents {
    class OnInputUserName(val value: String): LoginEvents
    class OnInputPassword(val value: String): LoginEvents
    object OnSubmit: LoginEvents
}