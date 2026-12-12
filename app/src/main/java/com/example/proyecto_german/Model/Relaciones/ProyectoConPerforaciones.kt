package com.example.proyecto_german.Model.Relaciones

import androidx.room.Embedded
import androidx.room.Relation
import com.example.proyecto_german.Model.Perforacion.Perforacion
import com.example.proyecto_german.Model.Proyecto

data class ProyectoConPerforaciones(
    @Embedded val proyecto: Proyecto,
    @Relation(
        parentColumn = "id",
        entityColumn = "idProyecto"
    )
    val perforaciones:List<Perforacion>
)
