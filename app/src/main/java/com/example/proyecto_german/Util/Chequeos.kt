package com.example.proyecto_german.Util

import com.example.proyecto_german.Model.Perforacion.GolpesStp
import com.example.proyecto_german.Model.Perforacion.Profundidad
import com.example.proyecto_german.Model.Temporales.ProfundidadConGolpes

fun intervalosSeSuperponen(
    inicioA: Double,
    finA: Double,
    inicioB: Double,
    finB: Double
): Boolean {
    return (inicioA in inicioB..finB) || (finA in inicioB..finB)
}

fun chequearGolpeConsistente(golpes: List<GolpesStp>): Boolean {
    for (gol in golpes) {
        for (golAux in golpes) {
            if (gol.id != golAux.id &&
                intervalosSeSuperponen(
                    golAux.profundidad_inicial,
                    golAux.profundidad_final,
                    gol.profundidad_inicial,
                    gol.profundidad_final
                )
            ) {
                return false
            }
        }
    }
    return true
}

fun chequearConsistenciaProfundidad(listaProfundidad: List<Profundidad>): Boolean {
    for (profundidad in listaProfundidad) {
        val inicio = profundidad.profundidadInicial ?: continue
        val fin = profundidad.profundidadFinal ?: continue
        for (profundidadAux in listaProfundidad) {
            val inicioAux = profundidadAux.profundidadInicial ?: continue
            val finAux = profundidadAux.profundidadFinal ?: continue
            if (profundidadAux.id != profundidad.id &&
                intervalosSeSuperponen(inicioAux, finAux, inicio, fin)
            ) {
                return false
            }
        }
    }
    return true
}

fun chequeoDatosEnGeneral(profundidadConGolpes: List<ProfundidadConGolpes>): Boolean {
    val listaProfundidad = profundidadConGolpes.map { it.profundidad }
    if (!chequearConsistenciaProfundidad(listaProfundidad)) {
        return false
    }
    return profundidadConGolpes.all { chequearGolpeConsistente(it.golpes) }
}
