package com.example.proyecto_german.Data.Application

import android.app.Application
import androidx.room.Room
import com.example.proyecto_german.Data.Database.PerforacionesDatabase

class PerforacionesApplication: Application() {
    companion object {
        val database: PerforacionesDatabase by lazy{
            PerforacionesDatabase.getDatabase(instance.applicationContext)
        }
        private lateinit var instance: PerforacionesApplication
    }

    override fun onCreate() {
        super.onCreate()
        instance = this;
    }
}