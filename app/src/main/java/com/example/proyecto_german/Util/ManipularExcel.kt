package com.example.proyecto_german.Util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.proyecto_german.Model.Perforacion.Perforacion
import com.example.proyecto_german.Model.Perforacion.Profundidad
import com.example.proyecto_german.Model.Temporales.ProfundidadConGolpes
import org.apache.poi.ss.util.CellRangeAddress
import org.apache.poi.xssf.usermodel.XSSFSheet
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class ManipularExcel {

    // --- Exportación y manejo de archivos ---

    fun exportarSTP(
        context: Context,
        perforacion: Perforacion,
        profundidadConGolpes: List<ProfundidadConGolpes>
    ) {
        val nombreArchivo = "STP_${perforacion.numeroPerforacion}.xlsx"
        val archivo = copiarPlantillaPublica(context, nombreArchivo) ?: return
        if (completarExcel(archivo, perforacion, profundidadConGolpes, context)) {
            compartirArchivo(context, archivo)
        }
    }

    fun copiarPlantillaPublica(context: Context, nombreArchivo: String): File? {
        val carpeta = File(context.getExternalFilesDir(null), "SPT")
        if (!carpeta.exists()) {
            carpeta.mkdirs()
        }
        return try {
            val archivoDestino = File(carpeta, nombreArchivo)
            context.assets.open("Formato_registro_perforacion_base.xlsx").use { input ->
                archivoDestino.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            archivoDestino
        } catch (_: Exception) {
            mostrarDialogoError(
                "No se encontro el archivo",
                "Falta el archivo planilla para generar el excel automáticamente",
                context
            )
            null
        }
    }

    fun compartirArchivo(context: Context, archivo: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            archivo
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Compartir archivo SPT"))
    }

    // --- Escritura de datos en la planilla ---

    fun completarExcel(
        archivo: File,
        perforacion: Perforacion,
        profundidadConGolpes: List<ProfundidadConGolpes>,
        context: Context
    ): Boolean {
        if (!archivo.exists()) {
            mostrarDialogoError(
                "Archvio no encontrado",
                "No se encontró el archivo de plantilla",
                context
            )
            return false
        }
        if (!chequeoDatosEnGeneral(profundidadConGolpes)) {
            mostrarDialogoError("Error en los datos", "Los datos no son consistentes", context)
            return false
        }

        return try {
            XSSFWorkbook(FileInputStream(archivo)).use { workbook ->
                val sheet = workbook.getSheetAt(0)
                escribirCabecera(sheet, perforacion)

                var seFormateo = false
                var seEscribio = false
                var seDioEstilo = false
                profundidadConGolpes.forEach { profundidadConGolpe ->
                    escribirLineaDivisoraDeProfundidades(
                        workbook,
                        sheet,
                        profundidadConGolpe.profundidad,
                        context
                    )
                    seFormateo = formatearCeldas(sheet, profundidadConGolpe, context)
                    seEscribio = escribirDatos(profundidadConGolpe, sheet, context)
                    seDioEstilo = darEstiloALasEntradas(workbook, sheet, profundidadConGolpe, context)
                }

                if (seFormateo && seEscribio && seDioEstilo) {
                    FileOutputStream(archivo).use { output ->
                        workbook.write(output)
                    }
                    true
                } else {
                    false
                }
            }
        } catch (_: Exception) {
            mostrarDialogoError(
                "Ocurrio un error en completar el Excel",
                "Mientras se completaba el excel ocurrio un error por falta de uno de los datos o mal formateo",
                context
            )
            true
        }
    }

    private fun escribirCabecera(sheet: XSSFSheet, perforacion: Perforacion) {
        // Cabecera superior
        sheet.getRow(6).getCell(7).setCellValue(perforacion.cliente)
        sheet.getRow(6).getCell(34).setCellValue(perforacion.fecha)
        sheet.getRow(7).getCell(7).setCellValue(perforacion.atencion)
        sheet.getRow(7).getCell(34).setCellValue(perforacion.numeroPerforacion.toString())
        sheet.getRow(8).getCell(7).setCellValue(perforacion.proyecto)
        sheet.getRow(9).getCell(7).setCellValue(perforacion.localizacion)
        sheet.getRow(9).getCell(34).setCellValue(perforacion.profundidadMetros)

        // Fila 12 - Datos intermedios
        sheet.getRow(11).getCell(8).setCellValue("E: ${perforacion.coordenadaE} °")
        sheet.getRow(11).getCell(12).setCellValue("N: ${perforacion.coordenadaE} °")
        sheet.getRow(11).getCell(18).setCellValue(if (perforacion.nivelFreatico) "SI" else "NO")
        sheet.getRow(11).getCell(23).setCellValue(perforacion.lecturaInicial)
        sheet.getRow(11).getCell(29).setCellValue(perforacion.lecturaFinal)
        sheet.getRow(11).getCell(34).setCellValue(perforacion.estadoDelTiempo)
    }

    private fun escribirDatos(
        profundidadConGolpes: ProfundidadConGolpes,
        sheet: XSSFSheet,
        context: Context
    ): Boolean {
        val golpes = profundidadConGolpes.golpes
        val filaInicial = profundidadANumeroDeFila(profundidadConGolpes.profundidad.profundidadInicial!!)
        return try {
            for (golpe in golpes) {
                val filaInicialGolpe = profundidadANumeroDeFila(golpe.profundidad_inicial)
                val row = sheet.getRow(filaInicialGolpe)
                golpe.numero_muestra?.let { row.getCell(6).setCellValue(it) }
                row.getCell(7).setCellValue(golpe.tipo)
                golpe.golpes1?.let { row.getCell(9).setCellValue(it.toString()) }
                golpe.golpes2?.let { row.getCell(10).setCellValue(it.toString()) }
                golpe.golpes3?.let { row.getCell(11).setCellValue(it.toString()) }
            }

            if (profundidadConGolpes.profundidad.sucs == "VACIO") {
                sheet.getRow(filaInicial).getCell(12)
                    .setCellValue(profundidadConGolpes.profundidad.sucs)
            }
            sheet.getRow(filaInicial).getCell(13)
                .setCellValue(profundidadConGolpes.profundidad.descripcion)
            true
        } catch (_: Exception) {
            mostrarDialogoError("Error en los datos", "Los datos no son consistentes", context)
            false
        }
    }

    // --- Formato y estilos ---

    private fun formatearCeldas(
        sheet: XSSFSheet,
        profundidadConGolpes: ProfundidadConGolpes,
        context: Context
    ): Boolean {
        var filaInicial = profundidadANumeroDeFila(profundidadConGolpes.profundidad.profundidadInicial!!) - 1
        var filaFinal = profundidadANumeroDeFila(profundidadConGolpes.profundidad.profundidadFinal!!)
        return try {
            sheet.addMergedRegion(CellRangeAddress(filaInicial, filaFinal, 12, 12))
            sheet.addMergedRegion(CellRangeAddress(filaInicial, filaFinal, 13, 15))
            for (golpe in profundidadConGolpes.golpes) {
                filaInicial = profundidadANumeroDeFila(golpe.profundidad_inicial)
                filaFinal = profundidadANumeroDeFila(golpe.profundidad_final)
                sheet.addMergedRegion(CellRangeAddress(filaInicial, filaFinal - 1, 6, 6))
                sheet.addMergedRegion(CellRangeAddress(filaInicial, filaFinal - 1, 7, 8))
                sheet.addMergedRegion(CellRangeAddress(filaInicial, filaFinal - 1, 9, 9))
                sheet.addMergedRegion(CellRangeAddress(filaInicial, filaFinal - 1, 10, 10))
                sheet.addMergedRegion(CellRangeAddress(filaInicial, filaFinal - 1, 11, 11))
            }
            true
        } catch (_: IllegalArgumentException) {
            mostrarDialogoError("Error en los datos", "Los datos no son consistentes", context)
            false
        }
    }

    private fun escribirLineaDivisoraDeProfundidades(
        workbook: XSSFWorkbook,
        sheet: XSSFSheet,
        profundidad: Profundidad,
        context: Context
    ) {
        val filaFinal = profundidadANumeroDeFila(profundidad.profundidadFinal!!)
        var filaInicial = profundidadANumeroDeFila(profundidad.profundidadInicial!!) - 1
        val estilo = EstiloExcel()
        if (filaInicial == 0) {
            filaInicial = 24
        }
        if (filaInicial > 18) {
            try {
                for (i in 6..38) {
                    if (sheet.getRow(filaFinal).getCell(i) == null) {
                        sheet.getRow(filaFinal).createCell(i)
                    }
                    sheet.getRow(filaInicial).getCell(i).cellStyle =
                        estilo.modificarEstiloColumnaNro(workbook, sheet, filaInicial, i)
                }
            } catch (_: Exception) {
                mostrarDialogoError(
                    "Error escribiendo la línea divisora",
                    "Las filas calculadas son erroneas",
                    context
                )
            }
        }
    }

    private fun darEstiloALasEntradas(
        workbook: XSSFWorkbook,
        sheet: XSSFSheet,
        profundidadConGolpes: ProfundidadConGolpes,
        context: Context
    ): Boolean {
        val golpes = profundidadConGolpes.golpes
        val estilos = EstiloExcel()
        return try {
            golpes.forEachIndexed { indice, golpe ->
                val filaInicial = profundidadANumeroDeFila(golpe.profundidad_inicial)
                val filaFinal = profundidadANumeroDeFila(golpe.profundidad_final)
                val fila = sheet.getRow(filaInicial)
                for (columna in 6..11) {
                    fila.getCell(columna).cellStyle = estilos.estilarGolpes(
                        workbook,
                        sheet,
                        filaInicial,
                        columna,
                        indice,
                        golpes.size - 1,
                        filaFinal
                    )
                }
            }
            true
        } catch (_: Exception) {
            mostrarDialogoError(
                "Fallo el dar estilo a las entradas",
                "Ocurrio una excepción al dar estilo a las entradas",
                context
            )
            false
        }
    }

    // --- Helpers de cálculo ---

    private fun profundidadANumeroDeFila(profundidadMts: Double): Int {
        val filaInicial = 18
        val filasPorMetro = (117.0 - 18.0) / 10.0
        if (profundidadMts <= 0.0) return -1
        val fila = filaInicial + (filasPorMetro * profundidadMts).toInt()
        return fila.coerceIn(18, 117)
    }
}
