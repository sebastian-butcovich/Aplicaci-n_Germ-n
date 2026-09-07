package com.example.proyecto_german.Model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "cliente",
    foreignKeys = [
        ForeignKey(
            entity = Proyecto::class,
            parentColumns = ["id"],
            childColumns = ["id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Cliente(
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val nombre: String,
    val email: String?,
    val telefono: String?,
    val direccion: Direccion?,
)
