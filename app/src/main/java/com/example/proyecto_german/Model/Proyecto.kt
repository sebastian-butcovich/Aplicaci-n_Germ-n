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
            childColumns = ["id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Proyecto(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val nombre: String,
)
data class ClienteConProyecto(
    @Embedded
    val cliente: Cliente,
    @Relation(
        parentColumn = "id",
        entityColumn = "id"
    )
    val proyecto: List<Proyecto>
)
