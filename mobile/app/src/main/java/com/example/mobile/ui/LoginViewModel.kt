package com.example.mobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile.model.LoginRequest
import com.example.mobile.network.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginViewModel : ViewModel() {

    private val _loginOk = MutableStateFlow(false)
    val loginOk = _loginOk.asStateFlow()

    private val _error = MutableStateFlow("")
    val error = _error.asStateFlow()

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _error.value = "Introduce tu usuario y tu contraseña."
            return
        }
        viewModelScope.launch {
            try {
                ApiClient.service.login(LoginRequest(username.trim(), password))
                _loginOk.value = true
            } catch (e: HttpException) {
                _error.value = "Usuario o contraseña incorrectos."
            } catch (e: Exception) {
                _error.value = "No se pudo conectar con el servidor."
            }
        }
    }
}
