package com.example.proyecto_german.Fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyecto_german.Adapters.Cliente.ClienteAdaptador
import com.example.proyecto_german.Data.Application.PerforacionesApplication
import com.example.proyecto_german.R
import com.example.proyecto_german.Repository.ClienteProyectoRepository
import com.example.proyecto_german.ViewModel.ClienteProyectoModelFactory
import com.example.proyecto_german.ViewModel.ClienteProyectoViewModel
import com.example.proyecto_german.databinding.FragmentClientesBinding

class ClientesFragment : Fragment() {

    private var _binding: FragmentClientesBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: ClienteAdaptador

    private val viewModel: ClienteProyectoViewModel by activityViewModels {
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
        _binding = FragmentClientesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        iniciarListaClientes()
        observarClientes()
        viewModel.obtenerTodosLosClientes()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // --- Configuración de lista ---

    private fun iniciarListaClientes() {
        adapter = ClienteAdaptador(
            clientes = emptyList(),
            clickEditar = {},
            clickEliminar = {},
            clickSeleccion = {},
            clickVerProyectos = { cliente ->
                val bundle = Bundle().apply {
                    putLong("clienteId", cliente.id)
                }
                findNavController().navigate(R.id.action_clientesFragment_to_proyectosFragment, bundle)
            }
        )
        binding.rvClientes.layoutManager = LinearLayoutManager(requireContext()).apply {
            reverseLayout = true
            stackFromEnd = true
        }
        binding.rvClientes.adapter = adapter
    }

    // --- Observadores ---

    private fun observarClientes() {
        viewModel.clientes.observe(viewLifecycleOwner) { lista ->
            adapter.actualizarListaClientes(lista)
        }
    }
}
