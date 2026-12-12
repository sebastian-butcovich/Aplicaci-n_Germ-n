package com.example.proyecto_german.Adapters.Proyectos

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto_german.Model.Proyecto
import com.example.proyecto_german.databinding.ItemProyectosBinding

class ProyectoViewHolder(view: View) : RecyclerView.ViewHolder(view) {

    private val binding = ItemProyectosBinding.bind(view)

    fun render(
        proyecto: Proyecto,
        clickEditar: (Proyecto) -> Unit,
        clickEliminar: (Proyecto) -> Unit,
        clickVerPerforaciones: (Proyecto) -> Unit
    ) {
        binding.tvNombreProyecto.text = proyecto.nombre
        binding.tvFechaProyecto.text = "FECHA PENDIENTE"
        binding.tvUbicacionProyecto.text = "UBICACIÓN PENDIENTE"

        binding.btnVerPerforacion.setOnClickListener { clickVerPerforaciones(proyecto) }
        binding.btnEditarProyecto.setOnClickListener { clickEditar(proyecto) }
        binding.btnEliminarProyecto.setOnClickListener { clickEliminar(proyecto) }
    }
}
