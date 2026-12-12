package com.example.proyecto_german.Data.Database

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.proyecto_german.Data.Dao.ClienteProyectoDAO
import com.example.proyecto_german.Data.Dao.PerforacionDAO
import com.example.proyecto_german.Data.DataConverters
import com.example.proyecto_german.Model.Perforacion.GolpesStp
import com.example.proyecto_german.Model.Perforacion.Perforacion
import com.example.proyecto_german.Model.Perforacion.Profundidad
import com.example.proyecto_german.Model.Cliente
import com.example.proyecto_german.Model.Proyecto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.launch

@Database(
    entities = [Perforacion::class, Profundidad::class, GolpesStp::class
               ,Cliente::class, Proyecto::class]
    , version = 20,
    exportSchema = false
)
@TypeConverters(DataConverters::class)
abstract  class PerforacionesDatabase: RoomDatabase() {
    abstract fun perforacionDao(): PerforacionDAO
    abstract fun clienteDao(): ClienteProyectoDAO

    companion object {
        @Volatile
        private var INSTANCE: PerforacionesDatabase? = null

        private val databaseScope = CoroutineScope(Dispatchers.IO)

        fun getDatabase(context: Context):PerforacionesDatabase{
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PerforacionesDatabase::class.java,
                    "proyecto_german_db"
                )
                    .addCallback(PrepopulateCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
        private class PrepopulateCallback:RoomDatabase.Callback(){
            override fun  onCreate(db: SupportSQLiteDatabase){
                super.onCreate(db)
                databaseScope.launch{
                    try{
                    INSTANCE?.let {database ->
                        db.execSQL("INSERT OR IGNORE INTO cliente (id,nombre,empresa,email,telefono)" +
                                "VALUES(1,'Sin Cliente', 'Ninguna', '-','-')")
                        db.execSQL(
                            "INSERT OR IGNORE INTO proyecto (id, nombre, clienteId) " +
                                    "VALUES (1, 'Proyecto General', 1)"
                        )
                    }
                    }catch(e:Exception){
                        e.printStackTrace()
                    }
                }
            }
        }
    }

}