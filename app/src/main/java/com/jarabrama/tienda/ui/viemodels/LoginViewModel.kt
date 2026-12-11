package com.jarabrama.tienda.ui.viemodels

import androidx.lifecycle.ViewModel
import com.jarabrama.tienda.usecases.authentication.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
) : ViewModel()
