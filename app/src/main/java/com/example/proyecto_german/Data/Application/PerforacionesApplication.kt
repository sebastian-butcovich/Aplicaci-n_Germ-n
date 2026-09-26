package com.example.proyecto_german.Data.Application

import android.app.Application
import androidx.room.Room
import com.example.proyecto_german.Data.Database.PerforacionesDatabase

class PerforacionesApplication: Application() {
    companion object {
        lateinit var database: PerforacionesDatabase
            private set
    }

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            applicationContext,
            PerforacionesDatabase::class.java,
            "PerforacionesDatabase"
        )
            .fallbackToDestructiveMigration(false)
            .build()
    }
}