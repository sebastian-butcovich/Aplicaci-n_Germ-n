package com.example.proyecto_german.Model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "proyecto",
    foreignKeys = [
        ForeignKey(
            entity = Cliente::class,
            parentColumns = ["id"],
            childColumns = ["clienteId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Proyecto(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val nombre: String,
    val clienteId:Long
)
data class ClienteConProyecto(
    @Embedded
    val cliente: Cliente,
    @Relation(
        parentColumn = "id",
        entityColumn = "clienteId"
    )
    val proyecto: List<Proyecto>
)
