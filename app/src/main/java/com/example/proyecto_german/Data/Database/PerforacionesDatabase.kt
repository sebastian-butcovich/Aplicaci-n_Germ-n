package com.example.proyecto_german.Data.Database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.proyecto_german.Data.Dao.ClienteDAO
import com.example.proyecto_german.Data.Dao.PerforacionDAO
import com.example.proyecto_german.Data.DataConverters
import com.example.proyecto_german.Model.Perforacion.GolpesStp
import com.example.proyecto_german.Model.Perforacion.Perforacion
import com.example.proyecto_german.Model.Perforacion.Profundidad
import com.example.proyecto_german.Model.Cliente
import com.example.proyecto_german.Model.Proyecto

@Database(
    entities = [Perforacion::class, Profundidad::class, GolpesStp::class
               ,Cliente::class, Proyecto::class]
    , version = 10,
    exportSchema = false
)
@TypeConverters(DataConverters::class)
abstract  class PerforacionesDatabase: RoomDatabase() {
    abstract fun perforacionDao(): PerforacionDAO
    abstract fun ClienteDAO(): ClienteDAO

}