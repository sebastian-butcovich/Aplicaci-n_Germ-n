package com.example.proyecto_german.Fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.proyecto_german.Data.Application.PerforacionesApplication
import com.example.proyecto_german.Model.Perforacion.GolpesStp
import com.example.proyecto_german.R
import com.example.proyecto_german.Repository.PerforacionRepository
import com.example.proyecto_german.Util.actualizarProfundidadFinalEnBaseAlInicial
import com.example.proyecto_german.Util.configurarLimitesMaximoDouble
import com.example.proyecto_german.Util.intervalosSeSuperponen
import com.example.proyecto_german.Util.mostrarDialogoError
import com.example.proyecto_german.ViewModel.PeforacionViewModelFactory
import com.example.proyecto_german.ViewModel.PerforacionViewModel
import com.example.proyecto_german.databinding.FragmentGolpesStpBinding

class FormFragmentGolpes : Fragment() {

    private var _binding: FragmentGolpesStpBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PerforacionViewModel by activityViewModels {
        PeforacionViewModelFactory(
            PerforacionRepository(PerforacionesApplication.database.perforacionDao())
        )
    }

    // --- Ciclo de vida ---

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGolpesStpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (viewModel.golpeActualLiveData.value == null) {
            limpiarCampos()
        }
        observarGolpe()
        binding.botonGuardarGolpe.setOnClickListener {
            guardarEnLaListaStp()
        }
        inicializarSpinner()
        filtrarCampos()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // --- Configuración de formulario ---

    private fun filtrarCampos() {
        binding.profundidadInicial.configurarLimitesMaximoDouble(6, 0, 30)
        binding.profundidadFinal.configurarLimitesMaximoDouble(6, 0, 30)
        binding.profundidadInicial.actualizarProfundidadFinalEnBaseAlInicial(
            binding.profundidadInicial,
            binding.profundidadFinal
        )
        binding.muestraNro.configurarLimitesMaximoDouble(6, 0, 30)
        binding.inputStp1.configurarLimitesMaximoDouble(6, 0, 100)
        binding.inputStp2.configurarLimitesMaximoDouble(6, 0, 100)
        binding.inputStp3.configurarLimitesMaximoDouble(6, 0, 100)
    }

    private fun inicializarSpinner() {
        val opcionesTipo = resources.getStringArray(R.array.valores_tipo)
        val adapterTipo = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            opcionesTipo
        )
        binding.spinnerTipo.setAdapter(adapterTipo)
    }

    private fun limpiarCampos() {
        binding.profundidadInicial.setText("")
        binding.profundidadFinal.setText("")
        binding.muestraNro.setText("")
        binding.inputStp1.setText("")
        binding.inputStp2.setText("")
        binding.inputStp3.setText("")
    }

    // --- Guardado y validación ---

    private fun guardarEnLaListaStp() {
        try {
            val dataProfundidadInicial = binding.profundidadInicial.text.toString().toDoubleOrNull() ?: 0.0
            val dataProfundidadFinal = binding.profundidadFinal.text.toString().toDoubleOrNull() ?: 0.0
            val dataMuestrasNumero = binding.muestraNro.text.toString().toDoubleOrNull() ?: 0.0
            val dataTipo = binding.spinnerTipo.text.toString().trim().ifBlank { "VACIO" }
            val dataStp1 = binding.inputStp1.text.toString().toIntOrNull() ?: 0
            val dataStp2 = binding.inputStp2.text.toString().toIntOrNull() ?: 0
            val dataStp3 = binding.inputStp3.text.toString().toIntOrNull() ?: 0

            val golpeExistente = viewModel.golpeActualLiveData.value
            if (golpeExistente == null) {
                val nuevoGolpe = GolpesStp(
                    id = 0,
                    profundidadId = 0,
                    profundidad_inicial = dataProfundidadInicial,
                    profundidad_final = dataProfundidadFinal,
                    numero_muestra = dataMuestrasNumero,
                    tipo = dataTipo,
                    golpes1 = dataStp1,
                    golpes2 = dataStp2,
                    golpes3 = dataStp3
                )
                viewModel.agregarGolpe(nuevoGolpe)
                viewModel.modoProfundidadActual = viewModel.modoProfundidadAnterior
                findNavController().popBackStack()
            } else {
                val golpeActualizado = golpeExistente.copy(
                    profundidad_inicial = dataProfundidadInicial,
                    profundidad_final = dataProfundidadFinal,
                    tipo = dataTipo,
                    numero_muestra = dataMuestrasNumero,
                    golpes1 = dataStp1,
                    golpes2 = dataStp2,
                    golpes3 = dataStp3
                )
                if (chequearGolpeConsistente(golpeActualizado)) {
                    viewModel.actualizarGolpe(golpeActualizado)
                    viewModel.modoProfundidadActual = viewModel.modoProfundidadAnterior
                    findNavController().popBackStack()
                } else {
                    mostrarDialogoError(
                        "Error golpe superpuesto",
                        "Estas queriendo agregar un golpe que ya está ocupando esas profundidades.",
                        requireContext()
                    )
                }
            }
        } catch (_: Exception) {
            mostrarDialogoError(
                "Error al cargar los datos",
                "Error al cargar los datos de un golpe, los datos fueron mal ingresados",
                requireContext()
            )
        }
    }

    private fun chequearGolpeConsistente(golpe: GolpesStp): Boolean {
        return viewModel.golpesActuales.none { existente ->
            existente.id != golpe.id &&
                intervalosSeSuperponen(
                    golpe.profundidad_inicial,
                    golpe.profundidad_final,
                    existente.profundidad_inicial,
                    existente.profundidad_final
                )
        }
    }

    // --- Observadores ---

    private fun observarGolpe() {
        viewModel.golpeActualLiveData.observe(viewLifecycleOwner) { golpe ->
            golpe ?: return@observe
            binding.profundidadInicial.setText(golpe.profundidad_inicial.toString())
            binding.profundidadFinal.setText(golpe.profundidad_final.toString())
            binding.muestraNro.setText(golpe.numero_muestra?.toString())
            binding.spinnerTipo.setText(golpe.tipo)
            binding.inputStp1.setText(golpe.golpes1?.toString())
            binding.inputStp2.setText(golpe.golpes2?.toString())
            binding.inputStp3.setText(golpe.golpes3?.toString())
        }
    }
}
