package com.example.proyecto_german.Fragments

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.method.TextKeyListener
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.proyecto_german.Data.Application.PerforacionesApplication
import com.example.proyecto_german.Model.Cliente
import com.example.proyecto_german.Model.Perforacion.Perforacion
import com.example.proyecto_german.Model.Proyecto
import com.example.proyecto_german.R
import com.example.proyecto_german.Repository.ClienteProyectoRepository
import com.example.proyecto_german.Repository.PerforacionRepository
import com.example.proyecto_german.Util.aTextoFormato
import com.example.proyecto_german.Util.configurarLimitesMaximoDouble
import com.example.proyecto_german.Util.mostrarDialogoError
import com.example.proyecto_german.ViewModel.ClienteProyectoModelFactory
import com.example.proyecto_german.ViewModel.ClienteProyectoViewModel
import com.example.proyecto_german.ViewModel.PeforacionViewModelFactory
import com.example.proyecto_german.ViewModel.PerforacionViewModel
import com.example.proyecto_german.databinding.FragmentFormularioPerforacionBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val OPCION_CLIENTE_NUEVO = "Agregar un nuevo cliente"
private const val OPCION_PROYECTO_NUEVO = "Agregar un nuevo proyecto"
private const val OPCION_SIN_CLIENTE = "Sin Cliente"
private const val OPCION_SIN_PROYECTO = "Sin Proyecto"

class FormFragment : Fragment() {

    private var _binding: FragmentFormularioPerforacionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PerforacionViewModel by activityViewModels {
        PeforacionViewModelFactory(
            PerforacionRepository(PerforacionesApplication.database.perforacionDao())
        )
    }

    private val clienteProyectoModel: ClienteProyectoViewModel by activityViewModels {
        ClienteProyectoModelFactory(
            ClienteProyectoRepository(PerforacionesApplication.database.clienteDao())
        )
    }

