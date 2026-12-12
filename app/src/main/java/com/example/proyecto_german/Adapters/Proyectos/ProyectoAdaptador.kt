
package com.example.proyecto_german.Adapters.Proyectos

import android.view.LayoutInflater
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto_german.Model.Proyecto
import android.view.ViewGroup
import com.example.proyecto_german.Model.Cliente
import com.example.proyecto_german.R
class ProyectoAdaptador(
    var proyectos:List<Proyecto>,
    private val clickSeleccion:(Proyecto) -> Unit,
    private val clickEditar:(Proyecto)->Unit,
    private val clickEliminar:(Proyecto)->Unit,
    private val clickVerPerforaciones:(Proyecto)->Unit
): RecyclerView.Adapter<ProyectoViewHolder>(){
    override fun onCreateViewHolder(
        parent:ViewGroup,
        viewType:Int,
    ):ProyectoViewHolder{
        val layoutInflater = LayoutInflater.from(parent.context)
        return ProyectoViewHolder(layoutInflater.inflate(R.layout.item_proyectos,parent,false))
    }
    override fun onBindViewHolder(
        holder:ProyectoViewHolder,
        position:Int
    ){
        val item = proyectos[position]
        holder.render(item,clickSeleccion,clickEditar,clickEliminar,clickVerPerforaciones)
    }
    override fun getItemCount(): Int = proyectos.size
    fun actualizarListaProyecto(nuevaLista:List<Proyecto>){
        proyectos = nuevaLista
        notifyDataSetChanged()
    }
}