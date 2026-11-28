package com.example.ringtone

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RingtoneAdapter(
    private val lista: List<Ringtone>,
    private val onPlay: (Ringtone) -> Unit,
    private val onDownload: (Ringtone) -> Unit
) : RecyclerView.Adapter<RingtoneAdapter.VH>() {

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvNombre: TextView = v.findViewById(R.id.tvNombre)
        val btnPlay: ImageButton = v.findViewById(R.id.btnPlay)
        val btnDescargar: ImageButton = v.findViewById(R.id.btnDescargar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ringtone, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = lista[position]
        holder.tvNombre.text = item.nombre
        holder.btnPlay.setOnClickListener { onPlay(item) }
        holder.btnDescargar.setOnClickListener { onDownload(item) }
    }

    override fun getItemCount() = lista.size
}
