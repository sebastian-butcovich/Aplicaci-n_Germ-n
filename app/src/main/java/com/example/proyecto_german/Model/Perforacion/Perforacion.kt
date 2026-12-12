package com.example.proyecto_german.Model.Perforacion

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date
import com.example.proyecto_german.Model.Proyecto

@Entity(tableName ="perforaciones",
    foreignKeys=[
        ForeignKey(
            entity = Proyecto::class,
            parentColumns = ["id"],
            childColumns = ["idProyecto"],
            onDelete = ForeignKey.CASCADE

        )
    ],
    indices = [Index(value = ["idProyecto"])]
)
data class Perforacion(
    @PrimaryKey(autoGenerate = true)
    val id: Long=0,
    val codigo:String,
    val fechaRevision: Date,
    val revision:String,
    val cliente:String,
    val atencion:String,
    val proyecto:String,
    val localizacion:String,
    val fecha: Date,
    val numeroPerforacion: Double,
    val profundidadMetros: Double,
    val coordenadaE:Double,
    val coordenadaN: Double,
    val nivelFreatico: Boolean,
    val lecturaInicial: Double,
    val lecturaFinal: Double,
    val estadoDelTiempo:String,
    val idProyecto:Long
)