package com.example.mobile.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mobile.model.Server

// Misma paleta que el frontend
private val Colores = darkColorScheme(
    primary = Color(0xFF0051FF),
    background = Color(0xFF1C2630),
    surface = Color(0xFF1C2630),
    onBackground = Color(0xFFF2F5F7),
    onSurface = Color(0xFFF2F5F7),
    onSurfaceVariant = Color(0xFFB1BCC2),
    outline = Color(0xFFB1BCC2),
    error = Color(0xFFDC4E3C)
)

class ServerFormActivity : ComponentActivity() {

    companion object {
        const val EXTRA_SERVER_ID = "server_id"
    }

    private val viewModel: ServerFormViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) {
            viewModel.load(intent.getStringExtra(EXTRA_SERVER_ID))
        }

        setContent {
            MaterialTheme(colorScheme = Colores) {
                ServerFormScreen(viewModel, onClose = { finish() })
            }
        }
    }
}

@Composable
fun ServerFormScreen(viewModel: ServerFormViewModel, onClose: () -> Unit) {
    val server by viewModel.server.collectAsState()
    val error by viewModel.error.collectAsState()
    val saved by viewModel.saved.collectAsState()

    // Al guardar correctamente se cierra la pantalla
    LaunchedEffect(saved) {
        if (saved) onClose()
    }

    Scaffold { padding ->
        Box(modifier = Modifier.padding(padding)) {
            val current = server
            if (current == null) {
                Text(text = error.ifEmpty { "Cargando…" }, modifier = Modifier.padding(16.dp))
            } else {
                ServerForm(current, error, onSave = { viewModel.save(it) }, onCancel = onClose)
            }
        }
    }
}

@Composable
fun ServerForm(server: Server, error: String, onSave: (Server) -> Unit, onCancel: () -> Unit) {
    var draft by remember { mutableStateOf(server) }
    val isNew = server.id.isEmpty()

    Column(modifier = Modifier.fillMaxSize().imePadding()) {

        // Cabecera: en un servidor existente incluye el botón Volver
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 16.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isNew) {
                TextButton(onClick = onCancel) { Text("← Volver") }
            } else {
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = if (isNew) "Añadir servidor" else "Editar servidor",
                fontSize = 24.sp
            )
        }

        // Campos con scroll
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Campo("Name", draft.name) { draft = draft.copy(name = it) }

            Text("Network")
            Campo("MAC", draft.mac) { draft = draft.copy(mac = it) }
            Campo("IPv4", draft.ipv4) { draft = draft.copy(ipv4 = it) }
            Campo("IPv6", draft.ipv6) { draft = draft.copy(ipv6 = it) }

            Text("System")
            Campo("OS", draft.os) { draft = draft.copy(os = it) }
            Campo("CPU", draft.cpu) { draft = draft.copy(cpu = it) }
            Campo("GPU", draft.gpu) { draft = draft.copy(gpu = it) }
            Campo("RAM", draft.ram) { draft = draft.copy(ram = it) }
            Campo("Storage", draft.storage) { draft = draft.copy(storage = it) }

            Text("System Credentials")
            Campo("User", draft.systemUser) { draft = draft.copy(systemUser = it) }
            Campo("Password", draft.systemPassword, password = true) { draft = draft.copy(systemPassword = it) }

            Text("DB Credentials")
            Campo("DB User", draft.dbUser) { draft = draft.copy(dbUser = it) }
            Campo("DB Password", draft.dbPassword, password = true) { draft = draft.copy(dbPassword = it) }
        }

        // Barra inferior fija: siempre visible
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (error.isNotEmpty()) {
                Text(text = error, color = MaterialTheme.colorScheme.error)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                    Text("Cancelar")
                }
                Button(onClick = { onSave(draft) }, modifier = Modifier.weight(1f)) {
                    Text("Confirmar")
                }
            }
        }
    }
}

@Composable
fun Campo(label: String, value: String, password: Boolean = false, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = Modifier.fillMaxWidth()
    )
}