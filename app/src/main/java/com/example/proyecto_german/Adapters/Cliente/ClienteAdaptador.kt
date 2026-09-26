package com.example.proyecto_german.Adapters.Cliente
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto_german.Adapters.Cliente.ClienteViewHolder
import com.example.proyecto_german.Model.Cliente
import com.example.proyecto_german.R

class ClienteAdaptador(
    var clientes:List<Cliente>,
    private val clickSeleccion: (Cliente) -> Unit,
    private val clickEditar: (Cliente) -> Unit,
    private val clickEliminar:(Cliente)->Unit,
    private val clickVerProyectos:(Cliente)->Unit
): RecyclerView.Adapter<ClienteViewHolder>(){
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ClienteViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        return ClienteViewHolder(layoutInflater.inflate(R.layout.item_cliente, parent, false))
    }

    override fun onBindViewHolder(
        holder: ClienteViewHolder,
        position: Int
    ) {
        val item = clientes[position]
        holder.render(item, clickSeleccion, clickEditar, clickEliminar, clickVerProyectos)
    }

    override fun getItemCount(): Int = clientes.size;
    fun actualizarListaClientes(nuevaLista:List<Cliente>){
        clientes = nuevaLista
        notifyDataSetChanged()
    }
}