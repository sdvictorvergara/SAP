package com.example.mobile.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mobile.R
import com.example.mobile.model.Server
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import kotlinx.coroutines.launch

class ServersActivity : AppCompatActivity() {

    private val viewModel: ServersViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_servers)

        val rvServers = findViewById<RecyclerView>(R.id.rvServers)
        val tvError = findViewById<TextView>(R.id.tvError)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        val fabAdd = findViewById<ExtendedFloatingActionButton>(R.id.fabAdd)

        val adapter = ServerAdapter(
            onToggle = { server -> viewModel.toggleStatus(server) },
            onDelete = { server -> confirmDelete(server) },
            onEdit = { server -> openForm(server.id) }
        )
        rvServers.layoutManager = LinearLayoutManager(this)
        rvServers.adapter = adapter

        btnLogout.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
        fabAdd.setOnClickListener { openForm(null) }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.servers.collect { adapter.servers = it } }
                launch { viewModel.error.collect { tvError.text = it } }
            }
        }
    }

    // Recarga la lista al volver del formulario
    override fun onResume() {
        super.onResume()
        viewModel.loadServers()
    }

    private fun openForm(serverId: String?) {
        val intent = Intent(this, ServerFormActivity::class.java)
        if (serverId != null) {
            intent.putExtra(ServerFormActivity.EXTRA_SERVER_ID, serverId)
        }
        startActivity(intent)
    }

    private fun confirmDelete(server: Server) {
        AlertDialog.Builder(this)
            .setMessage(R.string.confirm_delete)
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.deleteServer(server) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
