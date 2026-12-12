package com.example.proyecto_german.Model.Relaciones

import androidx.room.Embedded
import androidx.room.Relation
import com.example.proyecto_german.Model.Cliente
import com.example.proyecto_german.Model.Proyecto

data class ClienteConProyectosYPerforaciones(
    @Embedded val cliente: Cliente,
    @Relation(
        entity= Proyecto::class,
        parentColumn="id",
        entityColumn="clienteId"
    )
    val proyectos:List<ProyectoConPerforaciones>
)
