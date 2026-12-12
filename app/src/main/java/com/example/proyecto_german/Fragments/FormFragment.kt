package com.example.proyecto_german.Fragments

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.proyecto_german.Data.Application.PerforacionesApplication
import com.example.proyecto_german.Model.Cliente
import com.example.proyecto_german.Model.Perforacion.Perforacion
import com.example.proyecto_german.Model.Proyecto
import com.example.proyecto_german.R
import com.example.proyecto_german.Repository.PerforacionRepository
import com.example.proyecto_german.Util.configurarLimitesMaximoDouble
import com.example.proyecto_german.Util.mostrarDialogoError
import com.example.proyecto_german.ViewModel.PerforacionViewModel
import com.example.proyecto_german.databinding.FragmentFormularioPerforacionBinding
import kotlin.getValue
import com.example.proyecto_german.ViewModel.PeforacionViewModelFactory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.example.proyecto_german.Repository.ClienteProyectoRepository
import com.example.proyecto_german.ViewModel.ClienteProyectoModelFactory
import com.example.proyecto_german.ViewModel.ClienteProyectoViewModel

private const val opcionClienteNuevo = "Agregar un nuevo cliente"
private const val opcionProyectoNuevo = "Agregar un nuevo proyecto"

class FormFragment : Fragment() {
    private var _biding: FragmentFormularioPerforacionBinding? = null
    private val binding get() = _biding!!

    private val viewModel: PerforacionViewModel by activityViewModels {
        PeforacionViewModelFactory(
            PerforacionRepository(
                PerforacionesApplication.database.perforacionDao()
            )
        )
    }

