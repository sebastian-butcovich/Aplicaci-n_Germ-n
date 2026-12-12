package com.example.proyecto_german

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.annotation.IdRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import com.example.proyecto_german.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        enableEdgeToEdge()
        configurarNavegacion()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun configurarNavegacion() {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment
        val navController = navHostFragment.navController

        binding.navView.setOnItemSelectedListener { item ->
            val currentId = navController.currentDestination?.id
            when (item.itemId) {
                R.id.menu_home -> {
                    val enFlujoPrincipal = currentId == R.id.clientesFragment ||
                        currentId == R.id.proyectosFragment ||
                        currentId == R.id.homeFragment
                    if (!enFlujoPrincipal) {
                        navController.navigate(R.id.clientesFragment)
                    }
                    true
                }

                R.id.menu_registro -> {
                    val enFlujoRegistro = currentId == R.id.formFragment ||
                        currentId == R.id.formFragmentProfundidades ||
                        currentId == R.id.formFragmentProfundidad
                    if (!enFlujoRegistro) {
                        navController.navigate(R.id.formFragment)
                    }
                    true
                }

                else -> false
            }
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.homeFragment ->
                    actualizarItemNavegacion(R.id.menu_home, R.drawable.lista_icon, "Perforaciones")
                R.id.clientesFragment ->
                    actualizarItemNavegacion(R.id.menu_home, R.drawable.icono_cliente_2, "Clientes")
                R.id.proyectosFragment ->
                    actualizarItemNavegacion(R.id.menu_home, R.drawable.icono_proyectos, "Proyectos")
                R.id.formFragment ->
                    actualizarItemNavegacion(R.id.menu_registro, R.drawable.registrar, "Registro de perforación")
                R.id.formFragmentProfundidades ->
                    actualizarItemNavegacion(R.id.menu_registro, R.drawable.lista_icon, "Registro Profundidades")
                R.id.formFragmentProfundidad ->
                    actualizarItemNavegacion(R.id.menu_registro, R.drawable.form_icon_stp, "Registro Profundidad")
            }
        }
    }

    private fun actualizarItemNavegacion(
        @IdRes itemId: Int,
        @DrawableRes iconRes: Int,
        titulo: String
    ) {
        binding.navView.selectedItemId = itemId
        binding.navView.menu.findItem(itemId)?.apply {
            setIcon(iconRes)
            title = titulo
        }
    }
}
