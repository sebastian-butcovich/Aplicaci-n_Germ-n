package com.example.proyecto_german.ViewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_german.Model.Perforacion.GolpesStp
import com.example.proyecto_german.Model.Perforacion.Perforacion
import com.example.proyecto_german.Model.Perforacion.Profundidad
import com.example.proyecto_german.Model.Temporales.ProfundidadConGolpes
import com.example.proyecto_german.Repository.PerforacionRepository
import kotlinx.coroutines.launch

class PerforacionViewModel(
    private val repository: PerforacionRepository
) : ViewModel() {

    enum class ModoProfundidad {
        CREAR,
        EDITAR,
        VER
    }

    // --- Estado de Perforación ---

    private val _perforacion = MutableLiveData<Perforacion?>()
    var perforacionEdit: Perforacion? = null

    private val _perforaciones = MutableLiveData<List<Perforacion>>()
    val perforaciones: LiveData<List<Perforacion>> = _perforaciones

    private var idProyecto: Long = -1L

    // --- Estado de Profundidades y Golpes STP ---

    private val _profundidadGolpes = MutableLiveData<List<ProfundidadConGolpes>>(emptyList())
    val profundidadesConGolpes: LiveData<List<ProfundidadConGolpes>> get() = _profundidadGolpes

    var profundidadActual: Profundidad? = null

    val golpesActuales = mutableListOf<GolpesStp>()
    private val _golpesLiveData = MutableLiveData<List<GolpesStp>>(emptyList())
    val golpesLiveData: LiveData<List<GolpesStp>> get() = _golpesLiveData

    private val _golpeActual = MutableLiveData<GolpesStp?>()
    val golpeActualLiveData: LiveData<GolpesStp?> = _golpeActual

    var modoProfundidadActual = ModoProfundidad.CREAR
    var modoProfundidadAnterior = ModoProfundidad.CREAR

    // --- Operaciones de Proyecto / Perforación ---

    fun setIdProyectoActual(idProyectoA: Long) {
        idProyecto = idProyectoA
    }

    fun getIdProyectoActual(): Long = idProyecto

    fun obtenerPerforaciones(idProyecto: Long) {
        viewModelScope.launch {
            _perforaciones.value = repository.obtenerPerforaciones(idProyecto)
        }
    }

    fun establecerPerforacionActual(perforacion: Perforacion) {
        _perforacion.value = perforacion
    }

    fun agregarPerforacion() {
        var perforacion = _perforacion.value ?: return
        val profundidades = profundidadesConGolpes.value.orEmpty()
        perforacion = calcularProfundidadCompleta(perforacion, profundidades)
        viewModelScope.launch {
            if (perforacion.id == 0L) {
                repository.guardarPerforacionConProfundiades(perforacion, profundidades)
            } else {
                repository.acutliarPerforacionConProfundidad(perforacion, profundidades)
            }
            setIdProyectoActual(perforacion.idProyecto);
            _perforacion.postValue(null)
            _profundidadGolpes.postValue(emptyList())
            _golpesLiveData.postValue(emptyList())
        }
    }

    fun actualizarPerforacion(perforacion: Perforacion) {
        viewModelScope.launch {
            repository.actualizarPerforacion(perforacion)
        }
    }

    fun eliminarPerforacion(perforacion: Perforacion) {
        viewModelScope.launch {
            repository.eliminarPerforacion(perforacion.id)
            obtenerPerforaciones(perforacion.idProyecto)
        }
    }

    fun abrirPerforacionParaVisualizar(perforacion: Perforacion) {
        viewModelScope.launch {
            _perforacion.value = perforacion
            _profundidadGolpes.value = obtenerProfundidadesYGolpesDeUnaPerforacion(perforacion.id)
        }
    }

    // --- Operaciones de Profundidades ---

    suspend fun obtenerProfundidadesYGolpesDeUnaPerforacion(
        idPerforacion: Long
    ): List<ProfundidadConGolpes> {
        val profundidades = repository.obtenerProfundiadesDeUnaPerforacion(idPerforacion)
        return profundidades.map { profundidad ->
            val listaGolpes = obtenerGolpesDeUnaProfundidad(profundidad.id)
            ProfundidadConGolpes(profundidad, listaGolpes)
        }
    }

    fun confirmarProfundidadConGolpes() {
        val profundidad = profundidadActual ?: return
        if (modoProfundidadActual == ModoProfundidad.CREAR) {
            agregarProfundidadConGolpes(profundidad, golpesActuales.toList())
        }
        profundidadActual = null
        golpesActuales.clear()
        _golpesLiveData.value = emptyList()
    }

    fun actualizarProfundidadEnBaseDatos(profundidad: Profundidad, golpes: List<GolpesStp>) {
        viewModelScope.launch {
            val golpesAgregar = golpes.filter { it.id == 0L }
            repository.agregarGolpe(golpesAgregar)
            if (golpes.isNotEmpty()) {
                val (profundidadInicial, profundidadFinal) = determinarRangoProfundidadGolpes(golpes)
                repository.actualizarProfundidad(
                    profundidad.copy(
                        profundidadInicial = profundidadInicial,
                        profundidadFinal = profundidadFinal
                    )
                )
            }
            profundidadActual = profundidad
            val perforacion = _perforacion.value ?: return@launch
            val nuevaLista = obtenerProfundidadesYGolpesDeUnaPerforacion(perforacion.id)
            _profundidadGolpes.value = nuevaLista
            val nuevaPerforacion = calcularProfundidadCompleta(perforacion, nuevaLista)
            actualizarPerforacion(nuevaPerforacion)
            profundidadActual = null
        }
    }

    fun actualizarProfundidadEnMemoria(profundidad: Profundidad) {
        val listaActual = _profundidadGolpes.value ?: return
        val listaActualizada = listaActual.map { item ->
            if (item.profundidad.id == profundidad.id) {
                item.copy(profundidad = profundidad, golpes = golpesActuales.toList())
            } else {
                item
            }
        }
        profundidadActual = profundidad
        _profundidadGolpes.value = listaActualizada
    }

    fun eliminarProfundidad(profundidad: Profundidad) {
        viewModelScope.launch {
            if (profundidad.id != 0L) {
                repository.eliminarProfundidad(profundidad.id)
                val perforacion = _perforacion.value ?: return@launch
                _profundidadGolpes.value = obtenerProfundidadesYGolpesDeUnaPerforacion(perforacion.id)
            } else {
                eliminarProfundidadDeLista(profundidad)
            }
        }
    }

    fun limpiarAgregarProfundidad() {
        modoProfundidadActual = ModoProfundidad.CREAR
        profundidadActual = null
        golpesActuales.clear()
        _golpesLiveData.value = emptyList()
    }

    fun limpiarProfundidades() {
        _profundidadGolpes.value = emptyList()
    }

    // --- Operaciones de Golpes STP ---

    suspend fun obtenerGolpesDeUnaProfundidad(idProfundidad: Long): List<GolpesStp> =
        repository.obtenerGolpesDeUnaProfundidad(idProfundidad)

    fun abrirGolpesParaVisualizar(profundidad: Profundidad) {
        profundidadActual = profundidad
        if (profundidad.id == 0L) {
            val lista = _profundidadGolpes.value
                ?.firstOrNull { it.profundidad == profundidad }
                ?.golpes
                .orEmpty()
            golpesActuales.clear()
            golpesActuales.addAll(lista)
            _golpesLiveData.value = lista.toList()
        } else {
            viewModelScope.launch {
                val golpes = obtenerGolpesDeUnaProfundidad(profundidad.id)
                golpesActuales.clear()
                golpesActuales.addAll(golpes)
                _golpesLiveData.postValue(golpes)
            }
        }
    }

    fun seleccionarGolpe(golpe: GolpesStp?) {
        _golpeActual.value = golpe
    }

    fun agregarGolpe(golpe: GolpesStp) {
        golpesActuales.add(golpe)
        _golpesLiveData.value = golpesActuales.toList()
    }

    fun actualizarGolpe(golpeEditado: GolpesStp) {
        viewModelScope.launch {
            if (golpeEditado.id != 0L) {
                repository.actualizarGolpe(golpeEditado)
            }

            val index = golpesActuales.indexOfFirst { it.id == golpeEditado.id }
            if (index != -1) {
                golpesActuales[index] = golpeEditado
                _golpesLiveData.value = golpesActuales.toList()
            }

            val lista = _profundidadGolpes.value?.toMutableList() ?: return@launch
            lista.forEachIndexed { i, profundidadConGolpes ->
                val golpes = profundidadConGolpes.golpes.toMutableList()
                val indexGolpes = golpes.indexOfFirst { it.id == golpeEditado.id }
                if (indexGolpes != -1) {
                    golpes[indexGolpes] = golpeEditado
                    lista[i] = profundidadConGolpes.copy(golpes = golpes)
                }
            }
            _profundidadGolpes.value = lista
        }
        _golpeActual.value = null
    }

    fun eliminarGolpe(golpe: GolpesStp) {
        viewModelScope.launch {
            val profundidad = profundidadActual
            if (golpe.id != 0L) {
                repository.eliminarGolpe(golpe.id)
            }
            golpesActuales.remove(golpe)
            val lista = _profundidadGolpes.value?.toMutableList() ?: return@launch
            val index = lista.indexOfFirst { it.profundidad == profundidad }
            if (index != -1) {
                val profundidadConGolpes = lista[index]
                val nuevosGolpes = profundidadConGolpes.golpes.filter { it != golpe }
                lista[index] = profundidadConGolpes.copy(golpes = nuevosGolpes)
                _profundidadGolpes.value = lista
            }
            _golpesLiveData.value = golpesActuales.toList()
        }
    }

    // --- Helpers privados ---

    private fun agregarProfundidadConGolpes(
        profundidad: Profundidad,
        golpes: List<GolpesStp>
    ) {
        _profundidadGolpes.value =
            profundidadesConGolpes.value.orEmpty() + ProfundidadConGolpes(profundidad, golpes)
    }

    private fun eliminarProfundidadDeLista(profundidad: Profundidad) {
        val listaActual = _profundidadGolpes.value?.toMutableList() ?: return
        listaActual.removeAll { it.profundidad == profundidad }
        _profundidadGolpes.value = listaActual
    }

    private fun calcularProfundidadCompleta(
        perforacion: Perforacion,
        listProfundidadConGolpes: List<ProfundidadConGolpes>
    ): Perforacion {
        var profundidadMaxima = -1.0
        for (pcg in listProfundidadConGolpes) {
            val profFinal = pcg.profundidad.profundidadFinal
            if (profFinal != null && profFinal > profundidadMaxima) {
                profundidadMaxima = profFinal
            }
            for (golpe in pcg.golpes) {
                if (golpe.profundidad_final > profundidadMaxima) {
                    profundidadMaxima = golpe.profundidad_final
                }
            }
        }
        return perforacion.copy(profundidadMetros = profundidadMaxima)
    }

    private fun determinarRangoProfundidadGolpes(golpes: List<GolpesStp>): Pair<Double, Double> {
        var profundidadInicial = Double.MAX_VALUE
        var profundidadFinal = Double.MIN_VALUE
        for (golpe in golpes) {
            if (golpe.profundidad_inicial < profundidadInicial) {
                profundidadInicial = golpe.profundidad_inicial
            }
            if (golpe.profundidad_final > profundidadFinal) {
                profundidadFinal = golpe.profundidad_final
            }
        }
        return Pair(profundidadInicial, profundidadFinal)
    }
}
