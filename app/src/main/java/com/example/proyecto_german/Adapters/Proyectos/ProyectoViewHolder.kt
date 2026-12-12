package com.example.proyecto_german.Adapters.Proyectos
import com.example.proyecto_german.Model.Proyecto
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto_german.Model.Cliente
import com.example.proyecto_german.databinding.ItemProyectosBinding

class ProyectoViewHolder(view: View): RecyclerView.ViewHolder(view) {
    val binding = ItemProyectosBinding.bind(view)

    fun render(proyecto: Proyecto,
               //cliente: Cliente,
               clickSeleccion:(Proyecto)->Unit,
               clickEditar:(Proyecto)->Unit,
               clickEliminar:(Proyecto)->Unit,
               clickVerPerforaciones:(Proyecto)->Unit){
        binding.tvNombreProyecto.text = proyecto.nombre
       // binding.tvClienteProyecto.text = cliente.nombre
        binding.tvFechaProyecto.text = "FECHA PENDIENTE"
        binding.tvUbicacionProyecto.text = "UBICACIÓN PENDIENTE"

        binding.btnVerPerforacion.setOnClickListener{
            clickVerPerforaciones(proyecto)
        }
        binding.btnEditarProyecto.setOnClickListener{
            clickEditar(proyecto)
        }
        binding.btnEliminarProyecto.setOnClickListener{
            clickEliminar(proyecto)
        }
    }
}