package com.example.proyecto_german.ViewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_german.Model.Cliente
import com.example.proyecto_german.Model.Proyecto
import com.example.proyecto_german.Repository.ClienteProyectoRepository
import kotlinx.coroutines.launch

class ClienteProyectoViewModel(
    private val repository: ClienteProyectoRepository
) : ViewModel() {

    // --- Clientes ---

    private val _clientes = MutableLiveData<List<Cliente>>()
    val clientes: LiveData<List<Cliente>> = _clientes
    private var clienteSeleccionado: Cliente? = null

    fun agregarCliente(cli: Cliente): Boolean {
        if (cli.nombre.isEmpty()) return false
        var result = false
        viewModelScope.launch {
            val idAux = repository.agregarCliente(cli)
            result = idAux > 0
        }
        return result
    }

    fun obtenerTodosLosClientes() {
        viewModelScope.launch {
            _clientes.value = repository.obtenerClientes()
        }
    }

    fun getClientes(): List<Cliente>? = clientes.value

    fun setClienteSeleccionado(c: Cliente) {
        clienteSeleccionado = c
    }

    fun getClienteSeleccionado(): Cliente? = clienteSeleccionado

    // --- Proyectos ---

    private val _proyectos = MutableLiveData<List<Proyecto>>()
    val proyectos: LiveData<List<Proyecto>> = _proyectos
    private var proyectoSeleccionado: Proyecto? = null

    fun obtenerLosProyectosDeUnCliente(idCliente: Long) {
        viewModelScope.launch {
            _proyectos.value = repository.listarProyectos(idCliente)
        }
    }

    fun agregarUnProyecto(p: Proyecto): Long {
        var auxIdP = 0L
        clienteSeleccionado?.id?.let {
            if (it <= 0) auxIdP = -1
        }
        viewModelScope.launch {
            auxIdP = repository.agregarProyectos(p)
        }
        return auxIdP
    }

    fun getProyectos(): List<Proyecto>? = proyectos.value

    fun setProyectoSeleccionado(p: Proyecto) {
        proyectoSeleccionado = p
    }

    fun getProyectoSeleccionado(): Proyecto? = proyectoSeleccionado
    fun eliminarProyecto(proyecto:Proyecto):Boolean{
        var resultado:Boolean=false;
        viewModelScope.launch{
             resultado = repository.eliminarProyecto(proyecto)
        }
        return resultado;
    }
}
