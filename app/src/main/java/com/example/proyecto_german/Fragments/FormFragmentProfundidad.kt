package com.example.proyecto_german.Fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyecto_german.Adapters.STP.StpAdapter
import com.example.proyecto_german.Data.Application.PerforacionesApplication
import com.example.proyecto_german.Model.Perforacion.GolpesStp
import com.example.proyecto_german.Model.Perforacion.Profundidad
import com.example.proyecto_german.R
import com.example.proyecto_german.Repository.PerforacionRepository
import com.example.proyecto_german.Util.configurarLimitesMaximoDouble
import com.example.proyecto_german.Util.mostrarDialogoError
import com.example.proyecto_german.ViewModel.PeforacionViewModelFactory
import com.example.proyecto_german.ViewModel.PerforacionViewModel
import com.example.proyecto_german.databinding.FragmentProfundidadBinding
import kotlinx.coroutines.launch

class FormFragmentProfundidad : Fragment() {

    private var _binding: FragmentProfundidadBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: StpAdapter

    private val viewModel: PerforacionViewModel by activityViewModels {
        PeforacionViewModelFactory(
            PerforacionRepository(PerforacionesApplication.database.perforacionDao())
        )
    }

    private val simbolosValidos = setOf(
        "ARENA", "GRAVAS", "CL", "CH", "ML", "MH", "OL", "OH", "PT"
    )

    // --- Ciclo de vida ---

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfundidadBinding.inflate(inflater, container, false)
        habilitarEdicion(viewModel.modoProfundidadActual != PerforacionViewModel.ModoProfundidad.VER)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mostrarLista()
        observerAdapter()
        inicializarValores()
        configurarBotones()
        accionarCheckBox()
        mostrarInputsProfundidades()
        inicializarSpinners()
        filtrarCampos()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // --- Configuración de UI y spinners ---

    private fun filtrarCampos() {
        binding.profundidadInicialProfundidad.configurarLimitesMaximoDouble(6, 0, 30)
        binding.profundidadFinalProfundidad.configurarLimitesMaximoDouble(6, 0, 30)
    }

