package com.example.proyecto_german.Adapters.Cliente

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto_german.Model.Cliente
import com.example.proyecto_german.databinding.ItemClienteBinding

class ClienteViewHolder(view: View): RecyclerView.ViewHolder(view) {
    val binding = ItemClienteBinding.bind(view)

    fun render(clienteModel: Cliente,
               clickSeleccion: (Cliente) -> Unit,
               clickEditar: (Cliente) -> Unit,
               clickEliminar: (Cliente) -> Unit,
               clickVerProyectos: (Cliente) -> Unit){
        binding.tvInicialCliente.text = clienteModel.nombre.substring(0,1)
        binding.tvNombreCliente.text = clienteModel.nombre
        binding.tvNombreEmpresa.text = if(clienteModel.empresa.equals("")){"EMPRESA PENDIENTE"}else{clienteModel.empresa}
        binding.tvTelefonoCliente.text = if(clienteModel.telefono.equals("")){"TÉLEFONO PENDIENTE"}else{clienteModel.telefono}
        binding.tvEmailCliente.text = if(clienteModel.email.equals("")){"EMAIL PENDIENTE"}else{clienteModel.email}
        binding.btnVerProyectos.setOnClickListener {
            clickVerProyectos(clienteModel)
        }
        binding.btnVerDetalles.setOnClickListener{
            clickSeleccion(clienteModel)
        }
        binding.btnEditarCliente.setOnClickListener{
            clickEditar(clienteModel)
        }
        binding.btnEliminarCliente.setOnClickListener{
            clickEliminar(clienteModel)
        }
    }
}