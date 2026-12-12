package com.example.proyecto_german.Repository

import com.example.proyecto_german.Data.Dao.PerforacionDAO
import com.example.proyecto_german.Model.Perforacion.GolpesStp
import com.example.proyecto_german.Model.Perforacion.Perforacion
import com.example.proyecto_german.Model.Perforacion.Profundidad
import com.example.proyecto_german.Model.Temporales.ProfundidadConGolpes

class PerforacionRepository(private val dao: PerforacionDAO) {

    // --- Consultas ---

    suspend fun obtenerPerforaciones(idProyecto: Long): List<Perforacion> =
        dao.getAllPerforaciones(idProyecto)

    suspend fun obtenerProfundiadesDeUnaPerforacion(idPerforacion: Long): List<Profundidad> =
        dao.obtenerProfundidadesDeUnaPerforacion(idPerforacion)

    suspend fun obtenerGolpesDeUnaProfundidad(idProfundidad: Long): List<GolpesStp> =
        dao.obtenerGolpesDeUnaProfundidad(idProfundidad)

    // --- Inserciones y actualizaciones ---

    suspend fun guardarPerforacionConProfundiades(
        perforacion: Perforacion,
        profundiadConGolpes: List<ProfundidadConGolpes>
    ) {
        dao.insertarPerforacionCompleta(perforacion, profundiadConGolpes)
    }

    suspend fun acutliarPerforacionConProfundidad(
        perforacion: Perforacion,
        profundidadesConGolpes: List<ProfundidadConGolpes>
    ) {
        dao.actualizarPerforaciónCompleta(perforacion, profundidadesConGolpes)
    }

    suspend fun agregarGolpe(golpes: List<GolpesStp>) =
        dao.agregarGolpes(golpes)

    suspend fun actualizarGolpe(golpe: GolpesStp) =
        dao.actualizarGolpe(golpe)

    suspend fun actualizarProfundidad(profundidad: Profundidad) =
        dao.actualizarProfundidad(profundidad)

    suspend fun actualizarPerforacion(perforacion: Perforacion) =
        dao.actualizarPerforacion(perforacion)

    // --- Eliminaciones ---

    suspend fun eliminarGolpe(id: Long) =
        dao.eliminarGolpe(id)

    suspend fun eliminarProfundidad(id: Long) =
        dao.eliminarProfundidad(id)

    suspend fun eliminarPerforacion(id: Long) =
        dao.eliminarPerforacion(id)
}
