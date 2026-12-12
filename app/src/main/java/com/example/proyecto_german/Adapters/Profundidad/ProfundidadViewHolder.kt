package com.example.proyecto_german.Adapters.Profundidad

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto_german.Model.Perforacion.Profundidad
import com.example.proyecto_german.databinding.ItemProfundidadBinding

class ProfundidadViewHolder(view: View) : RecyclerView.ViewHolder(view) {

    private val binding = ItemProfundidadBinding.bind(view)

    fun render(
        profundidad: Profundidad,
        onClickListener: (Profundidad) -> Unit,
        onClickVerGolpes: (Profundidad) -> Unit,
        onClickEditar: (Profundidad) -> Unit,
        onClickEliminar: (Profundidad) -> Unit
    ) {
        binding.itemProfundidadesInicial.text =
            profundidad.profundidadInicial?.toString()?.trim()?.ifBlank { "PENDIENTE" } ?: "PENDIENTE"
        binding.itemProfundidadesFinal.text =
            profundidad.profundidadFinal?.toString()?.trim()?.ifBlank { "PENDIENTE" } ?: "PENDIENTE"
        binding.sucs.text = "SUCS: ${profundidad.sucs.trim().ifBlank { "VACIO" }}"
        binding.valorDescripcion.text = profundidad.descripcion.trim().ifBlank { "PENDIENTE" }

        itemView.setOnClickListener { onClickListener(profundidad) }
        binding.botonVerGolpes.setOnClickListener { onClickVerGolpes(profundidad) }
        binding.botonEditarProfundidad.setOnClickListener { onClickEditar(profundidad) }
        binding.botonEliminarProfundidad.setOnClickListener { onClickEliminar(profundidad) }
    }
}
