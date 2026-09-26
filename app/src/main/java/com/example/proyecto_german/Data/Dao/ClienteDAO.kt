package com.example.proyecto_german.Data.Dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.proyecto_german.Model.Cliente
@Dao
interface ClienteDAO {
    @Insert
    suspend fun agregarCliente(cliente:Cliente):Long
    @Query("SELECT * FROM Cliente")
    suspend fun listarClientes():List<Cliente>;
}