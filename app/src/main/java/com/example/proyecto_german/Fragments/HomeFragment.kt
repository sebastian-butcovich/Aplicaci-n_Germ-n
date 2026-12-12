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
import com.example.proyecto_german.Data.Database.PerforacionesDatabase.Companion.getDatabase
import com.example.proyecto_german.Model.Perforacion.Perforacion
import com.example.proyecto_german.R
import com.example.proyecto_german.Repository.PerforacionRepository
import com.example.proyecto_german.Util.ManipularExcel
import com.example.proyecto_german.ViewModel.PeforacionViewModelFactory
import com.example.proyecto_german.ViewModel.PerforacionViewModel
import com.example.proyecto_german.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch
import kotlin.getValue

class HomeFragment: Fragment() {
    private var _biding : FragmentHomeBinding? =null
    private val binding get() = _biding!!
    private lateinit var adapter: PerforacionAdapter
    //Con este view voy a poder obtener la lista de perforaciones
    private val viewModel: PerforacionViewModel by activityViewModels {
        PeforacionViewModelFactory(
            PerforacionRepository(
                PerforacionesApplication.database.perforacionDao()
            )
        )
    }
     override fun onCreateView(
         inflater: LayoutInflater,
         container: ViewGroup?,
         savedInstanceState: Bundle?
    ): View? {
         _biding = FragmentHomeBinding.inflate(inflater,container,false)
         return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initRecyclerView()
        observarPerforaciones()
        viewModel.obtenerPerforaciones(viewModel.getIdProyectoActual())
        viewModel.modoProfundidadActual = PerforacionViewModel.ModoProfundidad.VER
    }
    private fun initRecyclerView(){
        val bundle:Bundle? = arguments;
        if(bundle != null){
            val idProyecto = bundle.getLong("idProyecto",0L)
            viewModel.setIdProyectoActual(idProyecto)
        }
        adapter = PerforacionAdapter(emptyList(),
            onClickListener = {perforacion->
                onItemSelected(perforacion)
            },
            onExportClick = {perforacion->
                lifecycleScope.launch {
                   val profundidadesConGolpes = viewModel.obtenerProfundidadesYGolpesDeUnaPerforacion(perforacion.id)
                    val manipularExcel= ManipularExcel()
                    manipularExcel.exportarSTP(requireContext()
                        ,perforacion, profundidadesConGolpes )
                }
            },
            onVerProfundidadesClick = { perforacion->
                lifecycleScope.launch {
                    viewModel.abrirPerforacionParaVisualizar(perforacion)
                    findNavController().navigate(
                        R.id.action_homeFragment_to_formFragmentProfundidades
                    )
                }
            },
            onEliminarClick = {perforacion->
                val builder = AlertDialog.Builder(requireContext())
                builder.setTitle("Eliminar Perforacion")
                builder.setMessage("¿Desea eliminar esta perforacion?")
                builder.setPositiveButton("Sí"){
                        dialog, which ->
                    viewModel.eliminarPerforacion(perforacion)
                }
                builder.setNegativeButton("No"){dialog, which ->
                    dialog.dismiss()
                }
                val dialog: AlertDialog = builder.create()
                dialog.show()
            },
            onEditarClick = {perforacion->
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
    private fun onItemSelected(perforacion: Perforacion){
        Toast.makeText(requireContext(),perforacion.proyecto,Toast.LENGTH_SHORT).show()
    }
    private fun observarPerforaciones(){
        viewModel.perforaciones.observe(viewLifecycleOwner){
            lista-> adapter.actualizarListaPerforacion(lista)
        }
    }
}