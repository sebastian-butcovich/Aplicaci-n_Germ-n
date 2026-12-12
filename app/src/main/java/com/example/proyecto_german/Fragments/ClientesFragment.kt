package com.example.proyecto_german.Fragments

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyecto_german.Adapters.Cliente.ClienteAdaptador
import com.example.proyecto_german.Data.Application.PerforacionesApplication
import com.example.proyecto_german.Data.Database.PerforacionesDatabase.Companion.getDatabase
import com.example.proyecto_german.R
import com.example.proyecto_german.Repository.ClienteProyectoRepository
import com.example.proyecto_german.ViewModel.ClienteProyectoViewModel
import com.example.proyecto_german.ViewModel.ClienteProyectoModelFactory
import com.example.proyecto_german.databinding.FragmentClientesBinding

class ClientesFragment : Fragment() {
    private var _binding:FragmentClientesBinding?=null
    private val binding get() = _binding!!
    private lateinit var adapter: ClienteAdaptador
    private val viewModel: ClienteProyectoViewModel by activityViewModels{
        ClienteProyectoModelFactory(
            ClienteProyectoRepository(
            PerforacionesApplication.database.clienteDao())
        )
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentClientesBinding.inflate(inflater,container,false)
        return binding.root
    }
    override fun onViewCreated(view:View,saveInstanceState:Bundle?){
        super.onViewCreated(view,saveInstanceState);
        iniciarListaClientes();
        observarClientes()
        viewModel.obtenerTodosLosClientes()
    }
    private fun iniciarListaClientes(){
        adapter = ClienteAdaptador(
           emptyList(),

           clickEditar={

           },
           clickEliminar= {

           },
           clickSeleccion={

           },
           clickVerProyectos= { cliente ->
               Log.i("Prueba", "Esto se ejecuta?")
               val bundle = Bundle().apply{
                   putLong("clienteId",cliente.id)
               }
               view?.findNavController()?.navigate(R.id.action_clientesFragment_to_proyectosFragment,bundle)
           }
       )
        binding.rvClientes.layoutManager = LinearLayoutManager(requireContext()).apply{
            reverseLayout = true
            stackFromEnd = true
        }
        binding.rvClientes.adapter = adapter
    }
    private fun observarClientes(){
        viewModel.clientes.observe(viewLifecycleOwner){
            lista-> adapter.actualizarListaClientes(lista)
        }
    }
}