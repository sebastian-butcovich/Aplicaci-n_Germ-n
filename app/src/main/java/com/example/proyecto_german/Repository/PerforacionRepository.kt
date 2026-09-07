package com.example.proyecto_german.Repository

import com.example.proyecto_german.Data.Dao.PerforacionDAO
import com.example.proyecto_german.Model.Perforacion.GolpesStp
import com.example.proyecto_german.Model.Perforacion.Perforacion
import com.example.proyecto_german.Model.Perforacion.Profundidad
import com.example.proyecto_german.Model.Temporales.ProfundidadConGolpes

class PerforacionRepository(private val dao: PerforacionDAO) {
    suspend fun guardarPerforacion(perforacion: Perforacion){
        val perforacionId = dao.agregarPerforacion(perforacion)
    }
    suspend fun guardarPerforacionConProfundiades(
        perforacion: Perforacion,
        profundiadConGolpes:List<ProfundidadConGolpes>
    ){
        dao.insertarPerforacionCompleta(perforacion,profundiadConGolpes)
    }
    suspend fun  obtenerPerforaciones():List<Perforacion>{
        return dao.getAllPerforaciones()
    }
    suspend fun obtenerProfundiadesDeUnaPerforacion(idPerforacion:Long):List<Profundidad>{
        return dao.obtenerProfundidadesDeUnaPerforacion(idPerforacion)
    }
    suspend fun obtenerGolpesDeUnaProfundidad(idProfundidad:Long):List<GolpesStp>{
        return dao.obtenerGolpesDeUnaProfundidad(idProfundidad)
    }
    suspend fun eliminarGolpe(id: Long){
        return dao.eliminarGolpe(id)
    }
    suspend fun eliminarProfundidad(id:Long){
        return dao.eliminarProfundidad(id)
    }
    suspend fun eliminarPerforacion(id:Long){
        return dao.eliminarPerforacion(id)
    }
    suspend fun actualizarGolpe(golpe: GolpesStp){
        return dao.actualizarGolpe(golpe)
    }
    suspend fun actualizarProfundidad(profundidad: Profundidad){
        return dao.actualizarProfundidad(profundidad)
    }
    suspend fun actualizarPerforacion(perforacion: Perforacion){
        return dao.actualizarPerforacion(perforacion)
    }
    suspend fun acutliarPerforacionConProfundidad(perforacion: Perforacion, profundidadesConGolpes:List<ProfundidadConGolpes>){
        return dao.actualizarPerforaciónCompleta(perforacion,profundidadesConGolpes)
    }
    //Esta función sirve para cuando actulizo una profundidad y al hacer agrego un golpe nuevo
    suspend fun agregarGolpe(golpes: List<GolpesStp>){
        return dao.agregarGolpes(golpes)
    }
}