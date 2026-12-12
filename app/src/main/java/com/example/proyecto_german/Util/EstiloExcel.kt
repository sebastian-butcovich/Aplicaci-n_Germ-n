package com.example.proyecto_german.Util

import org.apache.poi.ss.usermodel.BorderStyle
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.HorizontalAlignment
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.ss.usermodel.VerticalAlignment
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.xssf.usermodel.XSSFCellStyle
import org.apache.poi.xssf.usermodel.XSSFColor
import org.apache.poi.xssf.usermodel.XSSFSheet

class EstiloExcel {

    fun modificarEstiloColumnaNro(
        workbook: Workbook,
        sheet: XSSFSheet,
        fila: Int,
        columna: Int
    ): XSSFCellStyle {
        val estiloOriginal = sheet.getRow(fila).getCell(columna).cellStyle
        return (workbook.createCellStyle() as XSSFCellStyle).apply {
            cloneStyleFrom(estiloOriginal)
            alignment = HorizontalAlignment.CENTER
            borderBottom = BorderStyle.THIN
        }
    }

    fun estilarGolpes(
        workbook: Workbook,
        sheet: XSSFSheet,
        fila: Int,
        columna: Int,
        posicion: Int,
        ultimoIndice: Int,
        filaFinal: Int
    ): XSSFCellStyle {
        val color = XSSFColor(
            byteArrayOf(255.toByte(), 242.toByte(), 204.toByte())
        )
        val estiloOriginal = sheet.getRow(fila).getCell(columna).cellStyle
        val nuevoEstilo = (workbook.createCellStyle() as XSSFCellStyle).apply {
            cloneStyleFrom(estiloOriginal)
            setFillForegroundColor(color)
            fillPattern = FillPatternType.SOLID_FOREGROUND
            alignment = HorizontalAlignment.CENTER
            verticalAlignment = VerticalAlignment.BOTTOM
        }

        val esPrimero = posicion == 0
        val esUltimo = posicion == ultimoIndice
        val gris = IndexedColors.GREY_50_PERCENT.index

        if (!esPrimero || esUltimo) {
            nuevoEstilo.borderTop = BorderStyle.DOTTED
            nuevoEstilo.topBorderColor = gris
        }
        if (!esUltimo || fila != filaFinal || esPrimero) {
            nuevoEstilo.borderBottom = BorderStyle.DOTTED
            nuevoEstilo.bottomBorderColor = gris
        }
        return nuevoEstilo
    }
}
