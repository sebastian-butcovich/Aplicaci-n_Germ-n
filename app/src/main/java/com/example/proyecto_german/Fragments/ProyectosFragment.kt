package com.example.proyecto_german.Fragments

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyecto_german.Adapters.Proyectos.ProyectoAdaptador
import com.example.proyecto_german.Data.Application.PerforacionesApplication
import com.example.proyecto_german.R
import com.example.proyecto_german.Repository.ClienteProyectoRepository
import com.example.proyecto_german.ViewModel.ClienteProyectoModelFactory
import com.example.proyecto_german.ViewModel.ClienteProyectoViewModel
import com.example.proyecto_german.databinding.FragmentProyectosBinding

class ProyectosFragment : Fragment() {
    private lateinit  var  adapter: ProyectoAdaptador
    private  var _binding: FragmentProyectosBinding?=null
    private val binding get() = _binding!!
    private val viewModel: ClienteProyectoViewModel by activityViewModels{
        ClienteProyectoModelFactory(
            ClienteProyectoRepository(
                PerforacionesApplication.database.clienteDao()
            )
        )
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentProyectosBinding.inflate(inflater,container,false)
        return binding.root
    }
    override fun onViewCreated(view:View,saveInstanceState:Bundle?){
        super.onViewCreated(view,saveInstanceState);
        inicializarListaProyectos()
        recibirParametros()
        observarListaProyectos()
    }
    private fun inicializarListaProyectos(){
        adapter = ProyectoAdaptador(
            emptyList(),
            clickEditar={},
            clickSeleccion={},
            clickEliminar={},
            clickVerPerforaciones={ proyecto->
                //Aca tengo que obtener el id de mi proyecto
                val bundle = Bundle().apply{
                    putLong("idProyecto",proyecto.id)
                }
                findNavController().navigate(R.id.action_proyectosFragment_to_homeFragment,
                    bundle)
            }
        )
        binding.rvProyectos.layoutManager = LinearLayoutManager(requireContext()).apply{
            reverseLayout = true
            stackFromEnd = true
        }
        binding.rvProyectos.adapter = adapter
    }
    private fun recibirParametros(){
        //Obtengo el argumento que llega desde clientes
        val bundle:Bundle? = arguments;
        if(bundle != null){
            val idCliente = bundle.getLong("clienteId",0L);
            Log.i("El id del cliente es:",idCliente.toString())
            viewModel.obtenerLosProyectosDeUnCliente(idCliente)
        }
    }
    private fun observarListaProyectos(){
        viewModel.proyectos.observe(viewLifecycleOwner){
            lista-> adapter.actualizarListaProyecto(lista)
        }
    }

}