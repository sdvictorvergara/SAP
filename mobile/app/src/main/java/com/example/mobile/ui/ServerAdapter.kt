package com.example.mobile.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.mobile.R
import com.example.mobile.model.Server

class ServerAdapter(
    private val onToggle: (Server) -> Unit,
    private val onDelete: (Server) -> Unit,
    private val onEdit: (Server) -> Unit
) : RecyclerView.Adapter<ServerAdapter.ServerViewHolder>() {

    var servers: List<Server> = emptyList()
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    class ServerViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvIpv4: TextView = view.findViewById(R.id.tvIpv4)
        val tvIpv6: TextView = view.findViewById(R.id.tvIpv6)
        val btnPower: Button = view.findViewById(R.id.btnPower)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_server, parent, false)
        return ServerViewHolder(view)
    }

    override fun onBindViewHolder(holder: ServerViewHolder, position: Int) {
        val server = servers[position]
        val online = server.status == "online"

        holder.tvName.text = server.name
        holder.tvIpv4.text = "ipv4: ${server.ipv4}"
        holder.tvIpv6.text = "ipv6: ${server.ipv6}"

        holder.btnPower.setText(if (online) R.string.shut_down else R.string.start)
        holder.btnPower.setBackgroundColor(
            ContextCompat.getColor(holder.itemView.context, if (online) R.color.stop_button else R.color.start_button)
        )

        holder.btnPower.setOnClickListener { onToggle(server) }
        holder.btnDelete.setOnClickListener { onDelete(server) }
        holder.itemView.setOnClickListener { onEdit(server) }
    }

    override fun getItemCount(): Int = servers.size
}
