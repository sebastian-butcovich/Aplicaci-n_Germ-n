package com.example.proyecto_german.Model.Temporales

import com.example.proyecto_german.Model.Perforacion.GolpesStp
import com.example.proyecto_german.Model.Perforacion.Profundidad

data class ProfundidadConGolpes(
    val profundidad: Profundidad,
    val golpes:List<GolpesStp>
)
