package com.example.proyecto_german.ViewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.proyecto_german.Repository.ClienteProyectoRepository
import com.example.proyecto_german.Model.Cliente
import com.example.proyecto_german.Model.Proyecto
import androidx.lifecycle.viewModelScope
import com.example.proyecto_german.Model.Perforacion.Perforacion
import kotlinx.coroutines.launch

class ClienteProyectoViewModel(
    private val repository:ClienteProyectoRepository): ViewModel() {
    private val _clientes = MutableLiveData<List<Cliente>>()

    // Esta lista sirve para mostrar y dar seguimiento a los datos
    val clientes: LiveData<List<Cliente>> = _clientes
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
}