    // --- Ciclo de vida ---

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFormularioPerforacionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarBotonesAccion()
        limpiarFormulario()
        generarCalendario()
        if (viewModel.modoProfundidadActual == PerforacionViewModel.ModoProfundidad.EDITAR) {
            cambiarAEditar()
            inicializarInputs()
        }
        inicializarProyectoSeleccionado()
        clienteProyectoModel.obtenerTodosLosClientes()
        inicializarAutoCompletes()
        inicializarListeners()
        limitarCampos()
        observarProyectos()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        viewModel.modoProfundidadActual = PerforacionViewModel.ModoProfundidad.CREAR
        _binding = null
    }

    // --- Configuración inicial del formulario ---

    private fun inicializarProyectoSeleccionado() {
        clienteProyectoModel.obtenerLosProyectosDeUnCliente(1)
        val proyectoPorDefecto = clienteProyectoModel.getProyectos()?.find { it.id == 1L }
        if (proyectoPorDefecto != null) {
            clienteProyectoModel.setProyectoSeleccionado(proyectoPorDefecto)
        }
    }

    private fun inicializarAutoCompletes() {
        val opcionesFreatico = resources.getStringArray(R.array.valores_freatico)
        val adapterFreatico = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            opcionesFreatico
        )
        binding.spinnerNivelFreatico.setAdapter(adapterFreatico)
        actualizarListaClientes(primeraVez = true)
    }

    private fun actualizarListaClientes(primeraVez: Boolean) {
        val opcionesCliente = mutableListOf(OPCION_CLIENTE_NUEVO)
        val clientes = clienteProyectoModel.getClientes()
        if (clientes == null) {
            mostrarDialogoError(
                "No se encontraron clientes",
                "Se produjo un error encontrando clientes",
                requireContext()
            )
        } else {
            clientes.forEach { opcionesCliente.add(it.nombre) }
        }
        val adapterCliente = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            opcionesCliente
        )
        actualizarListaProyectos(primeraVez)
        bloquearEscritura(true, binding.autoCompleteTextCliente)
        binding.autoCompleteTextCliente.setAdapter(adapterCliente)
    }

    private fun actualizarListaProyectos(primeraVez: Boolean) {
        val opcionesProyecto = mutableListOf(OPCION_PROYECTO_NUEVO)
        if (!primeraVez) {
            val listaProyectos = clienteProyectoModel.getProyectos()
            if (listaProyectos == null) {
                mostrarDialogoError(
                    "No se encontrarong proyectos",
                    "Se produjo un error encontrando proyectos",
                    requireContext()
                )
            } else {
                listaProyectos.forEach { opcionesProyecto.add(it.nombre) }
            }
        }
        val adapterProyecto = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            opcionesProyecto
        )
        binding.autoCompleteTextProyecto.setAdapter(adapterProyecto)
        bloquearEscritura(true, binding.autoCompleteTextProyecto)
    }

    private fun limitarCampos() {
        binding.inputProfundidad.configurarLimitesMaximoDouble(6, 0, 30.0)
        binding.inputNumeroPerforacion.configurarLimitesMaximoDouble(6, 1, 50)
        binding.inputCoordenadaE.configurarLimitesMaximoDouble(6, -180, 180)
        binding.inputCoordenadaN.configurarLimitesMaximoDouble(6, -90, 90)
        binding.inputLecturaInicial.configurarLimitesMaximoDouble(6, 0, 30)
        binding.inputLecturaFinal.configurarLimitesMaximoDouble(6, 0, 30)
    }

    private fun limpiarFormulario() {
        binding.autoCompleteTextCliente.setText("Sin Cliente")
        binding.autoCompleteTextProyecto.setText("Sin Proyecto")
        binding.autoCompleteTextProyecto.isEnabled = false;
        binding.inputAtencion.setText("")
        binding.inputProfundidad.setText("")
        binding.inputEstadoTiempo.setText("")
        binding.inputLecturaInicial.setText("")
        binding.inputLecturaFinal.setText("")
        binding.inputCoordenadaN.setText("")
        binding.inputCoordenadaE.setText("")
        binding.inputNumeroPerforacion.setText("")
        binding.inputLocalizacion.setText("")
        binding.spinnerNivelFreatico.setText("No", false)
    }

    private fun cambiarAEditar() {
        binding.botonContinuar.visibility = View.GONE
        binding.botonEditar.visibility = View.VISIBLE
    }

    private fun generarCalendario() {
        val calendario = Calendar.getInstance()
        val fechaListener = DatePickerDialog.OnDateSetListener { _, anio, mes, dia ->
            calendario.set(Calendar.YEAR, anio)
            calendario.set(Calendar.MONTH, mes)
            calendario.set(Calendar.DAY_OF_MONTH, dia)
            val formatoSimple = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
            binding.inputFecha.setText(formatoSimple.format(calendario.time))
        }
        binding.inputFecha.isFocusable = false
        binding.inputFecha.isClickable = true
        binding.inputFecha.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                fechaListener,
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    // --- Listeners de UI ---

    private fun inicializarListeners() {
        configurarListenersCliente()
        configurarListenersProyecto()
    }

    private fun configurarListenersCliente() {
        binding.autoCompleteTextCliente.setOnItemClickListener { parent, _, position, _ ->
            val clienteSeleccionado = parent.getItemAtPosition(position)
            if (clienteSeleccionado == OPCION_CLIENTE_NUEVO) {
                activarModoCreacion(
                    binding.autoCompleteTextCliente,
                    binding.btnAgregarCliente,
                    binding.btnCerrarAgregarCliente
                )
            } else if (position > 0) {
                val cli = clienteProyectoModel.getClientes()?.find { it.nombre == clienteSeleccionado }
                if (cli != null) {
                    clienteProyectoModel.setClienteSeleccionado(cli)
                    if (cli.id > 0) {
                        clienteProyectoModel.obtenerLosProyectosDeUnCliente(cli.id)
                    }
                    if(clienteSeleccionado == OPCION_SIN_CLIENTE){
                        binding.autoCompleteTextProyecto.isEnabled = false;
                        binding.autoCompleteTextProyecto.setText(OPCION_SIN_PROYECTO);
                    }else{
                        binding.autoCompleteTextProyecto.isEnabled = true;
                    }

                }
            }
        }

        binding.btnCerrarAgregarCliente.setOnClickListener {
            desactivarModoCreacion(
                binding.autoCompleteTextCliente,
                binding.btnAgregarCliente,
                binding.btnCerrarAgregarCliente,
                "Clientes"
            )
            actualizarListaClientes(false)
        }

        binding.btnAgregarCliente.setOnClickListener {
            val nombre = binding.autoCompleteTextCliente.text.toString()
            val resultado = clienteProyectoModel.agregarCliente(Cliente(0, nombre, "", "", ""))
            if (resultado) {
                mostrarDialogoError(
                    "Cliente agregado",
                    "Se agrego satifactoriamente un cliente",
                    requireContext()
                )
            }
            binding.btnAgregarCliente.visibility = View.GONE
            binding.btnCerrarAgregarCliente.visibility = View.GONE
            bloquearEscritura(true, binding.autoCompleteTextCliente)
        }
    }

    private fun configurarListenersProyecto() {
        binding.autoCompleteTextProyecto.setOnItemClickListener { parent, _, position, _ ->
            val proyectoSeleccionado:String = parent.getItemAtPosition(position).toString()
            if (proyectoSeleccionado == OPCION_PROYECTO_NUEVO) {
                binding.autoCompleteTextProyecto.dismissDropDown()
                activarModoCreacion(
                    binding.autoCompleteTextProyecto,
                    binding.btnAgregarProyecto,
                    binding.btnCerrarAgregarProyectos
                )
            }else{
                clienteProyectoModel.getProyectos()
                    ?.find { it.nombre == proyectoSeleccionado }
                    ?.let { proyecto ->
                        viewModel.setIdProyectoActual(proyecto.id)
                        clienteProyectoModel.setProyectoSeleccionado(proyecto)
                    }
            }
        }

        binding.btnAgregarProyecto.setOnClickListener {
            val nombreProyecto = binding.autoCompleteTextProyecto.text.toString()
            val cliente = clienteProyectoModel.getClienteSeleccionado()
            cliente?.id?.let { clienteId ->
                if (clienteId > 0) {
                    clienteProyectoModel.agregarUnProyecto(Proyecto(0, nombreProyecto, cliente.id))
                    binding.btnAgregarProyecto.visibility = View.GONE
                    binding.btnCerrarAgregarProyectos.visibility = View.GONE
                    binding.autoCompleteTextProyecto.setText("Proyecto")
                    clienteProyectoModel.setClienteSeleccionado(Cliente(0, "", "", "", ""))
                    bloquearEscritura(true, binding.autoCompleteTextProyecto)
                } else {
                    mostrarDialogoError(
                        "No selecciono un cliente",
                        "No puede crear un proyecto sin haber seleccionado un cliente",
                        requireContext()
                    )
                }
            }
        }

        binding.btnCerrarAgregarProyectos.setOnClickListener {
            desactivarModoCreacion(
                binding.autoCompleteTextProyecto,
                binding.btnAgregarProyecto,
                binding.btnCerrarAgregarProyectos,
                "Proyectos"
            )
            actualizarListaProyectos(false)
        }
    }

    private fun configurarBotonesAccion() {
        binding.botonContinuar.setOnClickListener {
            val textoCliente = binding.autoCompleteTextCliente.text.toString();
            val textoProyecto = binding.autoCompleteTextProyecto.text.toString()
            if(textoCliente != OPCION_SIN_CLIENTE
                && textoProyecto == OPCION_SIN_PROYECTO
            ) {
                mostrarDialogoError("Error de carga","No se puede ingresar una perforación con cliente y sin proyecto, debe seleccionar un proyecto o crearlo, en caso contrario debe seleccionar sin cliente",this.requireContext())
            }else{
                val perforacion = obtenerDatosDeLosInputs() ?: return@setOnClickListener
                viewModel.establecerPerforacionActual(perforacion)
                viewModel.limpiarProfundidades()
                findNavController().navigate(R.id.action_formFragment_to_formFragmentProfundidades)
            }

        }

        binding.botonEditar.setOnClickListener {
            val perforacion = obtenerDatosDeLosInputs() ?: return@setOnClickListener
            viewModel.establecerPerforacionActual(perforacion)
        }
    }

    // --- Carga y lectura de datos ---

    private fun inicializarInputs() {
        try {
            val perforacion = viewModel.perforacionEdit ?: return
            binding.autoCompleteTextCliente.setText(perforacion.cliente)
            binding.inputAtencion.setText(perforacion.atencion)
            binding.autoCompleteTextProyecto.setText(perforacion.proyecto)
            binding.inputLocalizacion.setText(perforacion.localizacion)
            binding.inputNumeroPerforacion.setText(perforacion.numeroPerforacion.toString())
            binding.inputProfundidad.setText(perforacion.profundidadMetros.toString())
            binding.inputCoordenadaE.setText(perforacion.coordenadaE.toString())
            binding.inputCoordenadaN.setText(perforacion.coordenadaN.toString())
            binding.inputFecha.setText(perforacion.fecha.aTextoFormato())

            val opciones = resources.getStringArray(R.array.valores_freatico)
            val textoFreatico = if (perforacion.nivelFreatico) opciones[1] else opciones[0]
            binding.spinnerNivelFreatico.setText(textoFreatico, false)

            binding.inputLecturaInicial.setText(perforacion.lecturaInicial.toString())
            binding.inputLecturaFinal.setText(perforacion.lecturaFinal.toString())
            binding.inputEstadoTiempo.setText(perforacion.estadoDelTiempo)
        } catch (_: Exception) {
            mostrarDialogoError(
                "Error al cargar la perforación",
                "Error al cargar la perforación",
                requireContext()
            )
        }
    }

    private fun obtenerDatosDeLosInputs(): Perforacion? {
        return try {
            val cliente = binding.autoCompleteTextCliente.text.toString().trim().ifBlank { "PENDIENTE" }
            val atencion = binding.inputAtencion.text.toString().trim().ifBlank { "PENDIENTE" }
            val proyecto = binding.autoCompleteTextProyecto.text.toString().trim().ifBlank { "PENDIENTE" }
            val localizacion = binding.inputLocalizacion.text.toString().trim().ifBlank { "PENDIENTE" }
            val fecha = parsearFechaODefecto(binding.inputFecha.text.toString().trim())
            val numeroPerforacion = binding.inputNumeroPerforacion.text.toString().trim().toDoubleOrNull() ?: 0.0
            val profundidad = binding.inputProfundidad.text.toString().trim().toDoubleOrNull() ?: 0.0
            val coordenadaX = binding.inputCoordenadaE.text.toString().trim().toDoubleOrNull() ?: 0.0
            val coordenadaY = binding.inputCoordenadaN.text.toString().trim().toDoubleOrNull() ?: 0.0
            val nivelFreatico = binding.spinnerNivelFreatico.text.toString() == "Si"
            val lecturaInicial = binding.inputLecturaInicial.text.toString().trim().toDoubleOrNull() ?: 0.0
            val lecturaFinal = binding.inputLecturaFinal.text.toString().trim().toDoubleOrNull() ?: 0.0
            val estadoTiempo = binding.inputEstadoTiempo.text.toString().trim().ifBlank { "PENDIENTE" }

            val idProyecto = if (clienteProyectoModel.getProyectoSeleccionado() != null) {
                clienteProyectoModel.getClienteSeleccionado()?.id ?: 1L
            } else {
                1L
            }

            if (viewModel.perforacionEdit != null &&
                viewModel.modoProfundidadActual == PerforacionViewModel.ModoProfundidad.EDITAR
            ) {
                val p = Perforacion(
                    id = viewModel.perforacionEdit!!.id,
                    codigo = "",
                    fechaRevision = fecha,
                    revision = "",
                    cliente = "SIN CLIENTE",
                    atencion = atencion,
                    proyecto = "SIN PROYECTO",
                    localizacion = localizacion,
                    fecha = fecha,
                    numeroPerforacion = numeroPerforacion,
                    profundidadMetros = profundidad,
                    coordenadaE = coordenadaX,
                    coordenadaN = coordenadaY,
                    nivelFreatico = nivelFreatico,
                    lecturaInicial = lecturaInicial,
                    lecturaFinal = lecturaFinal,
                    estadoDelTiempo = estadoTiempo,
                    idProyecto = idProyecto
                )
                viewModel.actualizarPerforacion(p)
                viewModel.obtenerPerforaciones(viewModel.getIdProyectoActual())
                viewModel.modoProfundidadActual = viewModel.modoProfundidadAnterior
                findNavController().popBackStack()
                p
            } else {
                Perforacion(
                    id = 0,
                    codigo = "",
                    fechaRevision = fecha,
                    revision = "",
                    cliente = cliente,
                    atencion = atencion,
                    proyecto = proyecto,
                    localizacion = localizacion,
                    fecha = fecha,
                    numeroPerforacion = numeroPerforacion,
                    profundidadMetros = profundidad,
                    coordenadaE = coordenadaX,
                    coordenadaN = coordenadaY,
                    nivelFreatico = nivelFreatico,
                    lecturaInicial = lecturaInicial,
                    lecturaFinal = lecturaFinal,
                    estadoDelTiempo = estadoTiempo,
                    idProyecto = idProyecto
                )
            }
        } catch (_: Exception) {
            mostrarDialogoError(
                "Error al cargar la perforación",
                "Error al obtener los datos de la perforación",
                requireContext()
            )
            null
        }
    }

    // --- Observadores y helpers ---

    private fun observarProyectos() {
        clienteProyectoModel.proyectos.observe(viewLifecycleOwner) {
            actualizarListaProyectos(false)
        }
    }

    private fun activarModoCreacion(
        campo: AutoCompleteTextView,
        btnAgregar: View,
        btnCerrar: View
    ) {
        campo.setText("")
        btnAgregar.visibility = View.VISIBLE
        btnCerrar.visibility = View.VISIBLE
        campo.setAdapter(null)
        bloquearEscritura(false, campo)
    }

    private fun desactivarModoCreacion(
        campo: AutoCompleteTextView,
        btnAgregar: View,
        btnCerrar: View,
        textoPorDefecto: String
    ) {
        btnAgregar.visibility = View.GONE
        btnCerrar.visibility = View.GONE
        campo.setText(textoPorDefecto, false)
        bloquearEscritura(true, campo)
    }

    private fun bloquearEscritura(bloquear: Boolean, autoCompleteTextView: AutoCompleteTextView) {
        autoCompleteTextView.keyListener =
            if (bloquear) null else TextKeyListener.getInstance()
    }

    private fun parsearFechaODefecto(fecha: String, formato: String = "dd-MM-yyyy"): Date {
        if (fecha.isBlank()) return Date()
        return try {
            SimpleDateFormat(formato, Locale.getDefault()).apply {
                isLenient = false
            }.parse(fecha.trim()) ?: Date()
        } catch (_: Exception) {
            Date()
        }
    }
}
