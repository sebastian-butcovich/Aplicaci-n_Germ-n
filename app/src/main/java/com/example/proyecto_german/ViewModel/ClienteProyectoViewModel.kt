package com.example.proyecto_german.ViewModel

import androidx.core.content.ContentProviderCompat.requireContext
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.proyecto_german.Repository.ClienteProyectoRepository
import com.example.proyecto_german.Model.Cliente
import androidx.lifecycle.viewModelScope
import com.example.proyecto_german.Model.Proyecto
import com.example.proyecto_german.Util.mostrarDialogoError
import kotlinx.coroutines.launch

class ClienteProyectoViewModel(
    private val repository:ClienteProyectoRepository): ViewModel() {
    //------------------------  Variables - Clientes ---------------------------//
    private val _clientes = MutableLiveData<List<Cliente>>()

    // Esta lista sirve para mostrar y dar seguimiento a los datos
    val clientes: LiveData<List<Cliente>> = _clientes
    //Este es el cliente seleccionado del cual se tienen que mostrar los proyectos
    private  var  clienteSeleccionado:Cliente? = null
    //------------------------------------------------------------//

    //------------------------- Variables - Proyectos ------------------------//
    private val _proyectos = MutableLiveData<List<Proyecto>>();
    val proyectos:LiveData<List<Proyecto>> = _proyectos
    private  var proyectoSeleccionado:Proyecto? = null
    //------------------------------------------------------------//

    // ----------------------- Funciones - Clientes -------------------------//
    fun agregarCliente(cli:Cliente):Boolean{
        var result:Boolean = false
        if(cli.nombre.isEmpty()){
            return result
        }
        viewModelScope.launch{
           var idAux:Long = repository.agregarCliente(cli);
            if(idAux >0){
                result = true;
            }else{
                result = false;
            }
        }
        return result;
    }
    fun obtenerTodosLosClientes(){
        viewModelScope.launch{
            _clientes.value = repository.obtenerClientes();
        }
    }
    fun getClientes():List<Cliente>?{
        return clientes.value
    }
    public fun setClienteSeleccionado(c:Cliente){
        this.clienteSeleccionado = c;
    }
    public fun getClienteSeleccionado():Cliente?{return clienteSeleccionado}
    // ----------------------------------------------------------------------//

    // -------------------------- Funciones - Proyectos ---------------------//
    fun obtenerLosProyectosDeUnCliente(idCliente:Long){
        viewModelScope.launch{
            _proyectos.value = repository.listarProyectos(idCliente);
        }
    }
    fun agregarUnProyecto(p: Proyecto):Long{
        var auxIdP:Long=0L
        clienteSeleccionado?.id?.let {
            if(it <=0){
                auxIdP=-1;
            }
        }
        viewModelScope.launch {
            auxIdP=repository.agregarProyectos(p);
        }
        return auxIdP;
    }
    fun getProyectos():List<Proyecto>?{
        return proyectos.value;
    }
    fun setProyectoSeleccionado(p:Proyecto){
        proyectoSeleccionado = p;
    }
    fun getProyectoSeleccionado():Proyecto?{return proyectoSeleccionado}
    // -----------------------------------------------------------------------//
}

