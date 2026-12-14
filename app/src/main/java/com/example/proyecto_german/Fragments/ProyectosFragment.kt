package com.example.proyecto_german.Fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyecto_german.Adapters.Proyectos.ProyectoAdaptador
import com.example.proyecto_german.Data.Application.PerforacionesApplication
import com.example.proyecto_german.R
import com.example.proyecto_german.Repository.ClienteProyectoRepository
import com.example.proyecto_german.Util.mostrarDialogoError
import com.example.proyecto_german.ViewModel.ClienteProyectoModelFactory
import com.example.proyecto_german.ViewModel.ClienteProyectoViewModel
import com.example.proyecto_german.databinding.FragmentProyectosBinding

class ProyectosFragment : Fragment() {

    private var _binding: FragmentProyectosBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: ProyectoAdaptador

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
        _binding = FragmentProyectosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        inicializarListaProyectos()
        recibirParametros()
        observarListaProyectos()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // --- Configuración de lista y parámetros ---

    private fun inicializarListaProyectos() {
        adapter = ProyectoAdaptador(
            proyectos = emptyList(),
            clickEditar = {},
            clickEliminar = { proyecto->
                AlertDialog.Builder(requireContext())
                    .setTitle("Eliminar golpe")
                    .setMessage("¿Desea eliminar este golpe?")
                    .setPositiveButton("Sí") { _, _ ->
                        if(proyecto.id != 1L){
                            clienteProyectoModel.eliminarProyecto(proyecto)
                        }else{
                            mostrarDialogoError("No se puede eliminar el proyecto general"
                            ,"El proyecto general no debe ser eliminado. Este proyecto se utiliza para guardar las perforaciones que no tiene cliente y proyecto"
                            ,requireContext())
                        }
                    }
                    .setNegativeButton("No") { dialog, _ ->
                        dialog.dismiss()
                    }
                    .show()
            },
            clickVerPerforaciones = { proyecto ->
                val bundle = Bundle().apply {
                    putLong("idProyecto", proyecto.id)
                }
                findNavController().navigate(R.id.action_proyectosFragment_to_homeFragment, bundle)
            }
        )
        binding.rvProyectos.layoutManager = LinearLayoutManager(requireContext()).apply {
            reverseLayout = true
            stackFromEnd = true
        }
        binding.rvProyectos.adapter = adapter
    }

    private fun recibirParametros() {
        arguments?.let { bundle ->
            val idCliente = bundle.getLong("clienteId", 0L)
            clienteProyectoModel.obtenerLosProyectosDeUnCliente(idCliente)
        }
    }

    // --- Observadores ---

    private fun observarListaProyectos() {
        clienteProyectoModel.proyectos.observe(viewLifecycleOwner) { lista ->
            adapter.actualizarListaProyecto(lista)
        }
    }
}
