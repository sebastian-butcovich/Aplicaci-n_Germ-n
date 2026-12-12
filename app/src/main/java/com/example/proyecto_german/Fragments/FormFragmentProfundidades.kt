package com.example.proyecto_german.Fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyecto_german.Adapters.Profundidad.ProfundiadAdapter
import com.example.proyecto_german.Data.Application.PerforacionesApplication
import com.example.proyecto_german.Model.Perforacion.Profundidad
import com.example.proyecto_german.R
import com.example.proyecto_german.Repository.PerforacionRepository
import com.example.proyecto_german.ViewModel.PeforacionViewModelFactory
import com.example.proyecto_german.ViewModel.PerforacionViewModel
import com.example.proyecto_german.databinding.FragmentProfundidadesBinding

class FormFragmentProfundidades : Fragment() {

    private var _binding: FragmentProfundidadesBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: ProfundiadAdapter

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
        _binding = FragmentProfundidadesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initRecyclerView()
        observerAdapter()
        configurarBotones()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // --- Configuración de lista y acciones ---

    private fun configurarBotones() {
        binding.buttonFlotingAdd.setOnClickListener {
            viewModel.limpiarAgregarProfundidad()
            findNavController().navigate(R.id.action_formFragmentProfundidades_to_formFragmentProfundidad)
        }

        binding.botonGuardar.setOnClickListener {
            viewModel.agregarPerforacion()
            Toast.makeText(requireContext(), "Base de datos guardada", Toast.LENGTH_SHORT).show()
            viewModel.modoProfundidadActual = viewModel.modoProfundidadAnterior
            findNavController().navigate(R.id.action_formFragmentProfundidades_to_homeFragment)
        }
    }

    private fun initRecyclerView() {
        adapter = ProfundiadAdapter(
            profundidades = emptyList(),
            onClickListener = { profundidad ->
                Toast.makeText(requireContext(), profundidad.descripcion, Toast.LENGTH_SHORT).show()
            },
            onClickVerGolpes = { profundidad ->
                navegarAProfundidad(profundidad, PerforacionViewModel.ModoProfundidad.VER)
            },
            onClickEditar = { profundidad ->
                navegarAProfundidad(profundidad, PerforacionViewModel.ModoProfundidad.EDITAR)
            },
            onClickEliminar = { profundidad ->
                mostrarDialogoEliminar(profundidad)
            }
        )
        binding.listaProfundidad.layoutManager = LinearLayoutManager(requireContext()).apply {
            reverseLayout = true
            stackFromEnd = true
        }
        binding.listaProfundidad.adapter = adapter
    }

    private fun navegarAProfundidad(
        profundidad: Profundidad,
        modo: PerforacionViewModel.ModoProfundidad
    ) {
        viewModel.modoProfundidadAnterior = viewModel.modoProfundidadActual
        viewModel.modoProfundidadActual = modo
        viewModel.abrirGolpesParaVisualizar(profundidad)
        findNavController().navigate(R.id.action_formFragmentProfundidades_to_formFragmentProfundidad)
    }

    private fun mostrarDialogoEliminar(profundidad: Profundidad) {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar Profundidad")
            .setMessage("¿Desea eliminar esta profundidad?")
            .setPositiveButton("Sí") { _, _ ->
                viewModel.eliminarProfundidad(profundidad)
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    // --- Observadores ---

    private fun observerAdapter() {
        viewModel.profundidadesConGolpes.observe(viewLifecycleOwner) { listaConGolpes ->
            adapter.updateList(listaConGolpes.map { it.profundidad })
        }
    }
}
