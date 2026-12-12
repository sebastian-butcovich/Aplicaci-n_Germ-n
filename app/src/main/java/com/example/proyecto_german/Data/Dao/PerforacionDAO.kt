package com.example.proyecto_german.Data.Dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.proyecto_german.Model.Perforacion.GolpesStp
import com.example.proyecto_german.Model.Perforacion.Perforacion
import com.example.proyecto_german.Model.Perforacion.Profundidad
import com.example.proyecto_german.Model.Temporales.ProfundidadConGolpes

@Dao
interface PerforacionDAO {

    // --- Consultas ---

    @Query("SELECT * FROM perforaciones WHERE idProyecto = :idP")
    suspend fun getAllPerforaciones(idP: Long): List<Perforacion>

    @Query("SELECT * FROM profundidades WHERE perforacionId = :idPerforacion")
    suspend fun obtenerProfundidadesDeUnaPerforacion(idPerforacion: Long): List<Profundidad>

    @Query("SELECT * FROM golpesStp WHERE profundidadId = :idProfundidad")
    suspend fun obtenerGolpesDeUnaProfundidad(idProfundidad: Long): List<GolpesStp>

    // --- Inserciones ---

    @Insert
    suspend fun agregarPerforacion(perforacion: Perforacion): Long

    @Insert
    suspend fun agregarProfundidad(profundidades: Profundidad): Long

    @Insert
    suspend fun agregarGolpes(golpesStp: List<GolpesStp>)

    @Transaction
    suspend fun insertarPerforacionCompleta(
        perforacion: Perforacion,
        profundidadConGolpes: List<ProfundidadConGolpes>
    ) {
        val perforacionId = agregarPerforacion(perforacion)
        for (item in profundidadConGolpes) {
            val profundidadId = agregarProfundidad(
                item.profundidad.copy(perforacionId = perforacionId)
            )
            val golpesReales = item.golpes.map {
                it.copy(id = 0, profundidadId = profundidadId)
            }
            agregarGolpes(golpesReales)
        }
    }

    // --- Actualizaciones ---

    @Update
    suspend fun actualizarGolpe(golpe: GolpesStp)

    @Update
    suspend fun actualizarProfundidad(profundidad: Profundidad)

    @Update
    suspend fun actualizarPerforacion(perforacion: Perforacion)

    @Transaction
    suspend fun actualizarPerforaciónCompleta(
        perforacion: Perforacion,
        profundidadesConGolpes: List<ProfundidadConGolpes>
    ) {
        actualizarPerforacion(perforacion)
        for (profundidadConGolpes in profundidadesConGolpes) {
            if (profundidadConGolpes.profundidad.id != 0L) {
                actualizarProfundidad(profundidadConGolpes.profundidad)
            } else {
                val profundidad = profundidadConGolpes.profundidad.copy(
                    perforacionId = perforacion.id
                )
                val idProfundidad = agregarProfundidad(profundidad)
                val golpesReales = profundidadConGolpes.golpes.map {
                    it.copy(id = 0, profundidadId = idProfundidad)
                }
                agregarGolpes(golpesReales)
            }
        }
    }

    // --- Eliminaciones ---

    @Query("DELETE FROM golpesStp WHERE id = :id")
    suspend fun eliminarGolpe(id: Long)

    @Query("DELETE FROM Profundidades WHERE id = :id")
    suspend fun eliminarProfundidad(id: Long)

    @Query("DELETE FROM perforaciones WHERE id = :id")
    suspend fun eliminarPerforacion(id: Long)
}
