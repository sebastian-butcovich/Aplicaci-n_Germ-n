package com.example.proyecto_german.Util

import android.app.AlertDialog
import android.content.Context
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.widget.EditText
import com.example.proyecto_german.R
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- Extensiones de EditText ---

fun EditText.configurarLimitesMaximoDouble(
    maximoCaracteres: Int,
    valorMinimo: Number,
    valorMaximo: Number
) {
    filters = arrayOf(InputFilter.LengthFilter(maximoCaracteres))
    addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

        override fun afterTextChanged(editable: Editable?) {
            val texto = editable?.toString().orEmpty()
            if (texto.isEmpty()) return
            val valor = texto.toDoubleOrNull() ?: return
            val limiteMinimo = valorMinimo.toDouble()
            val limiteMaximo = valorMaximo.toDouble()

            when {
                valor > limiteMaximo -> {
                    val mensajeLimite = if (limiteMaximo % 1 == 0.0) limiteMaximo.toInt() else limiteMaximo
                    error = "El valor máximo permitido es $mensajeLimite"
                }
                valor < limiteMinimo -> {
                    val mensajeLimite = if (limiteMinimo % 1 == 0.0) limiteMinimo.toInt() else limiteMinimo
                    error = "El valor mínimo permitido es $mensajeLimite"
                }
            }
        }
    })
}

fun EditText.actualizarProfundidadFinalEnBaseAlInicial(
    profundidadInicial: TextInputEditText,
    profundidadFinal: TextInputEditText
) {
    addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

        override fun afterTextChanged(editable: Editable?) {
            if (!profundidadInicial.hasFocus()) return
            val valor = profundidadInicial.text?.toString()?.toDoubleOrNull()
            if (valor != null && valor > 0 && valor < 30) {
                val paso = resources.getString(R.string.paso).toDouble()
                profundidadFinal.setText((valor + paso).toString())
            } else {
                profundidadFinal.setText("")
            }
        }
    })
}

// --- Diálogos ---

fun mostrarDialogoError(title: String, mensaje: String, context: Context) {
    AlertDialog.Builder(context)
        .setTitle(title)
        .setMessage(mensaje)
        .setPositiveButton("OK") { dialog, _ ->
            dialog.dismiss()
        }
        .setCancelable(true)
        .create()
        .show()
}

// --- Formateo de fechas ---

fun Date?.aTextoFormato(): String {
    if (this == null) return ""
    val formato = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
    return formato.format(this)
}