    private fun inicializarSpinners() {
        val opcionesSucs = resources.getStringArray(R.array.valores_sucs)
        val opcionesSimbolo = resources.getStringArray(R.array.valores_simbolo)

        binding.spinnerSucs.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, opcionesSucs)
        )
        binding.spinnerSimbolo.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, opcionesSimbolo)
        )
    }

    private fun habilitarEdicion(habilitar: Boolean) {
        binding.descripcion.isEnabled = habilitar
        binding.spinnerSucs.isEnabled = habilitar
        binding.spinnerSimbolo.isEnabled = habilitar
        binding.checkGolpes.isEnabled = habilitar
        binding.profundidadInicialProfundidad.isEnabled = habilitar
        binding.profundidadFinalProfundidad.isEnabled = habilitar
        binding.buttonFlotingAddStp.isEnabled = habilitar
        if (!habilitar) {
            binding.botonGuardarProfundidad.visibility = View.GONE
        }
    }

    private fun accionarCheckBox() {
        if (viewModel.golpesActuales.isEmpty()) {
            binding.checkGolpes.setOnClickListener {
                mostrarInputsProfundidades()
            }
        } else {
            binding.checkGolpes.visibility = View.GONE
        }
    }

    private fun mostrarInputsProfundidades() {
        val sinGolpes = binding.checkGolpes.isChecked
        val visibilidadProfundidad = if (sinGolpes) View.VISIBLE else View.GONE
        binding.profundidadInicialProfundidad.visibility = visibilidadProfundidad
        binding.profundidadFinalProfundidad.visibility = visibilidadProfundidad
        binding.contenedorProfundidadInicialProfundidad.visibility = visibilidadProfundidad
        binding.contenedorProfundidadFinalProfundidad.visibility = visibilidadProfundidad

        val puedeAgregarStp = !sinGolpes &&
            viewModel.modoProfundidadActual != PerforacionViewModel.ModoProfundidad.VER
        binding.buttonFlotingAddStp.visibility = if (puedeAgregarStp) View.VISIBLE else View.GONE
    }

    // --- Lista de golpes STP ---

    private fun mostrarLista() {
        adapter = StpAdapter(
            golpes = emptyList(),
            onClickListener = { golpesStp ->
                Toast.makeText(
                    requireContext(),
                    "Seleccionaste un item ${golpesStp.numero_muestra}",
                    Toast.LENGTH_SHORT
                ).show()
            },
            editarGolpe = { golpesStp ->
                viewModel.seleccionarGolpe(golpesStp)
                viewModel.modoProfundidadAnterior = viewModel.modoProfundidadActual
                viewModel.modoProfundidadActual = PerforacionViewModel.ModoProfundidad.EDITAR
                findNavController().navigate(R.id.action_formFragmentProfundidad_to_formFragmentGolpes)
            },
            eliminarGolpe = { golpesStp ->
                mostrarDialogoEliminarGolpe(golpesStp)
            },
            soloLectura = viewModel.modoProfundidadActual == PerforacionViewModel.ModoProfundidad.VER
        )
        binding.listaSpt.layoutManager = LinearLayoutManager(requireContext()).apply {
            reverseLayout = true
            stackFromEnd = true
        }
        binding.listaSpt.adapter = adapter
    }

    private fun mostrarDialogoEliminarGolpe(golpesStp: GolpesStp) {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar golpe")
            .setMessage("¿Desea eliminar este golpe?")
            .setPositiveButton("Sí") { _, _ ->
                viewModel.eliminarGolpe(golpesStp)
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    // --- Carga y guardado de datos ---

    private fun inicializarValores() {
        val profundidad = viewModel.profundidadActual ?: return
        binding.spinnerSucs.setText(profundidad.sucs)
        binding.descripcion.setText(profundidad.descripcion)
        binding.spinnerSimbolo.setText(obtenerPosicionSimbolo(profundidad.simbolo))

        if (binding.checkGolpes.isChecked) {
            accionarCheckBox()
        }
        binding.profundidadInicialProfundidad.setText(profundidad.profundidadInicial?.toString() ?: "")
        binding.profundidadFinalProfundidad.setText(profundidad.profundidadFinal?.toString() ?: "")
        cargarEstadosGolpes(profundidad.id)
    }

    private fun cargarEstadosGolpes(idProfundidad: Long) {
        lifecycleScope.launch {
            val golpes = if (idProfundidad == 0L) {
                viewModel.golpesActuales
            } else {
                viewModel.obtenerGolpesDeUnaProfundidad(idProfundidad)
            }
            binding.checkGolpes.isChecked = golpes.isEmpty()
            mostrarInputsProfundidades()
        }
    }

    private fun obtenerPosicionSimbolo(simbolo: String): String =
        if (simbolo in simbolosValidos) simbolo else "VACIO"

    private fun configurarBotones() {
        binding.buttonFlotingAddStp.setOnClickListener {
            viewModel.seleccionarGolpe(null)
            viewModel.modoProfundidadAnterior = viewModel.modoProfundidadActual
            viewModel.modoProfundidadActual = PerforacionViewModel.ModoProfundidad.CREAR
            findNavController().navigate(R.id.action_formFragmentProfundidad_to_formFragmentGolpes)
        }

        binding.botonGuardarProfundidad.setOnClickListener {
            val prof = obtenerDatosInputs() ?: return@setOnClickListener
            if (viewModel.modoProfundidadActual == PerforacionViewModel.ModoProfundidad.EDITAR ||
                viewModel.modoProfundidadActual == PerforacionViewModel.ModoProfundidad.CREAR
            ) {
                cargarDatosProfundidad(prof)
            }
        }
    }

    private fun cargarDatosProfundidad(profundidad: Profundidad) {
        if (viewModel.modoProfundidadActual == PerforacionViewModel.ModoProfundidad.CREAR) {
            viewModel.profundidadActual = profundidad
        } else {
            val golpes = viewModel.golpesActuales.map { it.copy(profundidadId = profundidad.id) }
            if (profundidad.id != 0L) {
                viewModel.actualizarProfundidadEnBaseDatos(profundidad, golpes)
            } else {
                viewModel.actualizarProfundidadEnMemoria(profundidad)
            }
        }
        viewModel.confirmarProfundidadConGolpes()
        viewModel.modoProfundidadActual = viewModel.modoProfundidadAnterior
        findNavController().popBackStack()
    }

    private fun obtenerDatosInputs(): Profundidad? {
        return try {
            val profundidadExistente = viewModel.profundidadActual
            val golpes = viewModel.golpesActuales
            var profundidadInicial = 100.0
            var profundidadFinal = 0.0

            val textoInicial = binding.profundidadInicialProfundidad.text.toString().trim()
            val textoFinal = binding.profundidadFinalProfundidad.text.toString().trim()
            if (textoInicial.isNotEmpty() || textoFinal.isNotEmpty()) {
                profundidadInicial = textoInicial.toDoubleOrNull() ?: 0.0
                profundidadFinal = textoFinal.toDoubleOrNull() ?: 0.0
            }

            for (golpe in golpes) {
                if (golpe.profundidad_inicial < profundidadInicial) {
                    profundidadInicial = golpe.profundidad_inicial
                }
                if (golpe.profundidad_final > profundidadFinal) {
                    profundidadFinal = golpe.profundidad_final
                }
            }

            val descripcion = binding.descripcion.text.toString()
            val simbolo = binding.spinnerSimbolo.text.toString()
            val sucs = binding.spinnerSucs.text.toString().trim().ifEmpty { "VACIO" }

            if (viewModel.modoProfundidadActual != PerforacionViewModel.ModoProfundidad.CREAR) {
                profundidadExistente!!.copy(
                    descripcion = descripcion,
                    simbolo = simbolo,
                    sucs = sucs,
                    profundidadFinal = profundidadFinal,
                    profundidadInicial = profundidadInicial
                )
            } else {
                Profundidad(
                    id = 0,
                    perforacionId = 0,
                    descripcion = descripcion,
                    simbolo = simbolo,
                    sucs = sucs,
                    profundidadFinal = profundidadFinal,
                    profundidadInicial = profundidadInicial
                )
            }
        } catch (_: Exception) {
            mostrarDialogoError(
                "Error al cargar la profundidad",
                "Error al obtener los datos de la profundidad, revisa que datos pusiste cuidadosamente",
                requireContext()
            )
            null
        }
    }

    // --- Observadores ---

    private fun observerAdapter() {
        viewModel.golpesLiveData.observe(viewLifecycleOwner) { lista ->
            adapter.actualizarLista(lista)
        }
    }
}
