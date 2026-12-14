package com.example.proyecto_german.Repository

import com.example.proyecto_german.Data.Dao.ClienteProyectoDAO
import com.example.proyecto_german.Model.Cliente
import com.example.proyecto_german.Model.Proyecto

class ClienteProyectoRepository(private val clienteProyectoDao: ClienteProyectoDAO) {
    //---------------------- Clientes -----------------------------------------------//
    suspend fun agregarCliente(cliente: Cliente):Long{
        return clienteProyectoDao.agregarCliente(cliente)
    }
    suspend fun obtenerClientes():List<Cliente>{
        return clienteProyectoDao.listarClientes();
    }
    //-------------------------------------------------------------------------------//
    //------------------- Proyectos -------------------------------------------------//
    suspend fun listarProyectos(id:Long):List<Proyecto>{
        return clienteProyectoDao.listarProyectos(id);
    }
    suspend fun agregarProyectos(p:Proyecto):Long{
        return clienteProyectoDao.agregarProyecto(p);
    }
    suspend fun eliminarProyecto(proyecto:Proyecto):Boolean{
        return clienteProyectoDao.eliminarProyecto(proyecto) >0
    }
    //-------------------------------------------------------------------------------//
}