package com.example.proyecto_german.Data.Dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.proyecto_german.Model.Cliente
import com.example.proyecto_german.Model.Proyecto

@Dao
interface ClienteProyectoDAO {
    //-------------------------- Clientes -------------------------------//
    @Insert
    suspend fun agregarCliente(cliente:Cliente):Long
    @Query("SELECT * FROM Cliente")
    suspend fun listarClientes():List<Cliente>;
    //--------------------------------------------------------------------//
    // ------------------------------ Proyectos --------------------------//
    @Query("SELECT * FROM Proyecto WHERE clienteId=:id")
    suspend fun listarProyectos(id:Long):List<Proyecto>
    @Insert
    suspend fun agregarProyecto(p:Proyecto):Long
    @Delete
    suspend fun eliminarProyecto(proyecto:Proyecto):Int
    //--------------------------------------------------------------------//
}