    private val clienteProyectoModel: ClienteProyectoViewModel by activityViewModels {
        ClienteProyectoModelFactory(
            ClienteProyectoRepository(
                PerforacionesApplication.database.clienteDao()
            )
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _biding = FragmentFormularioPerforacionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        accionBoton()
        limpiarFormulario()
        generarCalendario()
        if (viewModel.modoProfundidadActual == PerforacionViewModel.ModoProfundidad.EDITAR) {
            cambiarAEditar()
            inicializarInputs()
        }
        inicializarProyectoSeleccionado()
        obtenerClientes()
        inicializarAutoComplets();
        inicializarListeners();
        limitarCampos();
        observarProyectos()
    }
    private fun inicializarProyectoSeleccionado(){
        clienteProyectoModel.obtenerLosProyectosDeUnCliente(1);
        val proyectos: List<Proyecto>? = clienteProyectoModel.getProyectos()
        val pro = proyectos?.find { it.id == 1L }
        if(pro != null){
            clienteProyectoModel.setProyectoSeleccionado(pro)
        }
    }
    private fun obtenerClientes() {
        clienteProyectoModel.obtenerTodosLosClientes()
    }

    private fun obtenerProyectos() {
        val cliente = clienteProyectoModel.getClienteSeleccionado();
        Log.i("cliente", cliente?.id.toString())
        cliente?.id?.let {
            if (it > 0) {
                clienteProyectoModel.obtenerLosProyectosDeUnCliente(cliente.id)
            }
        }
    }

    private fun inicializarAutoComplets() {
        val opcionesFreatico: Array<String> = resources.getStringArray(R.array.valores_freatico)
        val adapterFreatico = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            opcionesFreatico
        )
        binding.spinnerNivelFreatico.setAdapter(adapterFreatico);
        actualizarListaClientes(true)

    }
    private fun actualizarListaClientes (primeraVes:Boolean){
        var opcionesCliente = mutableListOf(opcionClienteNuevo)
        val clientes: List<Cliente>? = clienteProyectoModel.getClientes()
        if (clientes == null) {
            mostrarDialogoError(
                "No se encontraron clientes",
                "Se produjo un error encontrando clientes",
                requireContext()
            )
        } else {
            for (c in clientes) {
                opcionesCliente.add(c.nombre)
            }
        }
        val adapterCliente = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            opcionesCliente
        );
        actualizarListaProyectos(primeraVes)
        bloquearEscritura(true,binding.autoCompleteTextCliente)
        binding.autoCompleteTextCliente.setAdapter(adapterCliente)
    }
    private fun actualizarListaProyectos(primeraVes: Boolean) {
        val opcionesProyecto = mutableListOf(opcionProyectoNuevo);
        if (!primeraVes) {
            val listaProyectos: List<Proyecto>? = clienteProyectoModel.getProyectos()
            if (listaProyectos == null) {
                mostrarDialogoError(
                    "No se encontrarong proyectos",
                    "Se produjo un error encontrando proyectos",
                    requireContext()
                )
            } else {
                for (p in listaProyectos) {
                    opcionesProyecto.add(p.nombre)
                }
            }
        }
        val adapterProyecto = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            opcionesProyecto
        )
        binding.autoCompleteTextProyecto.setAdapter(adapterProyecto)
        bloquearEscritura(true,binding.autoCompleteTextProyecto)
    }
    private fun bloquearEscritura(bloquear: Boolean,autoCompleteTextView: android.widget.AutoCompleteTextView) {
        if (bloquear) {
            autoCompleteTextView.keyListener = null
        } else {
            autoCompleteTextView.keyListener =
                android.text.method.TextKeyListener.getInstance()
        }
    }
    private fun inicializarListeners() {
        //Click listener si selecciono un ítem de la lista cliente
        binding.autoCompleteTextCliente.setOnItemClickListener { parent, view, position, id ->
            val clienteSeleccionado = parent.getItemAtPosition(position);
            if (clienteSeleccionado == opcionClienteNuevo) {
                binding.autoCompleteTextCliente.setText("")
                binding.btnAgregarCliente.visibility = View.VISIBLE
                binding.btnCerrarAgregarCliente.visibility = View.VISIBLE
                binding.autoCompleteTextCliente.setAdapter(null);
                bloquearEscritura(false,binding.autoCompleteTextCliente)
            }
            //Si el elemento que seleccione no es el primero
            if (position > 0) {
                val clientes: List<Cliente>? = clienteProyectoModel.getClientes()
                val cli = clientes?.find { it.nombre == clienteSeleccionado }
                if (cli != null) {
                    clienteProyectoModel.setClienteSeleccionado(cli)
                    obtenerProyectos()
                }
            }
        }
        //Click listener si aprieto el botón cerrar
        binding.btnCerrarAgregarCliente.setOnClickListener {
            binding.btnAgregarCliente.visibility = View.GONE
            binding.btnCerrarAgregarCliente.visibility = View.GONE
            binding.autoCompleteTextCliente.setText("Clientes", false)
            actualizarListaClientes(false);
            bloquearEscritura(true,binding.autoCompleteTextCliente)
        }
        //Click listener si aprieto el botón agregar
        binding.btnAgregarCliente.setOnClickListener {
            val nombre: String = binding.autoCompleteTextCliente.text.toString()
            var cliente: Cliente = Cliente(0, nombre, "", "", "")
            val resultado: Boolean = clienteProyectoModel.agregarCliente(cliente);
            if (resultado) {
                mostrarDialogoError(
                    "Cliente agregado",
                    "Se agrego satifactoriamente un cliente",
                    requireContext()
                )
            }
            binding.btnAgregarCliente.visibility = View.GONE
            binding.btnCerrarAgregarCliente.visibility = View.GONE
            bloquearEscritura(true,binding.autoCompleteTextCliente)
        }
        binding.autoCompleteTextProyecto.setOnItemClickListener { parent, view, position, id ->
            val proyectoSeleccionado = parent.getItemAtPosition(position);
            if (proyectoSeleccionado == opcionProyectoNuevo) {
                binding.autoCompleteTextProyecto.dismissDropDown();
                binding.autoCompleteTextProyecto.setText("")
                binding.btnAgregarProyecto.visibility = View.VISIBLE
                binding.btnCerrarAgregarProyectos.visibility = View.VISIBLE
                binding.autoCompleteTextProyecto.setAdapter(null)
                bloquearEscritura(false,binding.autoCompleteTextProyecto)
            }
        }
        //Click listener agregar Proyecto
        binding.btnAgregarProyecto.setOnClickListener {
            val nombreProyecto = binding.autoCompleteTextProyecto.text.toString()
            val cliente = clienteProyectoModel.getClienteSeleccionado();
            cliente?.id?.let { it1 ->
                if (it1 > 0) {
                    val proyecto: Proyecto = Proyecto(0, nombreProyecto, cliente.id)
                    clienteProyectoModel.agregarUnProyecto(proyecto)
                    binding.btnAgregarProyecto.visibility = View.GONE
                    binding.btnCerrarAgregarProyectos.visibility = View.GONE
                    binding.autoCompleteTextProyecto.setText("Proyecto")
                    clienteProyectoModel.setClienteSeleccionado(Cliente(0, "", "", "", ""))
                    bloquearEscritura(true,binding.autoCompleteTextProyecto)
                } else {
                    mostrarDialogoError(
                        "No selecciono un cliente",
                        "No puede crear un proyecto sin haber seleccionado un cliente",
                        requireContext()
                    )
                }
            }
        }
        //Listener botón cerrar agregar proyecto
        binding.btnCerrarAgregarProyectos.setOnClickListener {
            binding.btnAgregarProyecto.visibility = View.GONE
            binding.btnCerrarAgregarProyectos.visibility = View.GONE
            binding.autoCompleteTextProyecto.setText("Proyectos",false)
            this.actualizarListaProyectos(false);
            bloquearEscritura(true,binding.autoCompleteTextProyecto)
        }
    }

    private fun limitarCampos() {
        //Obtengo el input de profundidad
        binding.inputProfundidad.configurarLimitesMaximoDouble(6, 0, 30.0);
        binding.inputNumeroPerforacion.configurarLimitesMaximoDouble(6, 1, 50)
        binding.inputCoordenadaE.configurarLimitesMaximoDouble(6, -180, 180)
        binding.inputCoordenadaN.configurarLimitesMaximoDouble(6, -90, 90)
        binding.inputLecturaInicial.configurarLimitesMaximoDouble(6, 0, 30)
        binding.inputLecturaFinal.configurarLimitesMaximoDouble(6, 0, 30)
    }

    private fun limpiarFormulario() {
        binding.autoCompleteTextCliente.setText("Clientes")
        binding.autoCompleteTextProyecto.setText("Proyectos")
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
            if (perforacion.nivelFreatico) {
                binding.spinnerNivelFreatico.setText(opciones[1], false) // Muestra "Sí"
            } else {
                binding.spinnerNivelFreatico.setText(opciones[0], false) // Muestra "No"
            }
            binding.inputLecturaInicial.setText(perforacion.lecturaInicial.toString())
            binding.inputLecturaFinal.setText(perforacion.lecturaFinal.toString())
            binding.inputEstadoTiempo.setText(perforacion.estadoDelTiempo)
        } catch (e: Exception) {
            mostrarDialogoError(
                "Error al cargar la perforación",
                "Error al cargar la perforación",
                requireContext()
            )
        } finally {
            //Por el momento no tengo nada definido.
        }
    }

    fun accionBoton() {
        val miBoton = binding.root.findViewById<Button>(R.id.boton_continuar)
        miBoton.setOnClickListener {
            val perforacion = obtenerDatosDeLosInputs()
            if (perforacion != null) {
                viewModel.actulizarPerforacion(perforacion)
                viewModel.limpiarProfundidades()
                findNavController().navigate(R.id.action_formFragment_to_formFragmentProfundidades)
            }

        }
        binding.root.findViewById<Button>(R.id.boton_editar).setOnClickListener {
            //if(chequeoDatosFormulario()){
            val perforacion = obtenerDatosDeLosInputs()
            if (perforacion != null) {
                viewModel.actulizarPerforacion(perforacion)
            }
            //   }else{
            //   Toast.makeText(context,"No ingresaste los dato mínimos del formulario",Toast.LENGTH_SHORT).show()
            // }
        }
    }

    private fun chequeoDatosFormulario(): Boolean {
        if (/*!binding.inputCliente.text.toString().isEmpty()
            && !binding.inputAtencion.text.toString().isEmpty()
            && !binding.inputProyecto.text.toString().isEmpty()
            &&*/ !binding.inputLocalizacion.text.toString().isEmpty()
            && binding.inputNumeroPerforacion.text.toString().isEmpty()
            && binding.inputProfundidad.text.toString().isEmpty()
            && binding.inputCoordenadaE.text.toString().isEmpty()
            && binding.inputCoordenadaN.text.toString().isEmpty()
            && !binding.inputLecturaInicial.text.toString().isEmpty()
            && !binding.inputLecturaFinal.text.toString().isEmpty()
            && !binding.inputEstadoTiempo.text.toString().isEmpty()
        ) {
            return true
        } else {
            return false
        }
    }

    private fun obtenerDatosDeLosInputs(): Perforacion? {
        try {
            val cliente =
                binding.autoCompleteTextCliente.text.toString().trim().ifBlank { "PENDIENTE" }
            val atencion = binding.inputAtencion.text.toString().trim().ifBlank { "PENDIENTE" }
            val proyecto =
                binding.autoCompleteTextProyecto.text.toString().trim().ifBlank { "PENDIENTE" }
            val localizacion =
                binding.inputLocalizacion.text.toString().trim().ifBlank { "PENDIENTE" };
            val fechaString = binding.inputFecha.text.toString().trim().ifBlank { " " }
            val fecha = parsearFechaODefecto(fechaString)
            val numeroPerforacion =
                binding.inputNumeroPerforacion.text.toString().trim().toDoubleOrNull() ?: 0.0
            val profundidad =
                binding.inputProfundidad.text.toString().trim().toDoubleOrNull() ?: 0.0
            val coordenadaX =
                binding.inputCoordenadaE.text.toString().trim().toDoubleOrNull() ?: 0.0
            val coordenadaY =
                binding.inputCoordenadaN.text.toString().trim().toDoubleOrNull() ?: 0.0
            val nivelFreatico = binding.spinnerNivelFreatico.text.toString() == "Si"
            val lecturaInicial =
                binding.inputLecturaInicial.text.toString().trim().toDoubleOrNull() ?: 0.0
            val lecturaFinal =
                binding.inputLecturaFinal.text.toString().trim().toDoubleOrNull() ?: 0.0
            val estadoTiempo =
                binding.inputEstadoTiempo.text.toString().trim().ifBlank { "PENDIENTE" }
            if (viewModel.perforacionEdit != null && viewModel.modoProfundidadActual == PerforacionViewModel.ModoProfundidad.EDITAR) {
                val idProyecto  = if (clienteProyectoModel.getProyectoSeleccionado() != null) clienteProyectoModel.getClienteSeleccionado()?.id else 1
                val p = Perforacion(
                    viewModel.perforacionEdit!!.id,
                    "",
                    fecha,
                    "",
                    "cliente",
                    atencion,
                    proyecto,
                    localizacion,
                    fecha,
                    numeroPerforacion,
                    profundidad,
                    coordenadaX,
                    coordenadaY,
                    nivelFreatico,
                    lecturaInicial,
                    lecturaFinal,
                    estadoTiempo,
                    idProyecto!!)
                viewModel.actualizarPerforacion(p)
                viewModel.obtenerPerforaciones(viewModel.getIdProyectoActual())
                viewModel.modoProfundidadActual = viewModel.modoProfundidadAnterior
                findNavController().popBackStack()
                return p
            } else {
                val idProyecto  = if (clienteProyectoModel.getProyectoSeleccionado() != null) clienteProyectoModel.getClienteSeleccionado()?.id else 1
                val p = Perforacion(
                    0,
                    "",
                    fecha,
                    "",
                    cliente,
                    atencion,
                    proyecto,
                    localizacion,
                    fecha,
                    numeroPerforacion,
                    profundidad,
                    coordenadaX,
                    coordenadaY,
                    nivelFreatico,
                    lecturaInicial,
                    lecturaFinal,
                    estadoTiempo,
                    idProyecto!!
                )
                return p
            }
        } catch (e: Exception) {
            mostrarDialogoError(
                "Error al cargar la perforación",
                "Error al obtener los datos de la perforación",
                requireContext()
            )
        }
        return null
    }

    private fun parsearFechaODefecto(fecha: String, formato: String = "dd-MM-yyyy"): Date {
        if (fecha.isBlank()) return Date();
        return try {
            val sdf = SimpleDateFormat(formato, Locale.getDefault())
            sdf.isLenient = false
            sdf.parse(fecha.trim()) ?: Date()
        } catch (e: Exception) {
            Date() // Si el formato ingresado es invalido, regresa la fecha actual.
        }
    }

    private fun generarCalendario() {
        val calendario = Calendar.getInstance()
        var fecha = DatePickerDialog.OnDateSetListener { datePicker, anio, mes, dia
            ->
            calendario.set(Calendar.YEAR, anio)
            calendario.set(Calendar.MONTH, mes)
            calendario.set(Calendar.DAY_OF_MONTH, dia)
            pasarDatosAlInputFecha(calendario)
        }
        binding.inputFecha.isFocusable = false
        binding.inputFecha.isClickable = true
        binding.inputFecha.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                fecha,
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
            ).show()

        }
    }

    private fun pasarDatosAlInputFecha(calendario: Calendar) {
        val formatoFecha = "dd-MM-yyyy"
        val formatoSimple = SimpleDateFormat(formatoFecha, Locale.getDefault())
        binding.inputFecha.setText(formatoSimple.format(calendario.time))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        viewModel.modoProfundidadActual = PerforacionViewModel.ModoProfundidad.CREAR
    }

    //Función que me permite pasar mi fecha de base de datos a una fecha string "yyyy/mm/dd"
    fun Date?.aTextoFormato(): String {
        if (this == null) return ""
        val formato = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
        return formato.format(this)
    }
    private fun observarProyectos(){
        clienteProyectoModel.proyectos.observe(viewLifecycleOwner){
            actualizarListaProyectos(false)
        }
    }

}