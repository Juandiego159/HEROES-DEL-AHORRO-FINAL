package com.example.heroesdelahorro.memoria.storage

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileOutputStream

/**
 * Manejo de imágenes locales de la app.
 * Aquí agrupamos las funciones dentro de un objeto para poder llamarlas como:
 *
 *  ImageStore.savePickedImageToAppFiles(context, uri)
 *  ImageStore.deleteImageFileIfLocal(uriString)
 */
object ImageStore {

    /**
     * Copia un Uri (content:// o file://) a
     * /data/data/<package>/files/images/
     * y devuelve una cadena "file://<ruta>" para guardar en la BD o Firestore.
     */
    fun savePickedImageToAppFiles(ctx: Context, srcUri: Uri): String? {
        return try {
            val resolver = ctx.contentResolver

            // Carpeta interna "images"
            val imagesDir = File(ctx.filesDir, "images").apply {
                if (!exists()) mkdirs()
            }

            // Intenta obtener extensión (jpg, png, etc.)
            val type = resolver.getType(srcUri)
            val ext = type?.let {
                MimeTypeMap.getSingleton().getExtensionFromMimeType(it)
            } ?: "jpg"

            // Archivo destino con nombre único
            val destFile = File(
                imagesDir,
                "prod_${System.currentTimeMillis()}.$ext"
            )

            resolver.openInputStream(srcUri)?.use { inStream ->
                FileOutputStream(destFile).use { out ->
                    inStream.copyTo(out)
                }
            }

            // Devuelve un file:// que podrás abrir con openInputStream(Uri.parse(...))
            "file://${destFile.absolutePath}"
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Borra el archivo si el uriString es file://…
     * (para limpieza al eliminar productos).
     */
    fun deleteImageFileIfLocal(uriString: String?) {
        if (uriString.isNullOrBlank()) return
        if (!uriString.startsWith("file://")) return
        try {
            val path = Uri.parse(uriString).path ?: return
            val f = File(path)
            if (f.exists()) f.delete()
        } catch (_: Exception) {
            // no-op
        }
    }
}
