package com.example.mobile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile.model.Server
import com.example.mobile.model.StatusRequest
import com.example.mobile.network.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ServersViewModel : ViewModel() {

    private val _servers = MutableStateFlow<List<Server>>(emptyList())
    val servers = _servers.asStateFlow()

    private val _error = MutableStateFlow("")
    val error = _error.asStateFlow()

    // READ
    fun loadServers() {
        viewModelScope.launch {
            try {
                _servers.value = ApiClient.service.getServers()
                _error.value = ""
            } catch (e: Exception) {
                _error.value = "No se pudieron cargar los servidores."
            }
        }
    }

    // UPDATE (encender / apagar)
    fun toggleStatus(server: Server) {
        val newStatus = if (server.status == "online") "offline" else "online"
        viewModelScope.launch {
            try {
                ApiClient.service.setStatus(server.id, StatusRequest(newStatus))
                loadServers()
            } catch (e: Exception) {
                _error.value = "No se pudo cambiar el estado."
            }
        }
    }

    // DELETE
    fun deleteServer(server: Server) {
        viewModelScope.launch {
            try {
                ApiClient.service.deleteServer(server.id)
                loadServers()
            } catch (e: Exception) {
                _error.value = "No se pudo eliminar el servidor."
            }
        }
    }
}
