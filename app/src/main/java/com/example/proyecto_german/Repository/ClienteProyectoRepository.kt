package com.example.proyecto_german.Repository

import com.example.proyecto_german.Data.Dao.ClienteDAO
import com.example.proyecto_german.Model.Cliente

class ClienteProyectoRepository(private val clienteDao: ClienteDAO) {
    suspend fun agregarCliente(cliente: Cliente):Long{
        return clienteDao.agregarCliente(cliente)
    }
    suspend fun obtenerClientes():List<Cliente>{
        return clienteDao.listarClientes();
    }
}