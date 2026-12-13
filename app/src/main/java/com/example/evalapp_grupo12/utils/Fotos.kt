package com.example.evalapp_grupo12.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

object Fotos {

    fun crearArchivo(context: Context): File {
        val carpeta = File(context.filesDir, "fotos")
        carpeta.mkdirs()
        return File(carpeta, "perfil_${System.currentTimeMillis()}.jpg")
    }

    fun uriDeArchivo(context: Context, archivo: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)

    fun copiarDesdeGaleria(context: Context, uri: Uri): String? {
        try {
            val archivo = crearArchivo(context)
            val entrada = context.contentResolver.openInputStream(uri) ?: return null
            val salida = archivo.outputStream()
            entrada.copyTo(salida)
            entrada.close()
            salida.close()
            return archivo.absolutePath
        } catch (e: Exception) {
            return null
        }
    }

    fun cargar(ruta: String): Bitmap? {
        if (ruta.isEmpty()) return null
        val opciones = BitmapFactory.Options()
        opciones.inSampleSize = 4
        return BitmapFactory.decodeFile(ruta, opciones)
    }
}
