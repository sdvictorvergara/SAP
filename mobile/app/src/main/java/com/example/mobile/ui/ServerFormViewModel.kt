package com.example.mobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile.model.Server
import com.example.mobile.network.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ServerFormViewModel : ViewModel() {

    // null = cargando
    private val _server = MutableStateFlow<Server?>(null)
    val server = _server.asStateFlow()

    private val _error = MutableStateFlow("")
    val error = _error.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved = _saved.asStateFlow()

    // Sin id = servidor nuevo; con id = se carga el existente
    fun load(id: String?) {
        if (id == null) {
            _server.value = Server()
            return
        }
        viewModelScope.launch {
            try {
                _server.value = ApiClient.service.getServer(id)
            } catch (e: Exception) {
                _error.value = "No se pudo cargar el servidor."
            }
        }
    }

    // CREATE o UPDATE
    fun save(server: Server) {
        if (server.name.isBlank() || server.mac.isBlank()) {
            _error.value = "El nombre y la MAC son obligatorios."
            return
        }
        if (server.ipv4.isNotBlank() && !Regex("^(\\d{1,3}\\.){3}\\d{1,3}$").matches(server.ipv4.trim())) {
            _error.value = "La IPv4 no es válida. Ejemplo: 192.168.1.10"
            return
        }
        viewModelScope.launch {
            try {
                if (server.id.isEmpty()) {
                    ApiClient.service.createServer(server)
                } else {
                    ApiClient.service.updateServer(server.id, server)
                }
                _saved.value = true
            } catch (e: Exception) {
                _error.value = "No se pudo guardar el servidor."
            }
        }
    }
}
