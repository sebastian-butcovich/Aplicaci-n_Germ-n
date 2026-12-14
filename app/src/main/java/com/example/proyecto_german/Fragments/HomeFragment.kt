package com.example.proyecto_german.Fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyecto_german.Adapters.Perforacion.PerforacionAdapter
import com.example.proyecto_german.Data.Application.PerforacionesApplication
import com.example.proyecto_german.Model.Perforacion.Perforacion
import com.example.proyecto_german.R
import com.example.proyecto_german.Repository.ClienteProyectoRepository
import com.example.proyecto_german.Repository.PerforacionRepository
import com.example.proyecto_german.Util.ManipularExcel
import com.example.proyecto_german.ViewModel.ClienteProyectoModelFactory
import com.example.proyecto_german.ViewModel.ClienteProyectoViewModel
import com.example.proyecto_german.ViewModel.PeforacionViewModelFactory
import com.example.proyecto_german.ViewModel.PerforacionViewModel
import com.example.proyecto_german.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: PerforacionAdapter

    private val viewModel: PerforacionViewModel by activityViewModels {
        PeforacionViewModelFactory(
            PerforacionRepository(PerforacionesApplication.database.perforacionDao())
        )
    }
    private val clienteProyectoModel: ClienteProyectoViewModel by activityViewModels{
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
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        recibirParametros()
        initRecyclerView()
        observarPerforaciones()
        viewModel.obtenerPerforaciones(viewModel.getIdProyectoActual())
        viewModel.modoProfundidadActual = PerforacionViewModel.ModoProfundidad.VER
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // --- Configuración de lista y acciones ---

    private fun recibirParametros() {
        arguments?.let { bundle ->
            val idProyecto = bundle.getLong("idProyecto", 0L)
            viewModel.setIdProyectoActual(idProyecto)
        }
    }

    private fun initRecyclerView() {
        adapter = PerforacionAdapter(
            perforaciones = emptyList(),
            onClickListener = { perforacion ->
                Toast.makeText(requireContext(), perforacion.proyecto, Toast.LENGTH_SHORT).show()
            },
            onExportClick = { perforacion ->
                lifecycleScope.launch {
                    val profundidadesConGolpes =
                        viewModel.obtenerProfundidadesYGolpesDeUnaPerforacion(perforacion.id)
                    ManipularExcel().exportarSTP(requireContext(), perforacion, profundidadesConGolpes)
                }
            },
            onVerProfundidadesClick = { perforacion ->
                lifecycleScope.launch {
                    viewModel.abrirPerforacionParaVisualizar(perforacion)
                    findNavController().navigate(R.id.action_homeFragment_to_formFragmentProfundidades)
                }
            },
            onEliminarClick = { perforacion ->
                mostrarDialogoEliminar(perforacion)
            },
            onEditarClick = { perforacion ->
                viewModel.perforacionEdit = perforacion
                viewModel.modoProfundidadAnterior = viewModel.modoProfundidadActual
                viewModel.modoProfundidadActual = PerforacionViewModel.ModoProfundidad.EDITAR
                findNavController().navigate(R.id.action_homeFragment_to_formFragment)
            }
        )
        binding.listaPerforaciones.layoutManager = LinearLayoutManager(requireContext()).apply {
            reverseLayout = true
            stackFromEnd = true
        }
        binding.listaPerforaciones.adapter = adapter
    }

    private fun mostrarDialogoEliminar(perforacion: Perforacion) {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar Perforacion")
            .setMessage("¿Desea eliminar esta perforacion?")
            .setPositiveButton("Sí") { _, _ ->
                viewModel.eliminarPerforacion(perforacion)
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    // --- Observadores ---

    private fun observarPerforaciones() {
        viewModel.perforaciones.observe(viewLifecycleOwner) { lista ->
            adapter.actualizarListaPerforacion(lista)
        }
    }
}
